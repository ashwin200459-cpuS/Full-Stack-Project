package com.example.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "applications")
@Data
public class Application {
    @Id
    private UUID id = UUID.randomUUID();

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    private String status = "pending";

    private String course;

    private OffsetDateTime appliedOn = OffsetDateTime.now();

    private String notes;
}
