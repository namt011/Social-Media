package com.example.Web_Social.Service;

import com.example.Web_Social.Component.ReportSpecification;
import com.example.Web_Social.DTO.Report.CreateReportRequest;
import com.example.Web_Social.DTO.Report.ReportResponse;
import com.example.Web_Social.DTO.Report.ResolveReportRequest;
import com.example.Web_Social.Entity.*;
import com.example.Web_Social.Repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReportService {
    // Constants
    private static final Set<String> VALID_ACTIONS = Set.of("DELETE", "BAN", "SUSPEND", "WARN");
    private static final int PREVIEW_MAX_LENGTH = 50;
    private static final int SUSPENSION_DAYS = 7;
    private static final String DELETED_USER_MESSAGE = "[Người dùng đã bị xóa]";
    private static final String DELETED_POST_MESSAGE = "[Bài viết đã bị xóa]";
    private static final String DELETED_COMMENT_MESSAGE = "[Bình luận đã bị xóa]";
    private static final String DELETED_GROUP_MESSAGE = "[Nhóm đã bị xóa]";

    // Repositories
    private final ReportRepository reportRepository;
    private final UsersRepository userRepository;
    private final PostRepository postRepository;
    private final CommentRepository commentRepository;
    private final GroupRepository groupRepository;

    // Services
    private final NotificationService notificationService;

    /**
     * Creates and submits a new report
     *
     * @param request  Report details
     * @param reporter User submitting the report
     */
    public void submitReport(CreateReportRequest request, Users reporter) {
        Report report = new Report();
        report.setReporter(reporter);
        report.setReportType(request.getReportType());
        report.setReason(request.getReason());

        // Set the reported entity based on report type
        setReportedEntity(report, request);

        reportRepository.save(report);
    }

    /**
     * Sets the appropriate reported entity based on report type
     */
    private void setReportedEntity(Report report, CreateReportRequest request) {
        Long targetId = request.getTargetId();

        switch (request.getReportType()) {
            case USER -> report.setReportedUser(
                    userRepository.findById(targetId)
                            .orElseThrow(() -> new RuntimeException("User not found"))
            );
            case POST -> report.setReportedPost(
                    postRepository.findById(targetId)
                            .orElseThrow(() -> new RuntimeException("Post not found"))
            );
            case COMMENT -> report.setReportedComment(
                    commentRepository.findById(targetId)
                            .orElseThrow(() -> new RuntimeException("Comment not found"))
            );
            case GROUP -> report.setReportedGroup(
                    groupRepository.findById(targetId)
                            .orElseThrow(() -> new RuntimeException("Group not found"))
            );
        }
    }

    public Page<ReportResponse> getReports(Report.ReportStatus status,
                                           Report.ReportType type,
                                           Long userId,
                                           Pageable pageable) {
        Specification<Report> spec = ReportSpecification.withFilters(status, type, userId);
        Page<Report> reports = reportRepository.findAll(spec, pageable);
        return reports.map(this::convertToReportResponse);
    }


    private ReportResponse convertToReportResponse(Report report) {
        ReportResponse response = new ReportResponse();

        // Map basic fields
        response.setId(report.getId());
        response.setReportType(report.getReportType());
        response.setReason(report.getReason());
        response.setStatus(report.getStatus());
        response.setCreatedAt(report.getCreatedAt());

        // Map reporter info
        mapReporterInfo(response, report);

        // Map target preview based on report type
        mapTargetPreview(response, report);

        // Map resolution info
        mapResolutionInfo(response, report);

        return response;
    }

    private void mapReporterInfo(ReportResponse response, Report report) {
        if (report.getReporter() != null) {
            response.setReporterId(report.getReporter().getUserID());
            response.setReporterName(formatUserName(report.getReporter()));
        }
    }

    private void mapResolutionInfo(ReportResponse response, Report report) {
        if (report.getResolvedBy() != null) {
            response.setResolvedByUserId(report.getResolvedBy().getUserID());
            response.setResolvedByName(formatUserName(report.getResolvedBy()));
        }
        response.setResolvedAt(report.getResolvedAt());
    }

    private void mapTargetPreview(ReportResponse response, Report report) {
        switch (report.getReportType()) {
            case USER -> mapUserPreview(response, report.getReportedUser());
            case POST -> mapPostPreview(response, report.getReportedPost());
            case COMMENT -> mapCommentPreview(response, report.getReportedComment());
            case GROUP -> mapGroupPreview(response, report.getReportedGroup());
        }
    }


    private String formatUserName(Users user) {
        return user.getUserLastName() + " " + user.getUserFirstName();
    }


    private void mapUserPreview(ReportResponse response, Users user) {
        if (user != null) {
            response.setTargetPreview(formatUserName(user));
            response.setReportedUserId(user.getUserID());
        } else {
            response.setTargetPreview(DELETED_USER_MESSAGE);
        }
    }


    private void mapPostPreview(ReportResponse response, Posts post) {
        if (post != null) {
            response.setTargetPreview(truncateContent(post.getPostContent()));
            response.setReportedPostId(post.getPostID());
        } else {
            response.setTargetPreview(DELETED_POST_MESSAGE);
        }
    }


    private void mapCommentPreview(ReportResponse response, Comments comment) {
        if (comment != null) {
            response.setTargetPreview(truncateContent(comment.getCommentContent()));
            response.setReportedCommentId(comment.getCommentID());
        } else {
            response.setTargetPreview(DELETED_COMMENT_MESSAGE);
        }
    }


    private void mapGroupPreview(ReportResponse response, Group group) {
        if (group != null) {
            response.setTargetPreview(group.getName());
            response.setReportedGroupId(group.getGroupID());
        } else {
            response.setTargetPreview(DELETED_GROUP_MESSAGE);
        }
    }


    private String truncateContent(String content) {
        if (content == null) return "";
        return content.length() > PREVIEW_MAX_LENGTH
                ? content.substring(0, PREVIEW_MAX_LENGTH - 3) + "..."
                : content;
    }


    public void resolveReport(Long reportId, Users admin, ResolveReportRequest request) {
        Report report = reportRepository.findById(reportId)
                .orElseThrow(() -> new RuntimeException("Report not found"));

        validateAction(request.getAction());

        // Update report resolution details
        report.setResolvedBy(admin);
        report.setResolvedAt(LocalDateTime.now());
        report.setStatus(Report.ReportStatus.RESOLVED);

        // Handle the report based on type
        handleReportByType(report, request.getAction());

        // Send custom notification if provided
        if (request.getCustomMessage() != null && !request.getCustomMessage().isEmpty()) {
            sendCustomNotification(report, request.getAction(), request.getCustomMessage());
        }

        reportRepository.save(report);
    }

    /**
     * Validates that the action is supported
     */
    private void validateAction(String action) {
        if (!VALID_ACTIONS.contains(action.toUpperCase())) {
            throw new IllegalArgumentException("Action không hợp lệ");
        }
    }

    /**
     * Routes report handling based on report type
     */
    private void handleReportByType(Report report, String action) {
        switch (report.getReportType()) {
            case USER -> handleUserReport(report, action);
            case POST -> handlePostReport(report, action);
            case COMMENT -> handleCommentReport(report, action);
            case GROUP -> handleGroupReport(report, action);
        }
    }

    /**
     * Handles resolution for post reports
     */
    private void handlePostReport(Report report, String action) {
        Posts post = report.getReportedPost();
        String actionUpper = action.toUpperCase();

        if ("DELETE".equals(actionUpper)) {
            post.setPrivacy("delete");
            postRepository.save(post);
        } else {
            throw new IllegalArgumentException("Action không hợp lệ cho bài đăng");
        }

        // Send notification for post actions
        if (Arrays.asList("DELETE", "WARN").contains(actionUpper)) {
            notificationService.createReportActionNotification(
                    post.getUser(),
                    report.getResolvedBy(),
                    actionUpper, // Sử dụng action từ request
                    post,
                    null,
                    null,
                    null
            );
        }
    }

    /**
     * Handles resolution for comment reports
     */
    private void handleCommentReport(Report report, String action) {
        if ("DELETE".equalsIgnoreCase(action)) {
            Comments comment = report.getReportedComment();
            // Không cần gọi commentRepository.delete(comment) nữa
            comment.setDeleted(true);
            commentRepository.save(comment); // Cập nhật trạng thái isDeleted

            notificationService.createReportActionNotification(
                    comment.getUser(),
                    report.getResolvedBy(),
                    "DELETE", // Hoặc action từ request
                    null,
                    comment,
                    null,
                    null
            );
        }
    }


    private void handleUserReport(Report report, String action) {
        Users reportedUser = report.getReportedUser();
        String actionUpper = action.toUpperCase();

        switch (actionUpper) {
            case "BAN" -> {
                reportedUser.setIsBanned(true);
                userRepository.save(reportedUser);
                notificationService.createReportActionNotification(
                        reportedUser,
                        report.getResolvedBy(),
                        "BAN",
                        null,
                        null,
                        null,
                        "Tài khoản của bạn đã bị ban vĩnh viễn"
                );
            }
            case "SUSPEND" -> {
                reportedUser.setSuspendedUntil(LocalDateTime.now().plusDays(SUSPENSION_DAYS));
                userRepository.save(reportedUser);
                notificationService.createReportActionNotification(
                        reportedUser,
                        report.getResolvedBy(),
                        "SUSPEND",
                        null,
                        null,
                        null,
                        "Tài khoản bị tạm ngưng đến " + reportedUser.getSuspendedUntil()
                );
            }
            case "WARN" -> {
                notificationService.createReportActionNotification(
                        reportedUser,
                        report.getResolvedBy(),
                        "WARN",
                        null,
                        null,
                        null,
                        "Bạn đã nhận cảnh cáo do vi phạm"
                );
            }
            default -> throw new IllegalArgumentException("Action không hợp lệ cho người dùng");
        }
    }


    private void handleGroupReport(Report report, String action) {
        Group group = report.getReportedGroup();
        String actionUpper = action.toUpperCase();

        switch (actionUpper) {
            case "BAN" -> {
                group.setIsBanned(true);
                groupRepository.save(group);
                notifyGroupAdmins(report, group, "BAN", "Nhóm đã bị ban vĩnh viễn");
            }
            case "SUSPEND" -> {
                group.setSuspendedUntil(LocalDateTime.now().plusDays(SUSPENSION_DAYS));
                groupRepository.save(group);
                notifyGroupAdmins(report, group, "SUSPEND", "Nhóm bị tạm ngưng đến " + group.getSuspendedUntil());
            }
            case "WARN" -> {
                notifyGroupAdmins(report, group, "WARN", "Nhóm nhận cảnh cáo chính thức");
            }
            default -> throw new IllegalArgumentException("Action không hợp lệ cho nhóm");
        }
    }

    private void notifyGroupAdmins(Report report, Group group, String action, String message) {
        List<GroupMember> admins = group.getMembers().stream()
                .filter(m -> m.getRole() == GroupMember.GroupRole.ADMIN)
                .collect(Collectors.toList());

        admins.forEach(admin -> {
            notificationService.createReportActionNotification(
                    admin.getUser(),
                    report.getResolvedBy(),
                    action,
                    null,
                    null,
                    group,
                    message
            );
        });
    }


    private void sendUserNotification(Users user, String message, Report report) {
        notificationService.createReportActionNotification(
                user,                 // receiver
                report.getResolvedBy(), // resolvedBy
                "CUSTOM_ACTION",         // action
                null,                 // post
                null,                 // comment
                null,                 // group
                message              // customMessage
        );
    }




    private void sendCustomNotification(Report report, String action, String customMessage) {
        switch (report.getReportType()) {
            case USER -> notifyUser(report.getReportedUser(), action, customMessage, report);
            case POST -> notifyPostOwner(report.getReportedPost(), action, customMessage, report);
            case COMMENT -> notifyCommentAuthor(report.getReportedComment(), action, customMessage, report);
            case GROUP -> notifyGroupAdmins(report, report.getReportedGroup(), action, customMessage);
        }
    }


    private void notifyUser(Users user, String action, String message, Report report) {
        if (user != null) {
            notificationService.createReportActionNotification(
                    user,
                    report.getResolvedBy(),
                    action,
                    null,
                    null,
                    null,
                    message
            );
        }
    }

    private void notifyPostOwner(Posts post, String action, String message, Report report) {
        if (post != null && post.getUser() != null) {
            notificationService.createReportActionNotification(
                    post.getUser(),
                    report.getResolvedBy(),
                    action,
                    post,
                    null,
                    null,
                    message
            );
        }
    }

    private void notifyCommentAuthor(Comments comment, String action, String message, Report report) {
        if (comment != null && comment.getUser() != null) {
            notificationService.createReportActionNotification(
                    comment.getUser(),
                    report.getResolvedBy(),
                    action,
                    null,
                    comment,
                    null,
                    message
            );
        }
    }
    public Long getReportCountByGroup(Long groupId) {
        return reportRepository.countByReportedGroupGroupID(groupId);
    }
}