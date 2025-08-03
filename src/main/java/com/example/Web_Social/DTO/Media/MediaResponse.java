package com.example.Web_Social.DTO.Media;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MediaResponse {
    private Long mediaId;
    private String url;
    private String type;
    private Long postId;
    private Long commentId;
}