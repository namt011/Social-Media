package com.example.Web_Social.DTO.Reacts;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DeleteReactRequestDTO {
    private Long postId;    // Optional
    private Long commentId; // Optional

}
