package com.example.Web_Social.DTO.Posts;

import java.time.LocalDateTime;

public class PostResponseDTO {
    private Long postID;
    private Long userID;
    private String subjectOfThePost;
    private String postContent;
    private LocalDateTime postCreateAt;

    public PostResponseDTO() {
    }

    public PostResponseDTO(Long postID, Long userID, String subjectOfThePost, String postContent, LocalDateTime postCreateAt) {
        this.postID = postID;
        this.userID = userID;
        this.subjectOfThePost = subjectOfThePost;
        this.postContent = postContent;
        this.postCreateAt = postCreateAt;
    }

    // Getters và Setters
    public Long getPostID() {
        return postID;
    }

    public void setPostID(Long postID) {
        this.postID = postID;
    }

    public Long getUserID() {
        return userID;
    }

    public void setUserID(Long userID) {
        this.userID = userID;
    }

    public String getSubjectOfThePost() {
        return subjectOfThePost;
    }

    public void setSubjectOfThePost(String subjectOfThePost) {
        this.subjectOfThePost = subjectOfThePost;
    }

    public String getPostContent() {
        return postContent;
    }

    public void setPostContent(String postContent) {
        this.postContent = postContent;
    }

    public LocalDateTime getPostCreateAt() {
        return postCreateAt;
    }

    public void setPostCreateAt(LocalDateTime postCreateAt) {
        this.postCreateAt = postCreateAt;
    }
}
