package com.example.Web_Social.Controller;

import com.example.Web_Social.DTO.ApiResponse;
import com.example.Web_Social.DTO.Group.*;
import com.example.Web_Social.Service.GroupMemberService;
import com.example.Web_Social.Service.GroupService;
import com.example.Web_Social.Service.User.CustomUserDetails;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/groups")
@RequiredArgsConstructor
public class GroupController {
    private final GroupService groupService;
    private final GroupMemberService groupMemberService;

    // Tạo nhóm mới
    @PostMapping
    public ResponseEntity<GroupDTO> createGroup(
            @Valid @RequestBody CreateGroupRequest request,
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        GroupDTO group = groupService.createGroup(request, currentUser.getUser().getUserID());
        return new ResponseEntity<>(group, HttpStatus.CREATED);
    }

    // Lấy thông tin chi tiết của nhóm
    @GetMapping("/{groupId}")
    public ResponseEntity<GroupDTO> getGroupById(
            @PathVariable Long groupId,
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        GroupDTO group = groupService.getGroupById(groupId, currentUser.getUser().getUserID());
        return ResponseEntity.ok(group);
    }

    // Cập nhật thông tin nhóm
    @PutMapping("/{groupId}")
    public ResponseEntity<GroupDTO> updateGroup(
            @PathVariable Long groupId,
            @Valid @RequestBody UpdateGroupRequest request,
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        GroupDTO updatedGroup = groupService.updateGroup(groupId, request, currentUser.getUser().getUserID());
        return ResponseEntity.ok(updatedGroup);
    }

    // Xóa nhóm
    @DeleteMapping("/{groupId}")
    public ResponseEntity<Void> deleteGroup(
            @PathVariable Long groupId,
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        groupService.deleteGroup(groupId, currentUser.getUser().getUserID());
        return ResponseEntity.noContent().build();
    }

    // Danh sách nhóm công khai
    @GetMapping("/public")
    public ResponseEntity<Page<GroupDTO>> getPublicGroups(
            @PageableDefault(size = 20) Pageable pageable,
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        Page<GroupDTO> groups = groupService.getPublicGroups(pageable, currentUser.getUser().getUserID());
        return ResponseEntity.ok(groups);
    }

    // Tìm kiếm nhóm
    @GetMapping("/search")
    public ResponseEntity<Page<GroupDTO>> searchGroups(
            @RequestParam String keyword,
            @PageableDefault(size = 20) Pageable pageable,
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        Page<GroupDTO> groups = groupService.searchGroups(keyword, pageable, currentUser.getUser().getUserID());
        return ResponseEntity.ok(groups);
    }

    // Danh sách nhóm của user hiện tại
    @GetMapping("/my-groups")
    public ResponseEntity<Page<GroupDTO>> getCurrentUserGroups(
            @PageableDefault(size = 20) Pageable pageable,
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        Page<GroupDTO> groups = groupService.getUserGroups(currentUser.getUser().getUserID(), pageable, currentUser.getUser().getUserID());
        return ResponseEntity.ok(groups);
    }

    // Danh sách nhóm của một user cụ thể
    @GetMapping("/user/{userId}")
    public ResponseEntity<Page<GroupDTO>> getUserGroups(
            @PathVariable Long userId,
            @PageableDefault(size = 20) Pageable pageable,
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        Page<GroupDTO> groups = groupService.getUserGroups(userId, pageable, currentUser.getUser().getUserID());
        return ResponseEntity.ok(groups);
    }

    // Danh sách nhóm do user tạo
    @GetMapping("/created-by/{userId}")
    public ResponseEntity<Page<GroupDTO>> getGroupsCreatedByUser(
            @PathVariable Long userId,
            @PageableDefault(size = 20) Pageable pageable,
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        Page<GroupDTO> groups = groupService.getGroupsCreatedByUser(userId, pageable, currentUser.getUser().getUserID());
        return ResponseEntity.ok(groups);
    }

