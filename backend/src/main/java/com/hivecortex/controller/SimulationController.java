package com.hivecortex.controller;

import com.hivecortex.dto.SimulationRequest;
import com.hivecortex.dto.SimulationResult;
import com.hivecortex.service.SimulationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class SimulationController {

    private final SimulationService simulationService;

    public SimulationController(SimulationService simulationService) {
        this.simulationService = simulationService;
    }

    @PostMapping("/projects/{id}/simulate")
    public ResponseEntity<SimulationResult> simulate(
            @PathVariable("id") UUID projectId,
            @Valid @RequestBody SimulationRequest request,
            Principal principal
    ) {
        return ResponseEntity.ok(simulationService.simulate(projectId, request, principal.getName()));
    }
}
