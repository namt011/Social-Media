package com.example.Web_Social.Service;

import com.example.Web_Social.DTO.Report.ReportCountDTO;
import com.example.Web_Social.DTO.Report.ReportDTO;
import com.example.Web_Social.DTO.Users.AdminUserDTO;
import com.example.Web_Social.DTO.Users.UserReportsDTO;
import com.example.Web_Social.Entity.Report;
import com.example.Web_Social.Entity.Users;
import com.example.Web_Social.Exceptions.ResourceNotFoundException;
import com.example.Web_Social.Repository.ReportRepository;
import com.example.Web_Social.Repository.UsersRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AdminService {

    private final UsersRepository usersRepository;
    private final ReportRepository reportRepository;

    @Autowired
    public AdminService(UsersRepository usersRepository, ReportRepository reportRepository) {
        this.usersRepository = usersRepository;
        this.reportRepository = reportRepository;
    }

    public Page<AdminUserDTO> getAllUsers(String search, Pageable pageable) {
        Page<Users> usersPage;

        if (search != null && !search.isEmpty()) {
            usersPage = usersRepository.findByUserFirstNameContainingOrUserLastNameContainingOrAccount_EmailContainingOrAccount_UsernameContaining(
                    search, search, search, search, pageable);
        } else {
            usersPage = usersRepository.findAll(pageable);
        }

        return usersPage.map(this::convertToAdminUserDTO);
    }

    public AdminUserDTO getUserDetails(Long userId) {
        Users user = usersRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
        AdminUserDTO adminUserDTO = convertToAdminUserDTO(user);

        // Add report count to user details
        Long reportCount = reportRepository.countAllReportsRelatedToUser(userId);
        adminUserDTO.setReportCount(reportCount);

        return adminUserDTO;
    }

    @Transactional
    public AdminUserDTO banUser(Long userId, LocalDateTime until, Users adminUser) {
        Users user = usersRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        user.setIsBanned(true);
        user.setSuspendedUntil(until);
        usersRepository.save(user);

        return convertToAdminUserDTO(user);
    }

    @Transactional
    public AdminUserDTO unbanUser(Long userId, Users adminUser) {
        Users user = usersRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        user.setIsBanned(false);
        user.setSuspendedUntil(null);
        usersRepository.save(user);

        return convertToAdminUserDTO(user);
    }

    public List<ReportCountDTO> getUsersWithReportCounts(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return reportRepository.findUsersWithReportCounts(pageable);
    }

    public UserReportsDTO getUserReports(Long userId, int page, int size) {
        usersRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        Pageable pageable = PageRequest.of(page, size);
        Page<Report> reports = reportRepository.findAllReportsRelatedToUser(userId, pageable);

        List<ReportDTO> reportDTOs = reports.getContent().stream()
                .map(this::convertToReportDTO)
                .collect(Collectors.toList());

        UserReportsDTO userReportsDTO = new UserReportsDTO();
        userReportsDTO.setUserId(userId);
        userReportsDTO.setReports(reportDTOs);
        userReportsDTO.setTotalReports(reports.getTotalElements());
        userReportsDTO.setTotalPages(reports.getTotalPages());
        userReportsDTO.setCurrentPage(reports.getNumber());

        return userReportsDTO;
    }

    public Map<String, Object> getReportsDashboard(Users adminUser) {
        Map<String, Object> dashboard = new HashMap<>();

        // Get total reports count
        long totalReports = reportRepository.count();

        // Get pending reports count
        long pendingReports = reportRepository.countByStatus(Report.ReportStatus.PENDING);

        // Get report counts by type
        Map<Report.ReportType, Long> reportsByType = reportRepository.countByReportType();

        // Get most reported users (top 5)
        List<ReportCountDTO> mostReportedUsers = reportRepository.findMostReportedUsers(PageRequest.of(0, 5));

        // You can customize the dashboard based on admin user if needed
        dashboard.put("totalReports", totalReports);
        dashboard.put("pendingReports", pendingReports);
        dashboard.put("reportsByType", reportsByType);
        dashboard.put("mostReportedUsers", mostReportedUsers);
        dashboard.put("adminId", adminUser.getUserID()); // Add admin info if needed

        return dashboard;
    }

    private AdminUserDTO convertToAdminUserDTO(Users user) {
        AdminUserDTO dto = new AdminUserDTO();
        dto.setUserId(user.getUserID());
        dto.setUsername(user.getAccount().getUsername());
        dto.setEmail(user.getAccount().getEmail());
        dto.setFirstName(user.getUserFirstName());
        dto.setLastName(user.getUserLastName());
        dto.setCreatedAt(user.getUserCreateAt());
        dto.setIsBanned(user.getIsBanned());
        dto.setSuspendedUntil(user.getSuspendedUntil());
        dto.setRole(user.getAccount().getRole());
        dto.setUserImageAvatar(user.getUserImageAvatar());

        Long reportCount = reportRepository.countAllReportsRelatedToUser(user.getUserID());
        System.out.println("User ID: " + user.getUserID() + ", Report Count: " + reportCount);
        dto.setReportCount(reportCount);

        return dto;
    }

    private ReportDTO convertToReportDTO(Report report) {
        ReportDTO dto = new ReportDTO();
        dto.setId(report.getId());
        dto.setReportType(report.getReportType().toString());

        if (report.getReporter() != null) {
            dto.setReporterId(report.getReporter().getUserID());
            dto.setReporterName(report.getReporter().getUserFirstName() + " " + report.getReporter().getUserLastName());
        }

        if (report.getReportedUser() != null) {
            dto.setReportedUserId(report.getReportedUser().getUserID());
            dto.setReportedUserName(report.getReportedUser().getUserFirstName() + " " + report.getReportedUser().getUserLastName());
        }

        if (report.getReportedPost() != null) {
            dto.setReportedPostId(report.getReportedPost().getPostID());
        }

        if (report.getReportedComment() != null) {
            dto.setReportedCommentId(report.getReportedComment().getCommentID());
        }

        if (report.getReportedGroup() != null) {
            dto.setReportedGroupId(report.getReportedGroup().getGroupID());
        }

        dto.setReason(report.getReason());
        dto.setStatus(report.getStatus().toString());
        dto.setCreatedAt(report.getCreatedAt());
        dto.setResolvedAt(report.getResolvedAt());

        if (report.getResolvedBy() != null) {
            dto.setResolvedById(report.getResolvedBy().getUserID());
            dto.setResolvedByName(report.getResolvedBy().getUserFirstName() + " " + report.getResolvedBy().getUserLastName());
        }

        return dto;
    }
}