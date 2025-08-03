package com.example.Web_Social.DTO.Group;

import com.example.Web_Social.Entity.Group;
import lombok.Data;

@Data
public class GroupAdminDTO {
    private Long groupID;
    private String name;
    private String description;
    private Long ownerId;
    private String ownerName;
    private Group.GroupPrivacy privacy;

    // Constructor từ Entity
    public GroupAdminDTO(Group group) {
        this.groupID = group.getGroupID();
        this.name = group.getName();
        this.description = group.getDescription();
        this.ownerId = group.getOwner().getUserID();
        this.ownerName = group.getOwner().getUserLastName()+" "+ group.getOwner().getUserFirstName();
        this.privacy = group.getPrivacy();
    }
}
