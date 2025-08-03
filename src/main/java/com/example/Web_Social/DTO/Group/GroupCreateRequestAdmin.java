package com.example.Web_Social.DTO.Group;

import com.example.Web_Social.Entity.Group.GroupPrivacy;
import lombok.Data;

@Data
public class GroupCreateRequestAdmin {
    private Long ownerId;
    private String name;
    private String description;
    private String rules;
    private String coverImg;
    private GroupPrivacy privacy;

    // Getters and Setters
}