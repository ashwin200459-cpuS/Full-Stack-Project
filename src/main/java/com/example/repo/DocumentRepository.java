package com.example.repo;

import com.example.model.Document;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;
import java.util.List;

public interface DocumentRepository extends JpaRepository<Document, UUID> {
    List<Document> findByApplicationId(java.util.UUID applicationId);
}
