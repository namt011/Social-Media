package com.example.Web_Social.Controller;

import com.example.Web_Social.DTO.Report.CreateReportRequest;
import com.example.Web_Social.Service.ReportService;
import com.example.Web_Social.Service.User.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {
    private final ReportService reportService;

    @PostMapping
    public ResponseEntity<Void> submitReport(@RequestBody CreateReportRequest request,
                                             @AuthenticationPrincipal CustomUserDetails userDetails) {
        reportService.submitReport(request, userDetails.getUser());
        return ResponseEntity.ok().build();
    }
}

