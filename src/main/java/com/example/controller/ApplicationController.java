package com.example.controller;

import com.example.model.Application;
import com.example.model.User;
import com.example.repo.ApplicationRepository;
import com.example.repo.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/applications")
public class ApplicationController {

    private final ApplicationRepository appRepo;
    private final UserRepository userRepo;

    public ApplicationController(ApplicationRepository appRepo, UserRepository userRepo) {
        this.appRepo = appRepo;
        this.userRepo = userRepo;
    }

    public static record CreateAppRequest(String course) {}

    @PostMapping("/create")
    public ResponseEntity<?> create(@RequestBody @Valid CreateAppRequest req, HttpServletRequest request) {
        User auth = (User) request.getAttribute("authUser");
        if (auth == null) return ResponseEntity.status(401).body(Map.of("error","unauthenticated"));
        Application a = new Application();
        a.setUser(auth);
        a.setCourse(req.course());
        appRepo.save(a);
        return ResponseEntity.ok(Map.of("applicationId", a.getId()));
    }

    @GetMapping("/mine")
    public ResponseEntity<?> mine(HttpServletRequest request) {
        User auth = (User) request.getAttribute("authUser");
        if (auth == null) return ResponseEntity.status(401).body(Map.of("error","unauthenticated"));
        List<Application> list = appRepo.findAll().stream().filter(x -> x.getUser().getId().equals(auth.getId())).toList();
        return ResponseEntity.ok(list);
    }

    @GetMapping("/pending")
    public ResponseEntity<?> pending(HttpServletRequest request) {
        User auth = (User) request.getAttribute("authUser");
        if (auth == null) return ResponseEntity.status(401).body(Map.of("error","unauthenticated"));
        if (auth.getRole() != com.example.model.Role.ROLE_ADMIN && auth.getRole() != com.example.model.Role.ROLE_VERIFIER) {
            return ResponseEntity.status(403).body(Map.of("error","forbidden"));
        }
        List<Application> list = appRepo.findByStatus("pending");
        return ResponseEntity.ok(list);
    }

    public static record ReviewRequest(String status, String notes) {}

    @PostMapping("/{id}/review")
    public ResponseEntity<?> review(@PathVariable UUID id, @RequestBody ReviewRequest req, HttpServletRequest request) {
        User auth = (User) request.getAttribute("authUser");
        if (auth == null) return ResponseEntity.status(401).body(Map.of("error","unauthenticated"));
        if (auth.getRole() != com.example.model.Role.ROLE_ADMIN && auth.getRole() != com.example.model.Role.ROLE_VERIFIER) {
            return ResponseEntity.status(403).body(Map.of("error","forbidden"));
        }
        var opt = appRepo.findById(id);
        if (opt.isEmpty()) return ResponseEntity.status(404).body(Map.of("error","notfound"));
        Application a = opt.get();
        a.setStatus(req.status());
        a.setNotes(req.notes());
        appRepo.save(a);
        return ResponseEntity.ok(Map.of("message","updated"));
    }
}
