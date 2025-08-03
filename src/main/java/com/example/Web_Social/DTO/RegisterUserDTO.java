package com.example.Web_Social.DTO;

import java.util.Date;

public class RegisterUserDTO {
    private String userFirstName;
    private String userLastName;
    private Date userDateOfBirth;
    private String userGender;
    private String email;
    private String password;

    public RegisterUserDTO() {
    }

    public RegisterUserDTO(String userFirstName, String userLastName, Date userDateOfBirth, String userGender, String email, String password) {
        this.userFirstName = userFirstName;
        this.userLastName = userLastName;
        this.userDateOfBirth = userDateOfBirth;
        this.userGender = userGender;
        this.email = email;
        this.password = password;
    }

    public String getUserFirstName() {
        return userFirstName;
    }

    public String getUserLastName() {
        return userLastName;
    }

    public Date getUserDateOfBirth() {
        return userDateOfBirth;
    }

    public String getUserGender() {
        return userGender;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public void setUserFirstName(String userFirstName) {
        this.userFirstName = userFirstName;
    }

    public void setUserLastName(String userLastName) {
        this.userLastName = userLastName;
    }

    public void setUserDateOfBirth(Date userDateOfBirth) {
        this.userDateOfBirth = userDateOfBirth;
    }

    public void setUserGender(String userGender) {
        this.userGender = userGender;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    // Getters and Setters
    // Constructors
}
