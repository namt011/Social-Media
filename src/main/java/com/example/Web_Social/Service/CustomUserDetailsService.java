package com.example.Web_Social.Service;

import com.example.Web_Social.Entity.Accounts;
import com.example.Web_Social.Entity.Users;
import com.example.Web_Social.Repository.AccountsRepository;
import com.example.Web_Social.Repository.UsersRepository;
import com.example.Web_Social.Service.User.CustomUserDetails;
import org.springframework.context.annotation.Primary;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Primary
@Service
public class CustomUserDetailsService implements org.springframework.security.core.userdetails.UserDetailsService {

    private final AccountsRepository accountsRepository;
    private final PasswordEncoder passwordEncoder;
    private final UsersRepository usersRepository;

    public CustomUserDetailsService(AccountsRepository accountsRepository, PasswordEncoder passwordEncoder, UsersRepository usersRepository) {
        this.accountsRepository = accountsRepository;
        this.passwordEncoder = passwordEncoder;
        this.usersRepository = usersRepository;
    }

    public Users getUserById(Long userId) {
        Optional<Users> user = usersRepository.findById(userId);
        return user.orElse(null);  // Trả về null nếu không tìm thấy
    }

    public boolean passwordMatches(String rawPassword, String encodedPassword) {
        return passwordEncoder.matches(rawPassword, encodedPassword);
    }

    public AccountsRepository getAccountsRepository() {
        return accountsRepository;
    }

    public boolean existsByUsername(String username) {
        Optional<Accounts> account = accountsRepository.findByUsername(username);
        return account.isPresent();
    }
    public boolean existsByEmail(String email) {
        return accountsRepository.findByEmail(email).isPresent();
    }

    // Đăng ký người dùng mới
    public void registerUser(String firstName, String lastName, Date dateOfBirth, String gender, String email, String password) {
        // Create the new user entity
        Users newUser = new Users();
        newUser.setUserFirstName(firstName);
        newUser.setUserLastName(lastName);
        newUser.setUserDateOfBirth(dateOfBirth);
        newUser.setUserGender(gender);
        newUser.setUserCreateAt(LocalDateTime.now());

        // Save the user entity in the database (assuming there's a Users repository)
        usersRepository.save(newUser);

        // Create the account entity
        Accounts newAccount = new Accounts();
        newAccount.setUsername(email);  // email as username
        newAccount.setPassword(passwordEncoder.encode(password));  // Encrypt the password
        newAccount.setEmail(email);
        newAccount.setUser(newUser);  // Link to the user entity
        newAccount.setRole("USER"); // Thêm role mặc định
        newAccount.setVerifyStatus("pending");

        // Save the account entity in the database
        accountsRepository.save(newAccount);
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Optional<Accounts> account = accountsRepository.findByUsername(username);
        if (account.isEmpty()) {
            throw new UsernameNotFoundException("User not found with username: " + username);
        }

        return new CustomUserDetails(account.get());
    }

    // Lưu refresh token vào tài khoản người dùng
    public void saveRefreshToken(String username, String refreshToken) {
        Optional<Accounts> accountOptional = accountsRepository.findByUsername(username);
        if (accountOptional.isPresent()) {
            Accounts account = accountOptional.get();
            account.setRefreshToken(refreshToken); // Cập nhật refresh token
            accountsRepository.save(account); // Lưu vào DB
        }
    }
}
