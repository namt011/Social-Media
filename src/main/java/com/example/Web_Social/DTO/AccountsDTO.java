package com.example.Web_Social.DTO;


import lombok.*;

@Data
@NoArgsConstructor // Thêm annotation này=
@Getter
@Setter
public class AccountsDTO {
    private String username;
    private String password;

    public AccountsDTO(String username, String password) {
        this.username = username;
        this.password = password;
    }
}
