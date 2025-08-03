package com.example.Web_Social.DTO.Comments;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateCommentRequest {
    @NotBlank(message = "Content cannot be blank")
    private String content;

    @NotNull(message = "Post ID cannot be null")
    private Long postId;

    private Long parentCommentId; // Optional for replies
}
