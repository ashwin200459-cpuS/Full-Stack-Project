package com.example.controller;

import com.example.model.Application;
import com.example.model.User;
import com.example.repo.ApplicationRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
public class ExportController {

    private final ApplicationRepository appRepo;

    public ExportController(ApplicationRepository appRepo) {
        this.appRepo = appRepo;
    }

    @GetMapping("/export")
    public ResponseEntity<?> exportAll(HttpServletRequest request) {
        User auth = (User) request.getAttribute("authUser");
        if (auth == null) return ResponseEntity.status(401).body(Map.of("error","unauthenticated"));
        if (auth.getRole() != com.example.model.Role.ROLE_ADMIN) {
            return ResponseEntity.status(403).body(Map.of("error","forbidden"));
        }
        List<Application> list = appRepo.findAll();
        String csv = "applicationId,email,fullName,course,status,appliedOn\n" +
                list.stream().map(a -> String.format("%s,%s,%s,%s,%s,%s",
                        a.getId(), a.getUser().getEmail(), a.getUser().getFullName(),
                        a.getCourse(), a.getStatus(), a.getAppliedOn()
                )).collect(Collectors.joining("\n"));
        byte[] bytes = csv.getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename="applications.csv"")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(bytes);
    }
}
