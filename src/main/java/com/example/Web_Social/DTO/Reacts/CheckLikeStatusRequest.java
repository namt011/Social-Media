package com.example.Web_Social.DTO.Reacts;


import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CheckLikeStatusRequest {
    private Long postId;
    private Long commentId;

}
