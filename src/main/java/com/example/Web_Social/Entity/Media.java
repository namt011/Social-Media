package com.example.Web_Social.Entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
@Entity
@Getter
@Setter
public class Media {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long mediaID;

    private String url; // Link đến ảnh/video
    private String type; // Type có thể là "image", "video" hoặc các loại khác

    private String publicId;

    @ManyToOne
    @JoinColumn(name = "post_id", referencedColumnName = "PostID")
    private Posts post;

    @ManyToOne
    @JoinColumn(name = "comment_id", referencedColumnName = "commentID")
    private Comments comment;

}

