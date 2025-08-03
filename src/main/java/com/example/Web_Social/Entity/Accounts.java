package com.example.Web_Social.Entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "Accounts")
@Getter
@Setter
public class Accounts {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long accountID;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(nullable = false)
    private String password;

    private String refreshToken;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(unique = true)
    private String phoneNumber;

    @Column(nullable = false)
    private String verifyStatus;

    private String role;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", referencedColumnName = "userID", nullable = false)
    private Users user;

    public Accounts() {
    }

    public Accounts(Long accountID, String username, String password, String refreshToken, String email, String phoneNumber, String verifyStatus, Users user) {
        this.accountID = accountID;
        this.username = username;
        this.password = password;
        this.refreshToken = refreshToken;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.verifyStatus = verifyStatus;
        this.user = user;
    }
}
