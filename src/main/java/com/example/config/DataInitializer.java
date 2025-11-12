package com.example.config;

import com.example.model.Role;
import com.example.model.User;
import com.example.repo.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepo;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepo, PasswordEncoder passwordEncoder) {
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {
        if (userRepo.findByEmail("admin@example.com").isEmpty()) {
            User admin = new User();
            admin.setEmail("admin@example.com");
            admin.setPasswordHash(passwordEncoder.encode("adminpass"));
            admin.setFullName("Administrator");
            admin.setRole(Role.ROLE_ADMIN);
            userRepo.save(admin);
        }
        if (userRepo.findByEmail("verifier@example.com").isEmpty()) {
            User v = new User();
            v.setEmail("verifier@example.com");
            v.setPasswordHash(passwordEncoder.encode("verifierpass"));
            v.setFullName("Verifier");
            v.setRole(Role.ROLE_VERIFIER);
            userRepo.save(v);
        }
    }
}
