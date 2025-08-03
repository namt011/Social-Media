package com.example.Web_Social.DTO.Group;


import com.example.Web_Social.Entity.Group;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CreateGroupRequest {
    @NotBlank(message = "Tên nhóm không được để trống")
    @Size(min = 3, max = 200, message = "Tên nhóm phải từ 3-200 ký tự")
    private String name;

    @Size(max = 500, message = "Mô tả không quá 500 ký tự")
    private String description;

    private Group.GroupPrivacy privacy = Group.GroupPrivacy.PUBLIC;
}
