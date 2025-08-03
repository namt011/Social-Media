package com.example.Web_Social.DTO.Posts;

import com.example.Web_Social.DTO.Media.MediaDTO;
import com.example.Web_Social.DTO.Users.UserToPostDTO;
import com.example.Web_Social.Entity.Media;
import com.example.Web_Social.Entity.Users;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class PostDTO {
    private Long postID;
    private UserToPostDTO user;
    private LocalDateTime postCreateAt;
    private String SubjectOfThePost;
    private String postContent;
    private int likesCount;  // Đếm số lượng likes
    private int commentCount;  // Đếm số lượng comments
    private MediaDTO media;
    private PostDTO sharedPost;
    private String privacy;
    private boolean isOwner;

    private boolean isLiked;

    // Getters và Setters
}

