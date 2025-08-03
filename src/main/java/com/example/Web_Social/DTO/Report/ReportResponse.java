package com.example.Web_Social.DTO.Report;

import com.example.Web_Social.Entity.Report;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class ReportResponse {
    private Long id;
    private Report.ReportType reportType;
    private String reason;
    private Report.ReportStatus status;
    private LocalDateTime createdAt;

    // Reporter info
    private Long reporterId;
    private String reporterName;

    // Target preview
    private String targetPreview;

    // Target IDs
    private Long reportedUserId;
    private Long reportedPostId;
    private Long reportedCommentId;
    private Long reportedGroupId;

    // Resolution info
    private Long resolvedByUserId;
    private String resolvedByName;
    private LocalDateTime resolvedAt;

    // Getters and Setters
}
