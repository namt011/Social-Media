package com.example.Web_Social.DTO.Media;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class MediaDTO {
    private List<String> images = new ArrayList<>();
    private List<String> videos = new ArrayList<>();
}
