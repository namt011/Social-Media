package com.example.Web_Social.DTO.Comments;

import com.example.Web_Social.DTO.Users.UserDTO;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class CommentResponse {
    private Long commentId;
    private String content;
    private UserDTO user;
    private Long parentCommentId;
    private Long rootCommentId;
    private LocalDateTime createdAt;
    private UserDTO replyToUser; // Only populated for replies
}