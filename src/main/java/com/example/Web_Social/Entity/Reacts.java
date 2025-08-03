package com.example.Web_Social.Entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Check;

import java.time.LocalDateTime;

@Entity
@Table(name = "Reacts", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"userid", "postID"}),
        @UniqueConstraint(columnNames = {"userid", "CommentID"})
})
@Check(constraints = "(postID IS NOT NULL AND CommentID IS NULL) OR (postID IS NULL AND CommentID IS NOT NULL)")
@Getter
@Setter
public class Reacts {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long reactID;

    @ManyToOne
    @JoinColumn(name = "userid", referencedColumnName = "userID", nullable = false)
    private Users user;

    @ManyToOne
    @JoinColumn(name = "postID", referencedColumnName = "PostID", nullable = true)
    private Posts post;

    @ManyToOne
    @JoinColumn(name = "CommentID", referencedColumnName = "commentID", nullable = true)
    private Comments comment;

    @Column(name = "KindOfReact", nullable = false)
    private int KindOfReact;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime reactCreateAt;


    public Reacts() {
    }
}
