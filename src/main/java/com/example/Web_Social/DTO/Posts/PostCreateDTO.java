package com.example.Web_Social.DTO.Posts;

import com.example.Web_Social.DTO.Media.MediaRequest;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class PostCreateDTO {
    private String subjectOfThePost;

    private String postContent;

    private List<MediaRequest> mediaRequests;
    private Long sharedPostId;
    private String privacy;

    public PostCreateDTO() {
    }


}
