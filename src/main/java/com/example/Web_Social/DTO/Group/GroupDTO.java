package com.example.Web_Social.DTO.Group;


import com.example.Web_Social.Entity.Group;
import com.example.Web_Social.Entity.GroupMember;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class GroupDTO {
    private Long groupID;
    private String name;
    private String description;
    private String rules;
    private String coverImg;
    private Long ownerID;
    private String ownerName;
    private Group.GroupPrivacy privacy;
    private LocalDateTime createdAt;
    private int memberCount;
    private List<GroupMemberDTO> members;
    private boolean isCurrentUserMember;
    private boolean isCurrentUserAdmin;

    //danh sách nhóm (không cần thông tin chi tiết thành viên)
    public static GroupDTO fromEntityBrief(Group group, Long currentUserId) {
        GroupDTO dto = new GroupDTO();
        dto.setGroupID(group.getGroupID());
        dto.setName(group.getName());
        dto.setDescription(group.getDescription());
        dto.setRules(group.getRules());
        dto.setOwnerID(group.getOwner().getUserID());
        dto.setOwnerName(group.getOwner().getUserLastName() +" "+ group.getOwner().getUserFirstName());
        dto.setPrivacy(group.getPrivacy());
        dto.setCreatedAt(group.getCreatedAt());
        dto.setMemberCount(group.getMembers().size());
        dto.setCoverImg(group.getCoverImg());

        // Kiểm tra người dùng hiện tại có phải là thành viên không
        dto.setCurrentUserMember(group.getMembers().stream()
                .anyMatch(member -> member.getUser().getUserID().equals(currentUserId)));

        dto.setCurrentUserAdmin(group.getMembers().stream()
                .anyMatch(member ->
                        member.getUser().getUserID().equals(currentUserId) &&
                                member.getRole().equals(GroupMember.GroupRole.ADMIN)
                ));

        return dto;
    }
}