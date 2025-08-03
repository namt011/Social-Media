package com.example.Web_Social.DTO.Posts;

import com.example.Web_Social.DTO.Media.MediaRequest;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class PostUpdateDTO {
    private String subjectOfThePost;
    private String postContent;
    private String privacy;
    private List<MediaRequest> mediaRequests;
}
