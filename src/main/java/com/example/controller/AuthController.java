package com.example.controller;

import com.example.model.User;
import com.example.repo.UserRepository;
import com.example.security.SimpleTokenService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserRepository userRepo;
    private final PasswordEncoder passwordEncoder;
    private final SimpleTokenService tokenService;

    public AuthController(UserRepository userRepo, PasswordEncoder passwordEncoder, SimpleTokenService tokenService) {
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
    }

    public static record RegisterRequest(String email, String password, String fullName, String phone) {}

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody @Valid RegisterRequest req) {
        if (userRepo.findByEmail(req.email()).isPresent()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Email already exists"));
        }
        User u = new User();
        u.setEmail(req.email());
        u.setPasswordHash(passwordEncoder.encode(req.password()));
        u.setFullName(req.fullName());
        u.setPhone(req.phone());
        u.setRole(com.example.model.Role.ROLE_STUDENT);
        userRepo.save(u);
        return ResponseEntity.ok(Map.of("message", "registered"));
    }

    public static record LoginRequest(String email, String password) {}

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest req) {
        var opt = userRepo.findByEmail(req.email());
        if (opt.isEmpty()) return ResponseEntity.status(401).body(Map.of("error","invalid"));
        User u = opt.get();
        if (!passwordEncoder.matches(req.password(), u.getPasswordHash())) {
            return ResponseEntity.status(401).body(Map.of("error","invalid"));
        }
        String token = tokenService.createToken(u);
        return ResponseEntity.ok(Map.of("token", token, "role", u.getRole()));
    }
}
