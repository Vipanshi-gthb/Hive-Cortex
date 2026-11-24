package com.hivecortex.service;

import com.hivecortex.dto.CommentRequest;
import com.hivecortex.dto.CommentResponse;
import com.hivecortex.entity.Comment;
import com.hivecortex.entity.Role;
import com.hivecortex.entity.Task;
import com.hivecortex.entity.User;
import com.hivecortex.exception.ResourceNotFoundException;
import com.hivecortex.repository.CommentRepository;
import com.hivecortex.repository.TaskRepository;
import com.hivecortex.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class CommentService {

    private final CommentRepository commentRepository;
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final ProjectService projectService;

    public CommentService(
            CommentRepository commentRepository,
            TaskRepository taskRepository,
            UserRepository userRepository,
            ProjectService projectService
    ) {
        this.commentRepository = commentRepository;
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
        this.projectService = projectService;
    }

    @Transactional(readOnly = true)
    public List<CommentResponse> getComments(UUID taskId, String currentUserEmail) {
        User currentUser = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", currentUserEmail));

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task", taskId));

        projectService.validateAccess(task.getProject(), currentUser);

        return commentRepository.findByTaskIdOrderByCreatedAtAsc(taskId).stream()
                .map(CommentResponse::fromEntity)
                .toList();
    }

    @Transactional
    public CommentResponse createComment(UUID taskId, CommentRequest request, String currentUserEmail) {
        User currentUser = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", currentUserEmail));

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task", taskId));

        projectService.validateAccess(task.getProject(), currentUser);

        Comment comment = new Comment(task, currentUser, request.getContent());
        Comment savedComment = commentRepository.save(comment);

        return CommentResponse.fromEntity(savedComment);
    }

    @Transactional
    public void deleteComment(UUID commentId, String currentUserEmail) {
        User currentUser = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", currentUserEmail));

        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new ResourceNotFoundException("Comment", commentId));

        boolean isAuthor = comment.getAuthor().getId().equals(currentUser.getId());
        boolean isProjectManager = currentUser.getRole() == Role.PROJECT_MANAGER;

        if (!isAuthor && !isProjectManager) {
            throw new AccessDeniedException("Only the comment author or a Project Manager can delete this comment.");
        }

        commentRepository.delete(comment);
    }
}
