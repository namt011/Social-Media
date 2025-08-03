package com.example.Web_Social.DTO.Comments;

import com.example.Web_Social.DTO.Users.UserDTO;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
public class CommentDTO {
    private Long commentId;
    private long replyCount;
    private String content;
    private UserDTO user;
    private UserDTO replyToUser; // User của comment cha
    private Long parentCommentId;
    private Long rootCommentId; // Thêm trường mới
    private long reactCount;
    private LocalDateTime commentCreateAt;
    private boolean isLiked;
}

