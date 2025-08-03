package com.example.Web_Social.Entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "Comments")
@Getter
@Setter
public class Comments {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long commentID;

    @ManyToOne
    @JoinColumn(name = "userid", referencedColumnName = "userID", nullable = false)
    private Users user;

    @ManyToOne
    @JoinColumn(name = "parent_comment_id", referencedColumnName = "commentID")
    private Comments parentComment;

    @Column(name = "root_comment_id")
    private Long rootCommentId;

    @OneToMany(mappedBy = "parentComment", cascade = CascadeType.ALL)
    private List<Comments> replies = new ArrayList<>();

    @ManyToOne
    @JoinColumn(name = "PostID", referencedColumnName = "PostID", nullable = false)
    private Posts post;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime commentCreateAt;

    @Column(name = "content", nullable = false, columnDefinition = "NVARCHAR(1023)")
    private String commentContent;

    @Column(name = "is_deleted", nullable = false, columnDefinition = "BOOLEAN DEFAULT FALSE")
    private boolean isDeleted = false;


    public Comments() {
    }


}
