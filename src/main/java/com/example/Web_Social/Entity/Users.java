package com.example.Web_Social.Entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.*;

@Entity
@Table(name = "Users")
@Getter
@Setter
public class Users {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long userID;

    @Column(name = "first_name", nullable = false, columnDefinition = "NVARCHAR(255)")
    private String userFirstName;

    @Column(name = "last_name", nullable = false, columnDefinition = "NVARCHAR(255)")
    private String userLastName;

    @Column(name = "date_of_birth")
    private Date userDateOfBirth;

    @Column(name = "isDoBHidden")
    private Boolean isDoBHidden;

    @Column(name = "gender")
    private String userGender;

    @Column(name = "address")
    private String userAddress;

    @Column(name = "school")
    private String userSchool;

    @Column(name = "isSchoolHidden")
    private Boolean isSchoolHidden;

    @Column(name = "relationship_status")
    private String userRelationshipStatus;

    @Column(name = "isRelationshipHidden")
    private Boolean isRelationshipHidden;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime userCreateAt;

    @Column(name = "image_avatar")
    private String userImageAvatar;

    @Column(name = "image_cover")
    private String userImageCover;

    @Column(name = "User_desc", columnDefinition = "NVARCHAR(255)")
    private String userDesc;

    @Column(name = "is_banned")
    private Boolean isBanned = false;

    @Column(name = "suspended_until")
    private LocalDateTime suspendedUntil;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<UserInterest> interests = new HashSet<>();

    // Thêm vào class Users
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    private List<Participant> conversations = new ArrayList<>();

    @OneToMany(mappedBy = "sender", cascade = CascadeType.ALL)
    private List<Message> sentMessages = new ArrayList<>();

    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private Accounts account;

    public UserDetails toUserDetails() {
        return new org.springframework.security.core.userdetails.User(
                this.account.getEmail(), // Lấy email từ Account
                this.account.getPassword(), // Lấy password từ Account
                Collections.emptyList()
        );
    }

}