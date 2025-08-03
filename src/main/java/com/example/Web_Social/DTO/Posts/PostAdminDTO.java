package com.example.Web_Social.DTO.Posts;

import com.example.Web_Social.Entity.Posts;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class PostAdminDTO {
    private Long postId;
    private Long userId;
    private String userFullName;
    private String content;
    private String privacy;
    private LocalDateTime createdAt;
    private Long reactCount;
    private Long commentCount;
    private Long reportCount;

    public static PostAdminDTO fromEntity(Posts post, Long reportCount) {
        PostAdminDTO dto = new PostAdminDTO();
        dto.setPostId(post.getPostID());
        dto.setUserId(post.getUser().getUserID());
        dto.setUserFullName(post.getUser().getUserFirstName() + " " + post.getUser().getUserLastName());
        dto.setContent(post.getPostContent());
        dto.setPrivacy(post.getPrivacy());
        dto.setCreatedAt(post.getPostCreateAt());
        dto.setReportCount(reportCount);
        return dto;
    }
}