package com.example.Web_Social.DTO.Group;

import com.example.Web_Social.Entity.GroupMember;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class GroupMemberDTO {
    private Long groupMemberID;
    private Long userID;
    private String username;
    private String userAvatar;
    private GroupMember.GroupRole role;
    private LocalDateTime joinedAt;

    public static GroupMemberDTO fromEntity(GroupMember member) {
        GroupMemberDTO dto = new GroupMemberDTO();
        dto.setGroupMemberID(member.getGroupMemberID());
        dto.setUserID(member.getUser().getUserID());
        dto.setUsername(member.getUser().getUserLastName() +" "+ member.getUser().getUserFirstName());
        // Assuming Users entity has an avatar field
        dto.setUserAvatar(member.getUser().getUserImageAvatar());
        dto.setRole(member.getRole());
        dto.setJoinedAt(member.getJoinedAt());
        return dto;
    }
}