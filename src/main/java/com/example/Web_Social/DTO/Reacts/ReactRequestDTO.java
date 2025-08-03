package com.example.Web_Social.DTO.Reacts;

import com.example.Web_Social.Entity.Comments;
import com.example.Web_Social.Entity.Posts;
import com.example.Web_Social.Entity.Users;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class ReactRequestDTO {

    private Long postID;
    private Long commentID;

    public ReactRequestDTO() {
    }
}
