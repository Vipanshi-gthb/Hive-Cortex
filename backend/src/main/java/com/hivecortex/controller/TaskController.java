package com.hivecortex.controller;

import com.hivecortex.dto.CommentRequest;
import com.hivecortex.dto.CommentResponse;
import com.hivecortex.dto.TaskRequest;
import com.hivecortex.dto.TaskResponse;
import com.hivecortex.service.CommentService;
import com.hivecortex.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/tasks")
public class TaskController {

    private final TaskService taskService;
    private final CommentService commentService;

    public TaskController(TaskService taskService, CommentService commentService) {
        this.taskService = taskService;
        this.commentService = commentService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<TaskResponse> getTaskById(
            @PathVariable UUID id,
            Principal principal
    ) {
        TaskResponse response = taskService.getTaskById(id, principal.getName());
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TaskResponse> updateTask(
            @PathVariable UUID id,
            @Valid @RequestBody TaskRequest request,
            Principal principal
    ) {
        TaskResponse response = taskService.updateTask(id, request, principal.getName());
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(
            @PathVariable UUID id,
            Principal principal
    ) {
        taskService.deleteTask(id, principal.getName());
        return ResponseEntity.noContent().build();
    }

    // -------------------------------------------------------------------------
    // Task Comments
    // -------------------------------------------------------------------------

    @GetMapping("/{id}/comments")
    public ResponseEntity<List<CommentResponse>> getComments(
            @PathVariable UUID id,
            Principal principal
    ) {
        List<CommentResponse> comments = commentService.getComments(id, principal.getName());
        return ResponseEntity.ok(comments);
    }

    @PostMapping("/{id}/comments")
    public ResponseEntity<CommentResponse> createComment(
            @PathVariable UUID id,
            @Valid @RequestBody CommentRequest request,
            Principal principal
    ) {
        CommentResponse comment = commentService.createComment(id, request, principal.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(comment);
    }
}
