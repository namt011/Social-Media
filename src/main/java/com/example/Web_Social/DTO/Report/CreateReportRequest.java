package com.example.Web_Social.DTO.Report;

import com.example.Web_Social.Entity.Report;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateReportRequest {
    private Report.ReportType reportType;
    private Long targetId;
    private String reason;

    // Getters and Setters
}