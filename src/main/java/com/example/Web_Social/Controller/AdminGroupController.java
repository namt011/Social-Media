package com.example.Web_Social.Controller;

import com.example.Web_Social.DTO.Group.*;
import com.example.Web_Social.Entity.Group;
import com.example.Web_Social.Entity.GroupMember;
import com.example.Web_Social.Service.GroupMemberService;
import com.example.Web_Social.Service.GroupService;
import com.example.Web_Social.Service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/groups")
@PreAuthorize("hasRole('ADMIN')")
public class AdminGroupController {

    private final GroupService groupService;
    private final ReportService reportService;
    private final GroupMemberService groupMemberService;

    public AdminGroupController(GroupService groupService,
                                ReportService reportService,
                                GroupMemberService groupMemberService) {
        this.groupService = groupService;
        this.reportService = reportService;
        this.groupMemberService = groupMemberService;
    }

    // Ban group
    @PutMapping("/{groupId}/ban")
    public ResponseEntity<Void> banGroup(@PathVariable Long groupId) {
        groupService.banGroup(groupId);
        return ResponseEntity.ok().build();
    }

    // Unban group
    @PutMapping("/{groupId}/unban")
    public ResponseEntity<Void> unbanGroup(@PathVariable Long groupId) {
        groupService.unbanGroup(groupId);
        return ResponseEntity.ok().build();
    }

    // Get member count
    @GetMapping("/{groupId}/members/count")
    public ResponseEntity<Long> getMemberCount(@PathVariable Long groupId) {
        return ResponseEntity.ok(groupMemberService.getMemberCount(groupId));
    }

    // Get all members
    @GetMapping("/{groupId}/members")
    public ResponseEntity<Page<GroupMemberAdminDTO>> getGroupMembers(
            @PathVariable Long groupId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) String direction
    ) {
        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.Direction.fromOptionalString(direction).orElse(Sort.Direction.ASC),
                Optional.ofNullable(sortBy).orElse("joinedAt")
        );

        return ResponseEntity.ok(groupMemberService.getGroupMembersAdmin(groupId, pageable));
    }

    // Get report count
    @GetMapping("/{groupId}/reports/count")
    public ResponseEntity<Long> getReportCount(@PathVariable Long groupId) {
        return ResponseEntity.ok(reportService.getReportCountByGroup(groupId));
    }

    // Create group
    @PostMapping
    public ResponseEntity<GroupAdminDTO> createGroup(@RequestBody GroupCreateRequestAdmin request) {
        Group newGroup = groupService.createGroupAsAdmin(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(new GroupAdminDTO(newGroup));
    }

    @GetMapping
    public ResponseEntity<Page<GroupAdminListDTO>> getAllGroups(
            @RequestParam(required = false) Long groupId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String sort,
            @RequestParam(required = false, defaultValue = "ASC") String direction
    ) {
        Sort.Direction sortDirection = Sort.Direction.fromOptionalString(direction).orElse(Sort.Direction.ASC);
        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(sortDirection, Optional.ofNullable(sort).orElse("createdAt"))
        );
        Page<GroupAdminListDTO> result = groupService.getAllGroupsForAdmin(groupId, pageable);
        return ResponseEntity.ok(result);
    }

}
