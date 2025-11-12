package com.example.controller;

import com.example.model.Application;
import com.example.model.Document;
import com.example.model.User;
import com.example.repo.ApplicationRepository;
import com.example.repo.DocumentRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private final DocumentRepository docRepo;
    private final ApplicationRepository appRepo;

    public DocumentController(DocumentRepository docRepo, ApplicationRepository appRepo) {
        this.docRepo = docRepo;
        this.appRepo = appRepo;
    }

    @PostMapping(value="/upload/{applicationId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> upload(@PathVariable UUID applicationId, @RequestPart("file") MultipartFile file, HttpServletRequest request) throws Exception {
        User auth = (User) request.getAttribute("authUser");
        if (auth == null) return ResponseEntity.status(401).body(Map.of("error","unauthenticated"));
        var opt = appRepo.findById(applicationId);
        if (opt.isEmpty()) return ResponseEntity.status(404).body(Map.of("error","application not found"));
        Application app = opt.get();
        if (!app.getUser().getId().equals(auth.getId())) {
            // students can only upload to their own applications
            return ResponseEntity.status(403).body(Map.of("error","forbidden"));
        }
        Document d = new Document();
        d.setApplication(app);
        d.setFilename(file.getOriginalFilename());
        d.setMimeType(file.getContentType());
        d.setContent(file.getBytes());
        docRepo.save(d);
        return ResponseEntity.ok(Map.of("documentId", d.getId()));
    }
}
