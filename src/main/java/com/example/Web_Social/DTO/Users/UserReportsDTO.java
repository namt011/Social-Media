package com.example.Web_Social.DTO.Users;

import com.example.Web_Social.DTO.Report.ReportDTO;
import lombok.Data;
import java.util.List;

@Data
public class UserReportsDTO {
    private Long userId;
    private List<ReportDTO> reports;
    private Long totalReports;
    private int totalPages;
    private int currentPage;
}
