package com.example.Web_Social.Entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Entity
@Table(name = "notifications")
@Getter
@Setter
public class Notification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long NotificationID;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private Users user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false,length = 50)
    private NotificationType type;

    private String content;
    private boolean isRead = false;

    @ManyToOne
    @JoinColumn(name = "related_user_id")
    private Users relatedUser;

    @ManyToOne
    @JoinColumn(name = "post_id")
    private Posts post;

    @ManyToOne
    @JoinColumn(name = "comment_id")
    private Comments comment;

    private LocalDateTime createdAt;

    @ManyToOne
    @JoinColumn(name = "group_id")
    private Group group;

    private String reportActionType;

    public enum NotificationType {
        FRIEND_REQUEST,
        FRIEND_ACCEPTED,
        FRIEND_DECLINED,
        POST_LIKE,
        COMMENT,
        GROUP_INVITE,
        REPLY,
        REPORT_ACTION
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}