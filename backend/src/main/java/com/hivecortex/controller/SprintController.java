package com.hivecortex.controller;

import com.hivecortex.dto.SprintRequest;
import com.hivecortex.dto.SprintResponse;
import com.hivecortex.service.SprintService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/sprints")
public class SprintController {

    private final SprintService sprintService;

    public SprintController(SprintService sprintService) {
        this.sprintService = sprintService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<SprintResponse> getSprintById(
            @PathVariable UUID id,
            Principal principal
    ) {
        SprintResponse response = sprintService.getSprintById(id, principal.getName());
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<SprintResponse> updateSprint(
            @PathVariable UUID id,
            @Valid @RequestBody SprintRequest request,
            Principal principal
    ) {
        SprintResponse response = sprintService.updateSprint(id, request, principal.getName());
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSprint(
            @PathVariable UUID id,
            Principal principal
    ) {
        sprintService.deleteSprint(id, principal.getName());
        return ResponseEntity.noContent().build();
    }
}
