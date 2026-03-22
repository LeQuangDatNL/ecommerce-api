package com.dat.ecommerce.controller;

import com.dat.ecommerce.dto.LoginRequest;
import com.dat.ecommerce.dto.LoginResponse;
import com.dat.ecommerce.dto.RegisterRequest;
import com.dat.ecommerce.entity.User;
import com.dat.ecommerce.repository.UserRepository;
import com.dat.ecommerce.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

/**
 * Authentication Controller - Xử lý login và JWT token generation
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @Value("${jwt.expiration:86400000}")
    private long jwtExpirationMs;

    /**
     * POST /api/auth/register - Đăng ký tài khoản mới
     */
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest registerRequest) {
        // 1. Kiểm tra email đã tồn tại chưa
        if (userRepository.findByEmail(registerRequest.getEmail()).isPresent()) {
            return ResponseEntity.badRequest().body("Email đã được sử dụng!");
        }

        // 2. Kiểm tra username (nếu UserRepository có method findByUsername, tạm thời check qua unique constraint khi save hoặc thêm logic tương tự email)
        // Ở đây mình tập trung vào tạo user

        // 3. Tạo User entity mới
        User user = User.builder()
                .username(registerRequest.getUsername())
                .email(registerRequest.getEmail())
                .password(passwordEncoder.encode(registerRequest.getPassword())) // Mã hóa mật khẩu
                .fullName(registerRequest.getFullName())
                .phone(registerRequest.getPhone())
                .address(registerRequest.getAddress())
                .build(); // Role mặc định là USER trong entity

        userRepository.save(user);

        return ResponseEntity.ok("Đăng ký thành công!");
    }

    /**
     * POST /api/auth/login - Đăng nhập và nhận JWT token
     * Request: { "email": "user@example.com", "password": "password123" }
     * Response: { "token": "eyJhbGc...", "userId": 1, "username": "user1", "role": "USER" }
     */
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest loginRequest) {
        // 1. Tìm user theo email
        Optional<User> userOptional = userRepository.findByEmail(loginRequest.getEmail());
        
        if (userOptional.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }

        User user = userOptional.get();

        // 2. Kiểm tra password
        if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }

        // 3. Tạo JWT token
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole().toString());

        // 4. Trả về response
        LoginResponse response = new LoginResponse();
        response.setToken(token);
        response.setType("Bearer");
        response.setUserId(user.getId());
        response.setUsername(user.getUsername());
        response.setEmail(user.getEmail());
        response.setRole(user.getRole().toString());
        response.setExpiresIn(jwtExpirationMs);

        return ResponseEntity.ok(response);
    }

    /**
     * POST /api/auth/verify - Xác thực JWT token
     */
    @PostMapping("/verify")
    public ResponseEntity<Boolean> verifyToken(@RequestHeader("Authorization") String authHeader) {
        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.ok(false);
            }

            String token = authHeader.substring(7);
            boolean isValid = jwtUtil.isTokenValid(token);
            return ResponseEntity.ok(isValid);
        } catch (Exception e) {
            return ResponseEntity.ok(false);
        }
    }

    /**
     * GET /api/auth/me - Lấy thông tin user từ JWT token
     */
    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(@RequestHeader("Authorization") String authHeader) {
        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing token");
            }

            String token = authHeader.substring(7);
            if (!jwtUtil.isTokenValid(token)) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid token");
            }

            Long userId = jwtUtil.getUserIdFromToken(token);
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

            return ResponseEntity.ok(user);
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid token");
        }
    }
}
