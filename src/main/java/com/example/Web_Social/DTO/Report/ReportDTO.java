package com.example.Web_Social.DTO.Report;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ReportDTO {
    private Long id;
    private String reportType;

    private Long reporterId;
    private String reporterName;

    private Long reportedUserId;
    private String reportedUserName;

    private Long reportedPostId;
    private Long reportedCommentId;
    private Long reportedGroupId;

    private String reason;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime resolvedAt;

    private Long resolvedById;
    private String resolvedByName;
}