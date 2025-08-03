package com.example.Web_Social.Entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "Posts")
@Getter
@Setter
public class Posts {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long postID;

    @ManyToOne
    @JoinColumn(name = "userid", referencedColumnName = "userID", nullable = false)
    private Users user;

    @Column(name="privacy")
    private String privacy;

    @Column(name = "SubjectOfThePost", nullable = true)
    private String subjectOfThePost;

    @Column(name = "Content", nullable = false, columnDefinition = "MEDIUMTEXT")
    private String postContent;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime postCreateAt;


    // Khóa ngoại đến bài viết được chia sẻ
    @ManyToOne
    @JoinColumn(name = "shared_post_id", referencedColumnName = "postID")
    private Posts sharedPost;  // Liên kết với bài viết gốc

    @OneToMany(mappedBy = "post")
    private List<Reacts> reacts = new ArrayList<>();

    @OneToMany(mappedBy = "post")
    private List<Comments> comments = new ArrayList<>();

    @OneToMany(mappedBy = "post", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Media> media = new ArrayList<>();

    // Thêm vào class Posts
    @ManyToOne
    @JoinColumn(name = "group_id")
    private Group group; // null nếu là post thường

    // Helper methods
    public void addMedia(Media mediaItem) {
        media.add(mediaItem);
        mediaItem.setPost(this);
    }

    public void removeMedia(Media mediaItem) {
        media.remove(mediaItem);
        mediaItem.setPost(null);
    }

    public Posts() {
    }



}
