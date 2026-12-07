package com.hivecortex.service;

import com.hivecortex.ai.ChunkingService;
import com.hivecortex.ai.EmbeddingService;
import com.hivecortex.ai.TextExtractionService;
import com.hivecortex.dto.DocumentChunkResponse;
import com.hivecortex.dto.DocumentResponse;
import com.hivecortex.entity.*;
import com.hivecortex.exception.ResourceNotFoundException;
import com.hivecortex.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Manages project document upload, validation, local filesystem storage (swappable for
 * cloud object storage such as S3/GCS in production), text extraction, and chunk persistence.
 */
@Service
@Transactional(readOnly = true)
public class DocumentService {

    private static final Logger log = LoggerFactory.getLogger(DocumentService.class);

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(".pdf", ".txt", ".md");
    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "application/pdf",
            "text/plain",
            "text/markdown",
            "text/x-markdown",
            "application/octet-stream" // Allowed only when extension is explicitly .txt/.md/.pdf
    );

    private final DocumentRepository documentRepository;
    private final DocumentChunkRepository documentChunkRepository;
    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final UserRepository userRepository;
    private final TextExtractionService textExtractionService;
    private final ChunkingService chunkingService;
    private final EmbeddingService embeddingService;
    private final Path storageRoot;
    private final long maxFileSizeBytes;

    public DocumentService(
            DocumentRepository documentRepository,
            DocumentChunkRepository documentChunkRepository,
            ProjectRepository projectRepository,
            ProjectMemberRepository projectMemberRepository,
            UserRepository userRepository,
            TextExtractionService textExtractionService,
            ChunkingService chunkingService,
            EmbeddingService embeddingService,
            @Value("${storage.documents.dir:./uploads/documents}") String storageDir,
            @Value("${storage.documents.max-size-bytes:10485760}") long maxFileSizeBytes
    ) {
        this.documentRepository = documentRepository;
        this.documentChunkRepository = documentChunkRepository;
        this.projectRepository = projectRepository;
        this.projectMemberRepository = projectMemberRepository;
        this.userRepository = userRepository;
        this.textExtractionService = textExtractionService;
        this.chunkingService = chunkingService;
        this.embeddingService = embeddingService;
        this.storageRoot = Paths.get(storageDir).toAbsolutePath().normalize();
        this.maxFileSizeBytes = maxFileSizeBytes;
    }

    @Transactional
    public DocumentResponse uploadDocument(UUID projectId, MultipartFile file, String userEmail) {
        User currentUser = getUserByEmail(userEmail);
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + projectId));

        validateUploadPermission(projectId, currentUser);
        ValidatedFile validated = validateFileBeforeStorage(file);

        Path targetPath = storeFileLocally(projectId, validated.sanitizedFileName, file);

        Document doc = new Document(
                project,
                validated.sanitizedFileName,
                validated.effectiveContentType,
                file.getSize(),
                targetPath.toString(),
                currentUser
        );
        doc = documentRepository.save(doc);

        try {
            String extractedText = textExtractionService.extractText(
                    targetPath,
                    validated.sanitizedFileName,
                    validated.effectiveContentType
            );
            List<ChunkingService.TextChunk> textChunks = chunkingService.chunkText(extractedText);

            if (textChunks.isEmpty()) {
                throw new TextExtractionService.TextExtractionException("Chunking produced zero chunks.");
            }

            List<DocumentChunk> entities = new ArrayList<>();
            for (ChunkingService.TextChunk tc : textChunks) {
                entities.add(new DocumentChunk(doc, tc.index(), tc.content(), tc.tokenEstimate()));
            }
            entities = documentChunkRepository.saveAll(entities);
            embeddingService.embedChunks(entities);

            doc.setProcessingStatus(DocumentProcessingStatus.EXTRACTED);
            doc.setChunkCount(entities.size());
            doc.setErrorMessage(null);
            doc = documentRepository.save(doc);

            log.info("Document '{}' ({}) extracted into {} chunks for project {}",
                    doc.getFileName(), doc.getId(), entities.size(), projectId);
        } catch (TextExtractionService.TextExtractionException ex) {
            log.warn("Text extraction failed for document '{}' ({}): {}",
                    doc.getFileName(), doc.getId(), ex.getMessage());
            doc.setProcessingStatus(DocumentProcessingStatus.FAILED);
            doc.setChunkCount(0);
            doc.setErrorMessage(ex.getMessage());
            doc = documentRepository.save(doc);
        }

        return mapToResponse(doc);
    }

    public List<DocumentResponse> listProjectDocuments(UUID projectId, String userEmail) {
        User currentUser = getUserByEmail(userEmail);
        if (!projectRepository.existsById(projectId)) {
            throw new ResourceNotFoundException("Project not found with id: " + projectId);
        }
        validateReadPermission(projectId, currentUser);

        return documentRepository.findByProjectIdOrderByUploadedAtDesc(projectId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<DocumentChunkResponse> getDocumentChunks(UUID documentId, String userEmail) {
        User currentUser = getUserByEmail(userEmail);
        Document doc = documentRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found with id: " + documentId));

        validateReadPermission(doc.getProject().getId(), currentUser);

        return documentChunkRepository.findByDocumentIdOrderByChunkIndexAsc(documentId)
                .stream()
                .map(c -> new DocumentChunkResponse(
                        c.getId(),
                        doc.getId(),
                        c.getChunkIndex(),
                        c.getContent(),
                        c.getTokenEstimate(),
                        c.getEmbeddingStatus()
                ))
                .collect(Collectors.toList());
    }

    @Transactional
    public void deleteDocument(UUID documentId, String userEmail) {
        User currentUser = getUserByEmail(userEmail);
        Document doc = documentRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found with id: " + documentId));

        UUID projectId = doc.getProject().getId();
        validateDeletePermission(projectId, doc, currentUser);

        String storagePathStr = doc.getStoragePath();
        documentRepository.delete(doc);

        if (storagePathStr != null && !storagePathStr.isBlank()) {
            try {
                Path filePath = Paths.get(storagePathStr).normalize();
                if (filePath.startsWith(storageRoot)) {
                    Files.deleteIfExists(filePath);
                }
            } catch (IOException e) {
                log.warn("Failed to delete local document file at {}: {}", storagePathStr, e.getMessage());
            }
        }
        log.info("Deleted document {} from project {} by {}", documentId, projectId, currentUser.getEmail());
    }

    private ValidatedFile validateFileBeforeStorage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Uploaded file must not be empty.");
        }
        if (file.getSize() > maxFileSizeBytes) {
            throw new IllegalArgumentException(
                    String.format("File size (%d bytes) exceeds maximum allowed limit of %d bytes.",
                            file.getSize(), maxFileSizeBytes)
            );
        }

        String sanitized = sanitizeFileName(file.getOriginalFilename());
        String lower = sanitized.toLowerCase(Locale.ROOT);
        String matchedExt = ALLOWED_EXTENSIONS.stream()
                .filter(lower::endsWith)
                .findFirst()
                .orElse(null);

        if (matchedExt == null) {
            throw new IllegalArgumentException(
                    "Unsupported file type. Allowed extensions: .pdf, .txt, .md"
            );
        }

        String rawContentType = file.getContentType();
        String normalizedContentType = rawContentType != null
                ? rawContentType.split(";")[0].trim().toLowerCase(Locale.ROOT)
                : "";

        if (!normalizedContentType.isEmpty() && !ALLOWED_CONTENT_TYPES.contains(normalizedContentType)) {
            throw new IllegalArgumentException(
                    "Unsupported content type '" + normalizedContentType + "'. Only PDF, plain text, and Markdown files are accepted."
            );
        }

        String effectiveType = normalizedContentType;
        if (effectiveType.isEmpty() || "application/octet-stream".equals(effectiveType)) {
            effectiveType = ".pdf".equals(matchedExt) ? "application/pdf" : "text/plain";
        }

        return new ValidatedFile(sanitized, effectiveType);
    }

    public static String sanitizeFileName(String originalFilename) {
        if (originalFilename == null || originalFilename.isBlank()) {
            throw new IllegalArgumentException("File name must not be blank.");
        }
        String baseName = Paths.get(originalFilename).getFileName().toString();
        String cleaned = baseName
                .replaceAll("[^a-zA-Z0-9._-]", "_")
                .replaceAll("\\.{2,}", ".");
        if (cleaned.isBlank() || cleaned.equals(".")) {
            throw new IllegalArgumentException("Invalid file name.");
        }
        if (cleaned.length() > 200) {
            cleaned = cleaned.substring(cleaned.length() - 200);
        }
        return cleaned;
    }

    private Path storeFileLocally(UUID projectId, String sanitizedName, MultipartFile file) {
        try {
            Path projectDir = storageRoot.resolve(projectId.toString()).normalize();
            if (!projectDir.startsWith(storageRoot)) {
                throw new IllegalArgumentException("Invalid storage path resolution.");
            }
            Files.createDirectories(projectDir);

            String storedName = UUID.randomUUID() + "_" + sanitizedName;
            Path targetPath = projectDir.resolve(storedName).normalize();
            if (!targetPath.startsWith(projectDir)) {
                throw new IllegalArgumentException("Invalid target filename.");
            }

            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
            return targetPath;
        } catch (IOException e) {
            throw new RuntimeException("Failed to store document on disk: " + e.getMessage(), e);
        }
    }

    private User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
    }

    private void validateReadPermission(UUID projectId, User user) {
        if (user.getRole() == Role.PROJECT_MANAGER) {
            return;
        }
        boolean isMember = projectMemberRepository.findByProjectIdAndUserId(projectId, user.getId()).isPresent();
        if (!isMember) {
            throw new AccessDeniedException("User is not a member of project " + projectId);
        }
    }

    private void validateUploadPermission(UUID projectId, User user) {
        if (user.getRole() == Role.PROJECT_MANAGER) {
            return;
        }
        if (user.getRole() == Role.STAKEHOLDER) {
            throw new AccessDeniedException("Stakeholders have read-only access and cannot upload documents.");
        }
        boolean isMember = projectMemberRepository.findByProjectIdAndUserId(projectId, user.getId()).isPresent();
        if (!isMember) {
            throw new AccessDeniedException("User is not a member of project " + projectId);
        }
    }

    private void validateDeletePermission(UUID projectId, Document doc, User user) {
        if (user.getRole() == Role.PROJECT_MANAGER) {
            return;
        }
        if (user.getRole() == Role.STAKEHOLDER) {
            throw new AccessDeniedException("Stakeholders have read-only access and cannot delete documents.");
        }
        boolean isMember = projectMemberRepository.findByProjectIdAndUserId(projectId, user.getId()).isPresent();
        boolean isUploader = doc.getUploadedBy().getId().equals(user.getId());
        if (!isMember || !isUploader) {
            throw new AccessDeniedException("Only a Project Manager or the original uploader may delete this document.");
        }
    }

    private DocumentResponse mapToResponse(Document doc) {
        return new DocumentResponse(
                doc.getId(),
                doc.getProject().getId(),
                doc.getFileName(),
                doc.getContentType(),
                doc.getFileSize(),
                doc.getProcessingStatus(),
                doc.getErrorMessage(),
                doc.getChunkCount(),
                doc.getUploadedBy().getId(),
                doc.getUploadedBy().getFullName(),
                doc.getUploadedAt()
        );
    }

    private record ValidatedFile(String sanitizedFileName, String effectiveContentType) {
    }
}
