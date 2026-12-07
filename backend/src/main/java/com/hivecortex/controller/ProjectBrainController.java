package com.hivecortex.controller;

import com.hivecortex.ai.EmbeddingService;
import com.hivecortex.ai.RagQueryService;
import com.hivecortex.dto.RagQueryRequest;
import com.hivecortex.dto.RagQueryResponse;
import com.hivecortex.entity.Project;
import com.hivecortex.entity.Role;
import com.hivecortex.entity.User;
import com.hivecortex.exception.ResourceNotFoundException;
import com.hivecortex.repository.ProjectMemberRepository;
import com.hivecortex.repository.ProjectRepository;
import com.hivecortex.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class ProjectBrainController {

    private final RagQueryService ragQueryService;
    private final EmbeddingService embeddingService;
    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final UserRepository userRepository;

    public ProjectBrainController(
            RagQueryService ragQueryService,
            EmbeddingService embeddingService,
            ProjectRepository projectRepository,
            ProjectMemberRepository projectMemberRepository,
            UserRepository userRepository
    ) {
        this.ragQueryService = ragQueryService;
        this.embeddingService = embeddingService;
        this.projectRepository = projectRepository;
        this.projectMemberRepository = projectMemberRepository;
        this.userRepository = userRepository;
    }

    @PostMapping("/projects/{id}/brain/query")
    public ResponseEntity<RagQueryResponse> queryBrain(
            @PathVariable("id") UUID projectId,
            @Valid @RequestBody RagQueryRequest request,
            Principal principal
    ) {
        RagQueryResponse response = ragQueryService.queryProjectBrain(
                projectId,
                request.getQuestion(),
                request.getTopK(),
                principal.getName()
        );
        return ResponseEntity.ok(response);
    }

    @PostMapping("/projects/{id}/documents/retry-embeddings")
    public ResponseEntity<Map<String, Object>> retryEmbeddings(
            @PathVariable("id") UUID projectId,
            Principal principal
    ) {
        if (!projectRepository.existsById(projectId)) {
            throw new ResourceNotFoundException("Project not found with id: " + projectId);
        }
        User currentUser = userRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (currentUser.getRole() != Role.PROJECT_MANAGER) {
            if (currentUser.getRole() == Role.STAKEHOLDER
                    || projectMemberRepository.findByProjectIdAndUserId(projectId, currentUser.getId()).isEmpty()) {
                throw new AccessDeniedException("Only Project Managers or Developer members can trigger embedding retries.");
            }
        }
        int embedded = embeddingService.retryPendingEmbeddings(projectId);
        return ResponseEntity.ok(Map.of("projectId", projectId, "embeddedChunksCount", embedded));
    }
}