    // Thêm thành viên vào nhóm
    @PostMapping("/{groupId}/members/{userId}")
    public ResponseEntity<GroupMemberDTO> addMember(
            @PathVariable Long groupId,
            @PathVariable Long userId,
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        GroupMemberDTO member = groupMemberService.addMember(groupId, userId, currentUser.getUser().getUserID());
        return new ResponseEntity<>(member, HttpStatus.CREATED);
    }

    // Tham gia nhóm (cho người dùng hiện tại)
    @PostMapping("/{groupId}/join")
    public ResponseEntity<GroupMemberDTO> joinGroup(
            @PathVariable Long groupId,
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        GroupMemberDTO member = groupMemberService.addMember(groupId, currentUser.getUser().getUserID(), currentUser.getUser().getUserID());
        return new ResponseEntity<>(member, HttpStatus.CREATED);
    }

    // Rời khỏi nhóm (cho người dùng hiện tại)
    @DeleteMapping("/{groupId}/leave")
    public ResponseEntity<ApiResponse> leaveGroup(
            @PathVariable Long groupId,
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        groupMemberService.removeMember(groupId, currentUser.getUser().getUserID(), currentUser.getUser().getUserID());
        return ResponseEntity.ok(new ApiResponse(true, "Successfully left the group"));
    }

    // Xóa thành viên khỏi nhóm
    @DeleteMapping("/{groupId}/members/{userId}")
    public ResponseEntity<ApiResponse> removeMember(
            @PathVariable Long groupId,
            @PathVariable Long userId,
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        groupMemberService.removeMember(groupId, userId, currentUser.getUser().getUserID());
        return ResponseEntity.ok(new ApiResponse(true, "Member removed successfully"));
    }

    // Cập nhật vai trò thành viên
    @PutMapping("/{groupId}/members/{userId}/role")
    public ResponseEntity<GroupMemberDTO> updateMemberRole(
            @PathVariable Long groupId,
            @PathVariable Long userId,
            @Valid @RequestBody UpdateMemberRoleRequest request,
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        GroupMemberDTO updatedMember = groupMemberService.updateMemberRole(groupId, userId, request, currentUser.getUser().getUserID());
        return ResponseEntity.ok(updatedMember);
    }

    // Lấy danh sách thành viên nhóm
    @GetMapping("/{groupId}/members")
    public ResponseEntity<List<GroupMemberDTO>> getGroupMembers(
            @PathVariable Long groupId,
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        List<GroupMemberDTO> members = groupMemberService.getGroupMembers(groupId, currentUser.getUser().getUserID());
        return ResponseEntity.ok(members);
    }

    // Lấy danh sách admin và moderator của nhóm
    @GetMapping("/{groupId}/admins")
    public ResponseEntity<List<GroupMemberDTO>> getGroupAdminsAndModerators(
            @PathVariable Long groupId,
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        List<GroupMemberDTO> admins = groupMemberService.getGroupAdminsAndModerators(groupId, currentUser.getUser().getUserID());
        return ResponseEntity.ok(admins);
    }

    // Kiểm tra trạng thái thành viên của người dùng hiện tại
    @GetMapping("/{groupId}/membership-status")
    public ResponseEntity<ApiResponse> checkMembershipStatus(
            @PathVariable Long groupId,
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        boolean isMember = groupMemberService.isUserMember(groupId, currentUser.getUser().getUserID());
        return ResponseEntity.ok(new ApiResponse(true, isMember ? "member" : "not-member"));
    }
    @GetMapping("/suggested")
    public ResponseEntity<Page<GroupDTO>> getSuggestedGroups(
            @PageableDefault(size = 10, sort = "memberCount", direction = Sort.Direction.DESC) Pageable pageable,
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        Page<GroupDTO> suggestedGroups = groupService.getSuggestedGroups(pageable, currentUser.getUser().getUserID());
        return ResponseEntity.ok(suggestedGroups);
    }
}