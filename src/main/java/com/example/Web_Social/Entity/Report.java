package com.example.Web_Social.Entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "reports")
@Getter
@Setter
public class Report {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "reporter_id", nullable = false)
    private Users reporter;

    @Enumerated(EnumType.STRING)
    private ReportType reportType;

    @ManyToOne
    @JoinColumn(name = "reported_user_id")
    private Users reportedUser;

    @ManyToOne
    @JoinColumn(name = "reported_post_id")
    private Posts reportedPost;

    @ManyToOne
    @JoinColumn(name = "reported_comment_id")
    private Comments reportedComment;

    private String reason;

    @Enumerated(EnumType.STRING)
    private ReportStatus status = ReportStatus.PENDING;

    @ManyToOne
    @JoinColumn(name = "resolved_by")
    private Users resolvedBy;

    private LocalDateTime createdAt;

    private LocalDateTime resolvedAt;

    @ManyToOne
    @JoinColumn(name = "reported_group_id")
    private Group reportedGroup; // Thêm trường mới

    public enum ReportType {
        USER, POST, COMMENT, GROUP
    }

    public enum ReportStatus {
        PENDING, RESOLVED
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}
