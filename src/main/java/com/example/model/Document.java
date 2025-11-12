package com.example.model;

import jakarta.persistence.*;
import lombok.Data;
import java.util.UUID;

@Entity
@Table(name = "documents")
@Data
public class Document {
    @Id
    private UUID id = UUID.randomUUID();

    @ManyToOne
    @JoinColumn(name = "application_id")
    private Application application;

    private String filename;

    @Lob
    private byte[] content;

    private String mimeType;

    private boolean verified = false;
}
