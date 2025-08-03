package com.example.Web_Social.Controller;

import com.example.Web_Social.DTO.Comments.CommentDTO;
import com.example.Web_Social.DTO.Comments.CommentResponse;
import com.example.Web_Social.DTO.Comments.CreateCommentRequest;
import com.example.Web_Social.Entity.Users;
import com.example.Web_Social.Repository.UsersRepository;
import com.example.Web_Social.Service.CommentService;
import com.example.Web_Social.Service.User.CustomUserDetails;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/comments")
public class CommentController {
    @Autowired
    private CommentService commentService;

    @GetMapping("/posts/{postId}/comments")
    public ResponseEntity<Page<CommentDTO>> getRootComments(
            @PathVariable Long postId,
            @PageableDefault(size = 10) Pageable pageable,
            @AuthenticationPrincipal CustomUserDetails currentUser) {

        Long userId = currentUser != null ? currentUser.getUser().getUserID() : null;
        Page<CommentDTO> result = commentService.getRootCommentsByPost(postId, pageable, userId);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{rootCommentId}/full-context")
    public ResponseEntity<Page<CommentDTO>> getFullCommentContext(
            @PathVariable Long rootCommentId,
            @PageableDefault(size = 20) Pageable pageable,
            @AuthenticationPrincipal CustomUserDetails currentUser) {

        Long userId = currentUser != null ? currentUser.getUser().getUserID() : null;
        Page<CommentDTO> result = commentService.getAllDescendants(rootCommentId, pageable, userId);
        return ResponseEntity.ok(result);
    }

    @PostMapping
    public ResponseEntity<CommentResponse> createComment(
            @RequestBody CreateCommentRequest request,
            @AuthenticationPrincipal CustomUserDetails currentUser) {

        CommentResponse response = commentService.createComment(request, currentUser.getUser().getUserID());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
