package com.example.Web_Social.DTO.Group;

import com.example.Web_Social.DTO.Media.MediaRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import java.util.List;

@Data
public class GroupPostRequest {
    @NotBlank(message = "Nội dung bài viết không được để trống")
    @Size(max = 5000, message = "Nội dung bài viết không quá 5000 ký tự")
    private String content;

    @Valid
    private List<MediaRequest> mediaIds;
}