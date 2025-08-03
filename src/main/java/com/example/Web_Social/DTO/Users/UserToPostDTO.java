package com.example.Web_Social.DTO.Users;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserToPostDTO {
    private Long userID;
    private String userFirstName;
    private String userLastName;
    private String userImageAvatar;
}
