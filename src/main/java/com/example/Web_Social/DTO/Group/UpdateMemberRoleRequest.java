package com.example.Web_Social.DTO.Group;

import com.example.Web_Social.Entity.GroupMember;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateMemberRoleRequest {
    @NotNull(message = "Vai trò không được để trống")
    private GroupMember.GroupRole role;
}