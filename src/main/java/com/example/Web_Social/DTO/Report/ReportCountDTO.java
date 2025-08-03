package com.example.Web_Social.DTO.Report;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ReportCountDTO {
    private Long userId;
    private String username;
    private String fullName;
    private Long reportCount;
}
