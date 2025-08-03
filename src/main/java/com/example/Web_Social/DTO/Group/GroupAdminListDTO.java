package com.example.Web_Social.DTO.Group;

import com.example.Web_Social.Entity.Group;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class GroupAdminListDTO {
    private Long groupID;
    private String name;
    private String ownerName;
    private LocalDateTime createdAt;
    private Long memberCount;
    private Long reportCount;
    private Boolean isBanned;

    public GroupAdminListDTO(Group group, Long memberCount, Long reportCount) {
        this.groupID = group.getGroupID();
        this.name = group.getName();
        this.ownerName = group.getOwner().getUserLastName() + " " + group.getOwner().getUserFirstName();
        this.createdAt = group.getCreatedAt();
        this.memberCount = memberCount;
        this.reportCount = reportCount;
        this.isBanned = group.getIsBanned();
    }
}
