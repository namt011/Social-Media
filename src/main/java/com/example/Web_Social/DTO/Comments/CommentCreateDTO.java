package com.example.Web_Social.DTO.Comments;

import com.example.Web_Social.DTO.Media.MediaRequest;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class CommentCreateDTO {
    private Long userID;
    private Long postID;
    private String commentContent;
    private Long parentCommentId;
}
