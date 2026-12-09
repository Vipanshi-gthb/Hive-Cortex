package com.hivecortex.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Auth & role verification endpoints used by the Dashboard and PM Console probes.
 */
@RestController
@RequestMapping("/api/v1/debug")
public class DebugSecurityController {

    /**
     * Protected debug endpoint requiring authentication.
     */
    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> getAuthenticatedUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            return ResponseEntity.status(401).body(Map.of("error", "Not authenticated"));
        }
        return ResponseEntity.ok(Map.of(
                "principal", auth.getPrincipal(),
                "authorities", auth.getAuthorities().stream().map(Object::toString).toList()
        ));
    }

    /**
     * Role-restricted debug endpoint for PROMPT 010 verification.
     * Restricted strictly to users with the PROJECT_MANAGER role.
     */
    @GetMapping("/pm-only")
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('PROJECT_MANAGER')")
    public ResponseEntity<Map<String, String>> pmOnlyAccess() {
        return ResponseEntity.ok(Map.of(
                "message", "Access granted: You are an authorized PROJECT_MANAGER."
        ));
    }

}
