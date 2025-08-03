package com.example.Web_Social.Controller;

import com.example.Web_Social.DTO.ApiResponse;
import com.example.Web_Social.DTO.Group.GroupPostDTO;
import com.example.Web_Social.DTO.Group.GroupPostRequest;
import com.example.Web_Social.Service.GroupPostService;
import com.example.Web_Social.Service.User.CustomUserDetails;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/groups/{groupId}/posts")
@RequiredArgsConstructor
public class GroupPostController {
    private final GroupPostService groupPostService;

    // Tạo bài viết mới trong nhóm
    @PostMapping
    public ResponseEntity<GroupPostDTO> createGroupPost(
            @PathVariable Long groupId,
            @Valid @RequestBody GroupPostRequest request,
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        GroupPostDTO post = groupPostService.createGroupPost(groupId, request, currentUser.getUser().getUserID());
        return new ResponseEntity<>(post, HttpStatus.CREATED);
    }

    // Lấy danh sách bài viết trong nhóm
    @GetMapping
    public ResponseEntity<Page<GroupPostDTO>> getGroupPosts(
            @PathVariable Long groupId,
            @PageableDefault(size = 10, sort = "postCreateAt") Pageable pageable,
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        Page<GroupPostDTO> posts = groupPostService.getGroupPosts(groupId, pageable, currentUser.getUser().getUserID());
        return ResponseEntity.ok(posts);
    }

    // Lấy chi tiết một bài viết trong nhóm
    @GetMapping("/{postId}")
    public ResponseEntity<GroupPostDTO> getGroupPostById(
            @PathVariable Long groupId,
            @PathVariable Long postId,
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        GroupPostDTO post = groupPostService.getGroupPostById(groupId, postId, currentUser.getUser().getUserID());
        return ResponseEntity.ok(post);
    }

    // Cập nhật bài viết trong nhóm
    @PutMapping("/{postId}")
    public ResponseEntity<GroupPostDTO> updateGroupPost(
            @PathVariable Long groupId,
            @PathVariable Long postId,
            @Valid @RequestBody GroupPostRequest request,
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        GroupPostDTO updatedPost = groupPostService.updateGroupPost(groupId, postId, request, currentUser.getUser().getUserID());
        return ResponseEntity.ok(updatedPost);
    }

    // Xóa bài viết trong nhóm
    @DeleteMapping("/{postId}")
    public ResponseEntity<ApiResponse> deleteGroupPost(
            @PathVariable Long groupId,
            @PathVariable Long postId,
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        groupPostService.deleteGroupPost(groupId, postId, currentUser.getUser().getUserID());
        return ResponseEntity.ok(new ApiResponse(true, "Post deleted successfully"));
    }


}