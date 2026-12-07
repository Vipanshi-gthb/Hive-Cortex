package com.hivecortex.controller;

import com.hivecortex.dto.DocumentChunkResponse;
import com.hivecortex.dto.DocumentResponse;
import com.hivecortex.service.DocumentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.security.Principal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class DocumentController {

    private final DocumentService documentService;

    public DocumentController(DocumentService documentService) {
        this.documentService = documentService;
    }

    @PostMapping(value = "/projects/{id}/documents", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<DocumentResponse> uploadDocument(
            @PathVariable("id") UUID projectId,
            @RequestParam("file") MultipartFile file,
            Principal principal
    ) {
        DocumentResponse response = documentService.uploadDocument(projectId, file, principal.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/projects/{id}/documents")
    public ResponseEntity<List<DocumentResponse>> listProjectDocuments(
            @PathVariable("id") UUID projectId,
            Principal principal
    ) {
        return ResponseEntity.ok(documentService.listProjectDocuments(projectId, principal.getName()));
    }

    @GetMapping("/documents/{id}/chunks")
    public ResponseEntity<List<DocumentChunkResponse>> getDocumentChunks(
            @PathVariable("id") UUID documentId,
            Principal principal
    ) {
        return ResponseEntity.ok(documentService.getDocumentChunks(documentId, principal.getName()));
    }

    @DeleteMapping("/documents/{id}")
    public ResponseEntity<Void> deleteDocument(
            @PathVariable("id") UUID documentId,
            Principal principal
    ) {
        documentService.deleteDocument(documentId, principal.getName());
        return ResponseEntity.noContent().build();
    }
}
