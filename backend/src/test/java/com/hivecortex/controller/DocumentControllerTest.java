package com.hivecortex.controller;

import com.hivecortex.config.JwtService;
import com.hivecortex.entity.*;
import com.hivecortex.repository.*;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;MODE=PostgreSQL",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.flyway.enabled=false",
        "storage.documents.dir=${java.io.tmpdir}/hivecortex-test-docs",
        "storage.documents.max-size-bytes=4096"
})
class DocumentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private ProjectMemberRepository projectMemberRepository;

    @Autowired
    private DocumentRepository documentRepository;

    @Autowired
    private DocumentChunkRepository documentChunkRepository;

    private User pmUser;
    private User devMember;
    private User stakeholderMember;
    private User outsiderUser;
    private Project project;

    private String pmToken;
    private String devToken;
    private String stakeholderToken;
    private String outsiderToken;

    @BeforeEach
    void setUp() {
        documentChunkRepository.deleteAll();
        documentRepository.deleteAll();
        projectMemberRepository.deleteAll();
        projectRepository.deleteAll();
        userRepository.deleteAll();

        pmUser = userRepository.save(new User("pm-doc@test.com", "hash", "PM Doc", Role.PROJECT_MANAGER));
        devMember = userRepository.save(new User("dev-doc@test.com", "hash", "Dev Doc", Role.DEVELOPER));
        stakeholderMember = userRepository.save(new User("stake-doc@test.com", "hash", "Stake Doc", Role.STAKEHOLDER));
        outsiderUser = userRepository.save(new User("outsider-doc@test.com", "hash", "Outsider", Role.DEVELOPER));

        pmToken = jwtService.generateToken(pmUser.getEmail(), pmUser.getId(), pmUser.getRole());
        devToken = jwtService.generateToken(devMember.getEmail(), devMember.getId(), devMember.getRole());
        stakeholderToken = jwtService.generateToken(stakeholderMember.getEmail(), stakeholderMember.getId(), stakeholderMember.getRole());
        outsiderToken = jwtService.generateToken(outsiderUser.getEmail(), outsiderUser.getId(), outsiderUser.getRole());

        project = projectRepository.save(new Project(
                "Doc Storage Alpha",
                "Testing document upload, extraction, and chunking",
                ProjectStatus.ACTIVE,
                LocalDate.now(),
                LocalDate.now().plusMonths(1),
                pmUser
        ));

        projectMemberRepository.save(new ProjectMember(project, pmUser, "PROJECT_MANAGER"));
        projectMemberRepository.save(new ProjectMember(project, devMember, "DEVELOPER"));
        projectMemberRepository.save(new ProjectMember(project, stakeholderMember, "STAKEHOLDER"));
    }

    @AfterEach
    void tearDown() throws Exception {
        documentChunkRepository.deleteAll();
        documentRepository.deleteAll();
        projectMemberRepository.deleteAll();
        projectRepository.deleteAll();
        userRepository.deleteAll();

        Path testDir = Path.of(System.getProperty("java.io.tmpdir"), "hivecortex-test-docs");
        if (Files.exists(testDir)) {
            Files.walk(testDir)
                    .sorted(Comparator.reverseOrder())
                    .forEach(p -> {
                        try {
                            Files.deleteIfExists(p);
                        } catch (Exception ignored) {
                        }
                    });
        }
    }

    @Test
    @DisplayName("Upload valid TXT document extracts text, persists well-formed chunks, lists and deletes")
    void uploadValidTxtExtractsAndChunksAndDeletes() throws Exception {
        String content = "Release Protocol Zebra-99 states that database migrations run before service startup. "
                + "All API keys must reside strictly in backend environment variables. "
                + "Emergency rollbacks target tag v2.4.1 within fifteen minutes.";

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "../unsafe/release-protocol.txt",
                "text/plain",
                content.getBytes(StandardCharsets.UTF_8)
        );

        MvcResult uploadResult = mockMvc.perform(multipart("/api/v1/projects/{id}/documents", project.getId())
                        .file(file)
                        .header("Authorization", "Bearer " + devToken))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.fileName", is("release-protocol.txt")))
                .andExpect(jsonPath("$.processingStatus", is("EXTRACTED")))
                .andExpect(jsonPath("$.chunkCount", greaterThanOrEqualTo(1)))
                .andReturn();

        String docId = new com.fasterxml.jackson.databind.ObjectMapper()
                .readTree(uploadResult.getResponse().getContentAsString())
                .get("id").asText();

        // List documents as stakeholder (allowed read access)
        mockMvc.perform(get("/api/v1/projects/{id}/documents", project.getId())
                        .header("Authorization", "Bearer " + stakeholderToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id", is(docId)));

        // Inspect chunks
        mockMvc.perform(get("/api/v1/documents/{id}/chunks", docId)
                        .header("Authorization", "Bearer " + devToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].content", containsString("Release Protocol Zebra-99")))
                .andExpect(jsonPath("$[0].embeddingStatus", anyOf(is("PENDING"), is("RETRY_PENDING"))));

        // Delete document
        mockMvc.perform(delete("/api/v1/documents/{id}", docId)
                        .header("Authorization", "Bearer " + devToken))
                .andExpect(status().isNoContent());

        assertTrue(documentRepository.findById(UUID.fromString(docId)).isEmpty());
    }

    @Test
    @DisplayName("Upload valid PDF document extracts text via PDFBox 3.x")
    void uploadValidPdfExtractsText() throws Exception {
        byte[] pdfBytes;
        try (PDDocument pdf = new PDDocument(); ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            PDPage page = new PDPage();
            pdf.addPage(page);
            try (PDPageContentStream cs = new PDPageContentStream(pdf, page)) {
                cs.beginText();
                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 12);
                cs.newLineAtOffset(50, 700);
                cs.showText("Architecture Decision Record 42: Use pgvector HNSW index.");
                cs.endText();
            }
            pdf.save(baos);
            pdfBytes = baos.toByteArray();
        }

        MockMultipartFile pdfFile = new MockMultipartFile(
                "file",
                "adr-42.pdf",
                "application/pdf",
                pdfBytes
        );

        MvcResult result = mockMvc.perform(multipart("/api/v1/projects/{id}/documents", project.getId())
                        .file(pdfFile)
                        .header("Authorization", "Bearer " + pmToken))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.processingStatus", is("EXTRACTED")))
                .andExpect(jsonPath("$.chunkCount", is(1)))
                .andReturn();

        String docId = new com.fasterxml.jackson.databind.ObjectMapper()
                .readTree(result.getResponse().getContentAsString())
                .get("id").asText();

        mockMvc.perform(get("/api/v1/documents/{id}/chunks", docId)
                        .header("Authorization", "Bearer " + pmToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].content", containsString("Architecture Decision Record 42")));
    }

    @Test
    @DisplayName("Corrupt PDF marks document with FAILED status and clear error message")
    void corruptPdfMarksDocumentFailed() throws Exception {
        MockMultipartFile corruptPdf = new MockMultipartFile(
                "file",
                "broken.pdf",
                "application/pdf",
                "NOT_A_VALID_PDF_STREAM".getBytes(StandardCharsets.UTF_8)
        );

        mockMvc.perform(multipart("/api/v1/projects/{id}/documents", project.getId())
                        .file(corruptPdf)
                        .header("Authorization", "Bearer " + pmToken))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.processingStatus", is("FAILED")))
                .andExpect(jsonPath("$.chunkCount", is(0)))
                .andExpect(jsonPath("$.errorMessage", not(emptyOrNullString())));
    }

    @Test
    @DisplayName("Disallowed file type and oversized file are rejected with 400 Bad Request")
    void invalidAndOversizedFilesRejectedWith400() throws Exception {
        MockMultipartFile exeFile = new MockMultipartFile(
                "file",
                "payload.exe",
                "application/x-msdownload",
                "MZ".getBytes(StandardCharsets.UTF_8)
        );

        mockMvc.perform(multipart("/api/v1/projects/{id}/documents", project.getId())
                        .file(exeFile)
                        .header("Authorization", "Bearer " + pmToken))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code", is("BAD_REQUEST")));

        // Oversized (> 4096 test limit)
        byte[] oversized = new byte[5000];
        java.util.Arrays.fill(oversized, (byte) 'a');
        MockMultipartFile largeTxt = new MockMultipartFile(
                "file",
                "large.txt",
                "text/plain",
                oversized
        );

        mockMvc.perform(multipart("/api/v1/projects/{id}/documents", project.getId())
                        .file(largeTxt)
                        .header("Authorization", "Bearer " + pmToken))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code", is("BAD_REQUEST")));

        assertEquals(0, documentRepository.count());
    }

    @Test
    @DisplayName("Stakeholder cannot upload and non-member cannot read project documents")
    void rbacEnforcedOnDocumentEndpoints() throws Exception {
        MockMultipartFile txtFile = new MockMultipartFile(
                "file",
                "notes.txt",
                "text/plain",
                "Some project note.".getBytes(StandardCharsets.UTF_8)
        );

        // Stakeholder upload rejected -> 403
        mockMvc.perform(multipart("/api/v1/projects/{id}/documents", project.getId())
                        .file(txtFile)
                        .header("Authorization", "Bearer " + stakeholderToken))
                .andExpect(status().isForbidden());

        // Outsider list rejected -> 403
        mockMvc.perform(get("/api/v1/projects/{id}/documents", project.getId())
                        .header("Authorization", "Bearer " + outsiderToken))
                .andExpect(status().isForbidden());
    }
}
