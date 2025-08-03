package com.example.Web_Social.Service.User;

import com.example.Web_Social.Entity.Accounts;
import com.example.Web_Social.Entity.Users;
import lombok.Getter;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.Collections;

@Getter
public class CustomUserDetails extends org.springframework.security.core.userdetails.User {

    private final Users user;


    public CustomUserDetails(Accounts account) {
        super(
                account.getUsername(),
                account.getPassword(),
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + account.getRole()))
        );
        this.user = account.getUser();
    }
}