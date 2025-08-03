package com.example.Web_Social.Controller;


import com.example.Web_Social.DTO.Group.GroupPostDTO;
import com.example.Web_Social.Service.GroupPostService;
import com.example.Web_Social.Service.User.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/feed/groups")
@RequiredArgsConstructor
public class GroupFeedController {
    private final GroupPostService groupPostService;

    @GetMapping("/joined/posts")
    public ResponseEntity<Page<GroupPostDTO>> getPostsFromJoinedGroups(
            @PageableDefault(size = 10, sort = "postCreateAt", direction = Sort.Direction.DESC) Pageable pageable,
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        Page<GroupPostDTO> posts = groupPostService.getPostsFromJoinedGroups(currentUser.getUser().getUserID(), pageable);
        return ResponseEntity.ok(posts);
    }

    @GetMapping("/public/posts")
    public ResponseEntity<Page<GroupPostDTO>> getPostsFromPublicGroups(
            @PageableDefault(size = 10, sort = "postCreateAt", direction = Sort.Direction.DESC) Pageable pageable,
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        Page<GroupPostDTO> posts = groupPostService.getPostsFromPublicGroups(pageable, currentUser.getUser().getUserID());
        return ResponseEntity.ok(posts);
    }
}
