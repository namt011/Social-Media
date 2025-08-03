package com.example.Web_Social.DTO.Group;

import com.example.Web_Social.Entity.GroupMember;
import com.example.Web_Social.Entity.Users;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
public class GroupMemberAdminDTO {
    private Long userId;
    private String username;
    private GroupMember.GroupRole role;
    private LocalDateTime joinedAt;
}
