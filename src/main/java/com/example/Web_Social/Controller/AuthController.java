package com.example.Web_Social.Controller;

import com.example.Web_Social.DTO.AccountsDTO;
import com.example.Web_Social.DTO.RegisterUserDTO;
import com.example.Web_Social.Entity.Accounts;
import com.example.Web_Social.Entity.Users;
import com.example.Web_Social.Service.CustomUserDetailsService;
import com.example.Web_Social.Security.JwtTokenProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final CustomUserDetailsService customUserDetailsService;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;

    @Autowired
    public AuthController(CustomUserDetailsService customUserDetailsService,
                          AuthenticationManager authenticationManager,
                          JwtTokenProvider jwtTokenProvider) {
        this.customUserDetailsService = customUserDetailsService;
        this.authenticationManager = authenticationManager;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    // API đăng ký người dùng
    @PostMapping("/register")
    public ResponseEntity<String> registerUser(@RequestBody RegisterUserDTO registerUserDTO) {
        // Check if email (used as username) already exists
        if (customUserDetailsService.existsByUsername(registerUserDTO.getEmail())) {
            return ResponseEntity.badRequest().body("Email đã tồn tại ");
        }

        // Create new user account using email as username
        customUserDetailsService.registerUser(
                registerUserDTO.getUserFirstName(),
                registerUserDTO.getUserLastName(),
                registerUserDTO.getUserDateOfBirth(),
                registerUserDTO.getUserGender(),
                registerUserDTO.getEmail(),  // email as username
                registerUserDTO.getPassword());

        return ResponseEntity.ok("Registered successfully");
    }

    // Đăng nhập và tạo access token + refresh token
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> loginUser(@RequestBody AccountsDTO loginDTO) {
        Map<String, Object> response = new HashMap<>();

        // Xác thực tài khoản (có thể sử dụng CustomUserDetailsService để xác thực tài khoản)
        Optional<Accounts> accountOptional = customUserDetailsService.getAccountsRepository().findByUsername(loginDTO.getUsername());
        if (!accountOptional.isPresent()) {
            response.put("status", "error");
            response.put("message", "Account does not exist");
            return ResponseEntity.status(401).body(response);
        }

        Accounts account = accountOptional.get();

        Users users = account.getUser();

        // Kiểm tra mật khẩu
        if (!customUserDetailsService.passwordMatches(loginDTO.getPassword(), account.getPassword())) {
            response.put("status", "error");
            response.put("message", "Incorrect password");
            return ResponseEntity.status(401).body(response);
        }

        // Tạo access token và refresh token
        String accessToken = jwtTokenProvider.generateAccessToken(account.getUsername(),account.getUser().getUserID() ,account.getRole());
        String refreshToken = jwtTokenProvider.generateRefreshToken(account.getUsername());

        // Lưu refresh token vào cơ sở dữ liệu
        customUserDetailsService.saveRefreshToken(account.getUsername(), refreshToken);

        // Thêm userID vào response
        response.put("status", "success");
        response.put("accessToken", accessToken);
        response.put("refreshToken", refreshToken);
        response.put("userID", users.getUserID()); // Thêm userID vào response

        return ResponseEntity.ok(response);
    }



    // Cấp phát lại Access Token từ Refresh Token
    @PostMapping("/refresh-token")
    public ResponseEntity<Map<String, Object>> refreshToken(@RequestBody Map<String, String> request) {
        String refreshToken = request.get("refreshToken");
        Map<String, Object> response = new HashMap<>();

        // Validate refresh token
        if (!jwtTokenProvider.validateToken(refreshToken)) {
            response.put("status", "error");
            response.put("message", "Refresh token is invalid or expired");
            return ResponseEntity.status(401).body(response);
        }

        // Lấy username từ refresh token
        String username = jwtTokenProvider.getUsernameFromJWT(refreshToken);

        // Tìm account trong database
        Optional<Accounts> accountOptional = customUserDetailsService.getAccountsRepository().findByUsername(username);

        if (!accountOptional.isPresent()) {
            response.put("status", "error");
            response.put("message", "Account does not exist");
            return ResponseEntity.status(404).body(response);
        }

        Accounts account = accountOptional.get();

        // Kiểm tra refresh token có khớp với database không
        if (!account.getRefreshToken().equals(refreshToken)) {
            response.put("status", "error");
            response.put("message", "Refresh token does not match");
            return ResponseEntity.status(401).body(response);
        }

        // Lấy role từ account (String)
        String role = account.getRole();
        Long userId = account.getUser().getUserID();

        // Tạo access token mới với role
        String newAccessToken = jwtTokenProvider.generateAccessToken(username,userId, role);

        response.put("accessToken", newAccessToken);
        return ResponseEntity.ok(response);
    }
}
