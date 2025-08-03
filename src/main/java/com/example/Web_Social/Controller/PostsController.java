package com.example.Web_Social.Controller;

import com.example.Web_Social.DTO.Posts.PostCreateDTO;
import com.example.Web_Social.DTO.Posts.PostDTO;
import com.example.Web_Social.DTO.Posts.PostUpdateDTO;
import com.example.Web_Social.Service.PostService;
import com.example.Web_Social.Service.User.CustomUserDetails;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/posts")
public class PostsController {

    @Autowired
    private PostService postService;

    @GetMapping("/{id}")
    public ResponseEntity<PostDTO> getPostById(@PathVariable Long id, @AuthenticationPrincipal CustomUserDetails currentUser ) {
        PostDTO postDTO = postService.getPostById(id,currentUser.getUser().getUserID());
        return ResponseEntity.ok(postDTO);
    }

    @GetMapping("/search")
    public ResponseEntity<Page<PostDTO>> searchPosts(
            @RequestParam String query,
            @RequestParam(defaultValue = "0") int page,
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("postCreateAt").descending());
        Page<PostDTO> results = postService.searchPosts(query,currentUser.getUser().getUserID(),pageable);
        return ResponseEntity.ok(results);
    }

    // New endpoint for updating posts
    @PutMapping("/{id}")
    public ResponseEntity<PostDTO> updatePost(
            @PathVariable Long id,
            @RequestBody PostUpdateDTO updatePostDTO,
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        Long userId = currentUser.getUser().getUserID();
        PostDTO updatedPost = postService.updatePost(id, updatePostDTO, userId);
        return ResponseEntity.ok(updatedPost);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePost(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        postService.deletePost(id, currentUser.getUser().getUserID());
        return ResponseEntity.noContent().build();
    }
    // Get all posts by userID and order by postCreateAt
    @GetMapping("/users/{userId}/posts")
    public ResponseEntity<Page<PostDTO>> getUserPosts(
            @PathVariable Long userId,
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "desc") String sort) {

        // Validate sort direction
        Sort.Direction direction = sort.equalsIgnoreCase("asc")
                ? Sort.Direction.ASC
                : Sort.Direction.DESC;

        // Tạo Pageable với sắp xếp mặc định
        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(direction, "postCreateAt")
        );

        return ResponseEntity.ok(postService.getPostsByUserId(userId,currentUser.getUser().getUserID(),pageable));
    }

    // API để tạo bài viết mới
    @PostMapping("/create")
    public ResponseEntity<PostDTO> createPost(
            @RequestBody PostCreateDTO createPostDTO,
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        Long userId = currentUser.getUser().getUserID();
        PostDTO createdPost = postService.createPost(createPostDTO, userId);
        return ResponseEntity.ok(createdPost);
    }
    // API phân trang các bài viết
    @GetMapping
    public ResponseEntity<Page<PostDTO>> getPosts(
            @RequestParam int page,
            @RequestParam int limit,
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        Long userId = currentUser.getUser().getUserID();
        return ResponseEntity.ok(postService.getAllPostsPaginated(page, limit, userId));
    }

    @GetMapping("/shared")
    public ResponseEntity<Page<PostDTO>> getSharedPosts(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Long userId = currentUser.getUser().getUserID();
        Pageable pageable = PageRequest.of(page, size, Sort.by("postCreateAt").descending());
        Page<PostDTO> posts = postService.getSharedPosts(userId, pageable);
        return ResponseEntity.ok(posts);
    }

    @GetMapping("/liked")
    public ResponseEntity<Page<PostDTO>> getLikedPosts(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Long userId = currentUser.getUser().getUserID();
        Pageable pageable = PageRequest.of(page, size, Sort.by("reactCreateAt").descending());
        Page<PostDTO> posts = postService.getLikedPosts(userId, pageable);
        return ResponseEntity.ok(posts);
    }

    @GetMapping("/friends")
    public ResponseEntity<Page<PostDTO>> getFriendsPosts(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Long userId = currentUser.getUser().getUserID();
        Pageable pageable = PageRequest.of(page, size, Sort.by("postCreateAt").descending());
        Page<PostDTO> posts = postService.getFriendsPosts(userId, pageable);
        return ResponseEntity.ok(posts);
    }

    @GetMapping("/users/{userId}/shared-posts")
    public ResponseEntity<Page<PostDTO>> getUserSharedPosts(
            @PathVariable Long userId,
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("postCreateAt").descending());
        Page<PostDTO> posts = postService.getSharedPostsByUserId(userId, currentUser.getUser().getUserID(), pageable);
        return ResponseEntity.ok(posts);
    }
}
