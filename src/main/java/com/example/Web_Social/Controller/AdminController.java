package com.example.Web_Social.Controller;

import com.example.Web_Social.DTO.Report.ReportCountDTO;
import com.example.Web_Social.DTO.Report.ReportResponse;
import com.example.Web_Social.DTO.Report.ResolveReportRequest;
import com.example.Web_Social.DTO.Users.AdminUserDTO;
import com.example.Web_Social.DTO.Users.InterestDTO;
import com.example.Web_Social.DTO.Users.UserReportsDTO;
import com.example.Web_Social.Entity.Report;
import com.example.Web_Social.Service.AdminService;
import com.example.Web_Social.Service.ReportService;
import com.example.Web_Social.Service.User.CustomUserDetails;
import com.example.Web_Social.Service.User.UserInterestService;
import com.example.Web_Social.Service.User.UsersService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;
    private final ReportService reportService;
    private final UserInterestService userInterestService;

    @GetMapping("/{userId}/interests")
    public ResponseEntity<List<InterestDTO>> getUserInterests(@PathVariable Long userId) {
        return ResponseEntity.ok(userInterestService.getUserInterests(userId));
    }

    @GetMapping("/users")
    public ResponseEntity<Page<AdminUserDTO>> getAllUsers(
            @RequestParam(required = false) String search,
            @PageableDefault(size = 10, sort = "userID") Pageable pageable,
            @AuthenticationPrincipal CustomUserDetails adminDetails) {
        // Here we're not using adminDetails yet, but it's available if needed
        return ResponseEntity.ok(adminService.getAllUsers(search, pageable));
    }

    @GetMapping("/users/{userId}")
    public ResponseEntity<AdminUserDTO> getUserDetails(
            @PathVariable Long userId,
            @AuthenticationPrincipal CustomUserDetails adminDetails) {
        // Here we're not using adminDetails yet, but it's available if needed
        return ResponseEntity.ok(adminService.getUserDetails(userId));
    }

    @PutMapping("/users/{userId}/ban")
    public ResponseEntity<AdminUserDTO> banUser(
            @PathVariable Long userId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime until,
            @AuthenticationPrincipal CustomUserDetails adminDetails) {
        // Using adminDetails to track which admin performed the ban action
        return ResponseEntity.ok(adminService.banUser(userId, until, adminDetails.getUser()));
    }

    @PutMapping("/users/{userId}/unban")
    public ResponseEntity<AdminUserDTO> unbanUser(
            @PathVariable Long userId,
            @AuthenticationPrincipal CustomUserDetails adminDetails) {
        // Using adminDetails to track which admin performed the unban action
        return ResponseEntity.ok(adminService.unbanUser(userId, adminDetails.getUser()));
    }

    @GetMapping("/reports/users")
    public ResponseEntity<List<ReportCountDTO>> getUsersWithReportCounts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal CustomUserDetails adminDetails) {
        // Here we're not using adminDetails yet, but it's available if needed
        return ResponseEntity.ok(adminService.getUsersWithReportCounts(page, size));
    }

    @GetMapping("/reports/users/{userId}")
    public ResponseEntity<UserReportsDTO> getUserReports(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal CustomUserDetails adminDetails) {
        // Here we're not using adminDetails yet, but it's available if needed
        return ResponseEntity.ok(adminService.getUserReports(userId, page, size));
    }

    @GetMapping("/dashboard/reports")
    public ResponseEntity<Map<String, Object>> getReportsDashboard(
            @AuthenticationPrincipal CustomUserDetails adminDetails) {
        // We can use adminDetails to customize dashboard data for the admin
        return ResponseEntity.ok(adminService.getReportsDashboard(adminDetails.getUser()));
    }

    // Lấy tất cả report
    @GetMapping("/reports")
    public ResponseEntity<Page<ReportResponse>> getAllReports(
            @RequestParam(required = false) Report.ReportStatus status,
            @RequestParam(required = false) Report.ReportType type,
            @RequestParam(required = false) Long userId, // Thêm tham số userId
            @PageableDefault(sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

        return ResponseEntity.ok(reportService.getReports(status, type, userId, pageable));
    }

    // Phản hồi report
    @PutMapping("/reports/{reportId}/resolve")
    public ResponseEntity<Void> resolveReport(
            @PathVariable Long reportId,
            @RequestBody ResolveReportRequest request,
            @AuthenticationPrincipal CustomUserDetails adminDetails) {
        reportService.resolveReport(reportId, adminDetails.getUser(), request);
        return ResponseEntity.ok().build();
    }
}