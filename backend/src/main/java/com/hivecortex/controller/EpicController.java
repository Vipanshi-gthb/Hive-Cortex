package com.hivecortex.controller;

import com.hivecortex.dto.EpicRequest;
import com.hivecortex.dto.EpicResponse;
import com.hivecortex.service.EpicService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/epics")
public class EpicController {

    private final EpicService epicService;

    public EpicController(EpicService epicService) {
        this.epicService = epicService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<EpicResponse> getEpicById(
            @PathVariable UUID id,
            Principal principal
    ) {
        EpicResponse response = epicService.getEpicById(id, principal.getName());
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<EpicResponse> updateEpic(
            @PathVariable UUID id,
            @Valid @RequestBody EpicRequest request,
            Principal principal
    ) {
        EpicResponse response = epicService.updateEpic(id, request, principal.getName());
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEpic(
            @PathVariable UUID id,
            Principal principal
    ) {
        epicService.deleteEpic(id, principal.getName());
        return ResponseEntity.noContent().build();
    }
}
