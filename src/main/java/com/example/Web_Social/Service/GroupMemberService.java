package com.example.Web_Social.Service;

import com.example.Web_Social.DTO.Group.GroupMemberAdminDTO;
import com.example.Web_Social.DTO.Group.GroupMemberDTO;
import com.example.Web_Social.DTO.Group.UpdateMemberRoleRequest;
import com.example.Web_Social.Entity.Group;
import com.example.Web_Social.Entity.GroupMember;
import com.example.Web_Social.Entity.Users;
import com.example.Web_Social.Exceptions.AccessDeniedException;
import com.example.Web_Social.Exceptions.BadRequestException;
import com.example.Web_Social.Exceptions.ResourceNotFoundException;
import com.example.Web_Social.Repository.GroupMemberRepository;
import com.example.Web_Social.Repository.GroupRepository;
import com.example.Web_Social.Repository.UsersRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class GroupMemberService {
    private final GroupRepository groupRepository;
    private final GroupMemberRepository groupMemberRepository;
    private final UsersRepository usersRepository;

    // Thêm thành viên vào nhóm
    @Transactional
    public GroupMemberDTO addMember(Long groupId, Long userId, Long currentUserId) {
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new ResourceNotFoundException("Group not found"));

        Users user = usersRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // Kiểm tra xem người dùng đã là thành viên chưa
        if (groupMemberRepository.findByGroupAndUser(group, user).isPresent()) {
            throw new BadRequestException("User is already a member of this group");
        }

        // Nếu nhóm là private, kiểm tra xem người thực hiện có phải admin/mod không
        if (group.getPrivacy() == Group.GroupPrivacy.PRIVATE && !currentUserId.equals(userId)) {
            if (!groupMemberRepository.isUserAdminOrModerator(groupId, currentUserId)) {
                throw new AccessDeniedException("Only admin or moderator can add members to a private group");
            }
        }

        GroupMember groupMember = new GroupMember();
        groupMember.setGroup(group);
        groupMember.setUser(user);
        groupMember.setRole(GroupMember.GroupRole.MEMBER);

        GroupMember savedMember = groupMemberRepository.save(groupMember);

        // Cập nhật memberCount
        group.setMemberCount(groupMemberRepository.countByGroupGroupID(groupId));
        groupRepository.save(group);

        return GroupMemberDTO.fromEntity(savedMember);
    }

    // Xóa thành viên khỏi nhóm
    @Transactional
    public void removeMember(Long groupId, Long userId, Long currentUserId) {
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new ResourceNotFoundException("Group not found"));

        Users user = usersRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // Kiểm tra xem người dùng có phải là thành viên không
        GroupMember member = groupMemberRepository.findByGroupAndUser(group, user)
                .orElseThrow(() -> new ResourceNotFoundException("User is not a member of this group"));

        // Kiểm tra quyền
        // 1. Người dùng có thể tự rời khỏi nhóm
        // 2. Admin/mod có thể xóa thành viên khác (trừ chủ nhóm và admin khác)
        if (!currentUserId.equals(userId)) {
            if (!groupMemberRepository.isUserAdminOrModerator(groupId, currentUserId)) {
                throw new AccessDeniedException("You don't have permission to remove this member");
            }

            // Không thể xóa chủ nhóm
            if (group.getOwner().getUserID().equals(userId)) {
                throw new AccessDeniedException("Cannot remove the group owner");
            }

            // Admin không thể xóa admin khác
            if (member.getRole() == GroupMember.GroupRole.ADMIN &&
                    !group.getOwner().getUserID().equals(currentUserId)) {
                throw new AccessDeniedException("Only group owner can remove an admin");
            }
        }

        groupMemberRepository.delete(member);

        // Cập nhật memberCount
        group.setMemberCount(groupMemberRepository.countByGroupGroupID(groupId));
        groupRepository.save(group);
    }

    // Cập nhật vai trò thành viên (không ảnh hưởng đến memberCount)
    @Transactional
    public GroupMemberDTO updateMemberRole(Long groupId, Long userId, UpdateMemberRoleRequest request, Long currentUserId) {
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new ResourceNotFoundException("Group not found"));

        Users user = usersRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // Kiểm tra xem người dùng có phải là thành viên không
        GroupMember member = groupMemberRepository.findByGroupAndUser(group, user)
                .orElseThrow(() -> new ResourceNotFoundException("User is not a member of this group"));

        // Kiểm tra quyền:
        // 1. Chỉ chủ nhóm có thể đặt ai đó làm ADMIN
        if (request.getRole() == GroupMember.GroupRole.ADMIN &&
                !group.getOwner().getUserID().equals(currentUserId)) {
            throw new AccessDeniedException("Only group owner can assign admin role");
        }

        // 2. Chỉ admin có thể cập nhật vai trò thành viên
        if (!groupMemberRepository.isUserAdmin(groupId, currentUserId)) {
            throw new AccessDeniedException("Only group admin can update member roles");
        }

        // 3. Không thể thay đổi vai trò của chủ nhóm
        if (group.getOwner().getUserID().equals(userId)) {
            throw new AccessDeniedException("Cannot change the role of group owner");
        }

        member.setRole(request.getRole());
        GroupMember updatedMember = groupMemberRepository.save(member);

        return GroupMemberDTO.fromEntity(updatedMember);
    }

    // Lấy danh sách thành viên nhóm
    @Transactional(readOnly = true)
    public List<GroupMemberDTO> getGroupMembers(Long groupId, Long currentUserId) {
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new ResourceNotFoundException("Group not found"));

        // Kiểm tra quyền truy cập nếu nhóm là private
        if (group.getPrivacy() == Group.GroupPrivacy.PRIVATE) {
            boolean isMember = groupMemberRepository.findByGroupAndUser(group,
                    usersRepository.getReferenceById(currentUserId)).isPresent();

            if (!isMember) {
                throw new AccessDeniedException("You don't have permission to view this group's members");
            }
        }

        List<GroupMember> members = groupMemberRepository.findByGroup(group);
        return members.stream()
                .map(GroupMemberDTO::fromEntity)
                .collect(Collectors.toList());
    }

    // Lấy danh sách admin và moderator
    @Transactional(readOnly = true)
    public List<GroupMemberDTO> getGroupAdminsAndModerators(Long groupId, Long currentUserId) {
        // Kiểm tra xem nhóm có tồn tại không
        if (!groupRepository.existsById(groupId)) {
            throw new ResourceNotFoundException("Group not found");
        }

        // Kiểm tra quyền truy cập nếu nhóm là private
        Group group = groupRepository.getReferenceById(groupId);
        if (group.getPrivacy() == Group.GroupPrivacy.PRIVATE) {
            boolean isMember = groupMemberRepository.findByGroupAndUser(group,
                    usersRepository.getReferenceById(currentUserId)).isPresent();

            if (!isMember) {
                throw new AccessDeniedException("You don't have permission to view this group's information");
            }
        }

        List<GroupMember> adminsAndMods = groupMemberRepository.findAdminsAndModerators(groupId);
        return adminsAndMods.stream()
                .map(GroupMemberDTO::fromEntity)
                .collect(Collectors.toList());
    }

    // Thêm phương thức kiểm tra người dùng có phải là thành viên nhóm không
    @Transactional(readOnly = true)
    public boolean isUserMember(Long groupId, Long userId) {
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new ResourceNotFoundException("Group not found"));

        Users user = usersRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        return groupMemberRepository.findByGroupAndUser(group, user).isPresent();
    }

    // Thêm phương thức kiểm tra vai trò của người dùng trong nhóm
    @Transactional(readOnly = true)
    public GroupMember.GroupRole getUserRole(Long groupId, Long userId) {
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new ResourceNotFoundException("Group not found"));

        Users user = usersRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        GroupMember member = groupMemberRepository.findByGroupAndUser(group, user)
                .orElseThrow(() -> new ResourceNotFoundException("User is not a member of this group"));

        return member.getRole();
    }

    public Long getMemberCount(Long groupId) {
        return groupMemberRepository.countByGroupGroupID(groupId);
    }

    public Page<GroupMemberAdminDTO> getGroupMembersAdmin(Long groupId, Pageable pageable) {
        Page<GroupMember> membersPage = groupMemberRepository.findByGroupGroupID(groupId, pageable);

        return membersPage.map(member -> new GroupMemberAdminDTO(
                member.getUser().getUserID(),
                member.getUser().getUserLastName()+" "+member.getUser().getUserFirstName(),
                member.getRole(),
                member.getJoinedAt()
        ));
    }
}
