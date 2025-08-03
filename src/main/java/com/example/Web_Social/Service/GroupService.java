package com.example.Web_Social.Service;

import com.example.Web_Social.DTO.Group.*;
import com.example.Web_Social.Entity.Group;
import com.example.Web_Social.Entity.GroupMember;
import com.example.Web_Social.Entity.Users;
import com.example.Web_Social.Exceptions.AccessDeniedException;
import com.example.Web_Social.Exceptions.ResourceNotFoundException;
import com.example.Web_Social.Repository.GroupMemberRepository;
import com.example.Web_Social.Repository.GroupRepository;
import com.example.Web_Social.Repository.ReportRepository;
import com.example.Web_Social.Repository.UsersRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class GroupService {
    private final GroupRepository groupRepository;
    private final GroupMemberRepository groupMemberRepository;
    private final UsersRepository usersRepository;
    private final ReportRepository reportRepository;

    // Tạo nhóm mới
    @Transactional
    public GroupDTO createGroup(CreateGroupRequest request, Long currentUserId) {
        Users owner = usersRepository.findById(currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Group group = new Group();
        group.setName(request.getName());
        group.setDescription(request.getDescription());
        group.setPrivacy(request.getPrivacy());
        group.setOwner(owner);

        Group savedGroup = groupRepository.save(group);

        // Thêm người tạo vào nhóm với vai trò ADMIN
        GroupMember ownerMember = new GroupMember();
        ownerMember.setGroup(savedGroup);
        ownerMember.setUser(owner);
        ownerMember.setRole(GroupMember.GroupRole.ADMIN);
        groupMemberRepository.save(ownerMember);

        return GroupDTO.fromEntityBrief(savedGroup, currentUserId);
    }

    // Lấy thông tin chi tiết của nhóm
    @Transactional(readOnly = true)
    public GroupDTO getGroupById(Long groupId, Long currentUserId) {
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new ResourceNotFoundException("Group not found"));

        // Kiểm tra quyền truy cập nếu nhóm là private
        if (group.getPrivacy() == Group.GroupPrivacy.PRIVATE) {
            boolean isMember = groupMemberRepository.findByGroupAndUser(group,
                    usersRepository.getReferenceById(currentUserId)).isPresent();

            if (!isMember) {
                throw new AccessDeniedException("You don't have permission to view this group");
            }
        }

        return GroupDTO.fromEntityBrief(group, currentUserId);
    }

    // Cập nhật thông tin nhóm
    @Transactional
    public GroupDTO updateGroup(Long groupId, UpdateGroupRequest request, Long currentUserId) {
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new ResourceNotFoundException("Group not found"));

        // Kiểm tra quyền - chỉ ADMIN mới có thể cập nhật nhóm
        if (!groupMemberRepository.isUserAdmin(groupId, currentUserId)) {
            throw new AccessDeniedException("Only group admin can update group information");
        }

        if (request.getName() != null) {
            group.setName(request.getName());
        }

        if (request.getDescription() != null) {
            group.setDescription(request.getDescription());
        }

        if (request.getPrivacy() != null) {
            group.setPrivacy(request.getPrivacy());
        }

        if(request.getRules() != null){
            group.setRules(request.getRules());
        }

        if(request.getCoverImg() != null){
            group.setCoverImg(request.getCoverImg());
        }

        Group updatedGroup = groupRepository.save(group);
        return GroupDTO.fromEntityBrief(updatedGroup, currentUserId);
    }

    // Xóa nhóm
    @Transactional
    public void deleteGroup(Long groupId, Long currentUserId) {
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new ResourceNotFoundException("Group not found"));

        // Kiểm tra quyền - chỉ chủ sở hữu nhóm mới có thể xóa nhóm
        if (!group.getOwner().getUserID().equals(currentUserId)) {
            throw new AccessDeniedException("Only group owner can delete the group");
        }

        groupRepository.delete(group);
    }

    // Lấy danh sách nhóm công khai
    @Transactional(readOnly = true)
    public Page<GroupDTO> getPublicGroups(Pageable pageable, Long currentUserId) {
        Page<Group> groups = groupRepository.findByPrivacy(Group.GroupPrivacy.PUBLIC, pageable);
        return groups.map(group -> GroupDTO.fromEntityBrief(group, currentUserId));
    }

    // Tìm kiếm nhóm theo tên
    @Transactional(readOnly = true)
    public Page<GroupDTO> searchGroups(String keyword, Pageable pageable, Long currentUserId) {
        Page<Group> groups = groupRepository.searchPublicGroups(keyword, pageable);
        return groups.map(group -> GroupDTO.fromEntityBrief(group, currentUserId));
    }

    // Lấy danh sách nhóm người dùng đã tham gia
    @Transactional(readOnly = true)
    public Page<GroupDTO> getUserGroups(Long userId, Pageable pageable, Long currentUserId) {
        Page<Group> groups = groupRepository.findGroupsByMemberId(userId, pageable);
        return groups.map(group -> GroupDTO.fromEntityBrief(group, currentUserId));
    }

    // Lấy danh sách nhóm do người dùng tạo
    @Transactional(readOnly = true)
    public Page<GroupDTO> getGroupsCreatedByUser(Long userId, Pageable pageable, Long currentUserId) {
        Users user = usersRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Page<Group> groups = groupRepository.findByOwner(user, pageable);
        return groups.map(group -> GroupDTO.fromEntityBrief(group, currentUserId));
    }


    public void banGroup(Long groupId) {
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new RuntimeException("Group not found"));
        group.setIsBanned(true);
        groupRepository.save(group);
    }

    public void unbanGroup(Long groupId) {
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new RuntimeException("Group not found"));
        group.setIsBanned(false);
        groupRepository.save(group);
    }

    public Group createGroupAsAdmin(GroupCreateRequestAdmin request) {
        Users owner = usersRepository.findById(request.getOwnerId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Group newGroup = new Group();
        newGroup.setName(request.getName());
        newGroup.setDescription(request.getDescription());
        newGroup.setRules(request.getRules());
        newGroup.setCoverImg(request.getCoverImg());
        newGroup.setOwner(owner);
        newGroup.setPrivacy(request.getPrivacy());

        return groupRepository.save(newGroup);
    }

public Page<GroupAdminListDTO> getAllGroupsForAdmin(Long groupId, Pageable pageable) {
    Page<Group> groups;
    if (groupId != null) {
        groups = groupRepository.findById(groupId)
                .map(group -> new PageImpl<>(List.of(group), pageable, 1))
                .orElse(new PageImpl<>(List.of(), pageable, 0));
    } else {
        groups = groupRepository.findAll(pageable);
    }
    return groups.map(group -> {
        Long memberCount = groupMemberRepository.countByGroupGroupID(group.getGroupID());
        Long reportCount = reportRepository.countByReportedGroupGroupID(group.getGroupID());
        return new GroupAdminListDTO(group, memberCount, reportCount);
    });
}


    private Page<GroupAdminListDTO> getPaginatedResult(List<GroupAdminListDTO> dtos, Pageable pageable) {
        int total = dtos.size();
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), total);

        return new PageImpl<>(
                dtos.subList(start, end),
                pageable,
                total
        );
    }

    public Page<GroupDTO> getSuggestedGroups(Pageable pageable, Long currentUserId) {
        // Lấy danh sách nhóm công khai, sắp xếp theo số lượng thành viên
        // và loại trừ những nhóm user đã tham gia
        return groupRepository.findPublicGroupsNotJoinedByUser(currentUserId, pageable)
                .map(group -> GroupDTO.fromEntityBrief(group, currentUserId));
    }

}
