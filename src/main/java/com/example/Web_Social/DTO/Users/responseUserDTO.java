package com.example.Web_Social.DTO.Users;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Date;

@Getter
@Setter
public class responseUserDTO {
    private Long userID;
    private String userFirstName;
    private String userLastName;
    private Date userDateOfBirth;
    private String userGender;
    private String userAddress;
    private String userSchool;
    private String userRelationshipStatus;
    private String userImageAvatar;
    private LocalDateTime userCreateAt;
    private String userDesc;
    private Boolean isDoBHidden;
    private Boolean isSchoolHidden;
    private Boolean isRelationshipHidden;

    public responseUserDTO(Long userID, String userFirstName, String userLastName, Date userDateOfBirth, String userGender, String userAddress, String userSchool, String userRelationshipStatus, String userImageAvatar, LocalDateTime userCreateAt, String userDesc, Boolean isDoBHidden, Boolean isSchoolHidden, Boolean isRelationshipHidden) {
        this.userID = userID;
        this.userFirstName = userFirstName;
        this.userLastName = userLastName;
        this.userDateOfBirth = userDateOfBirth;
        this.userGender = userGender;
        this.userAddress = userAddress;
        this.userSchool = userSchool;
        this.userRelationshipStatus = userRelationshipStatus;
        this.userImageAvatar = userImageAvatar;
        this.userCreateAt = userCreateAt;
        this.userDesc = userDesc;
        this.isDoBHidden = isDoBHidden;
        this.isSchoolHidden = isSchoolHidden;
        this.isRelationshipHidden = isRelationshipHidden;
    }

}
