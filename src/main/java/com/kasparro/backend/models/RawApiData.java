package com.kasparro.backend.models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "raw_api_data")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RawApiData {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(columnDefinition = "TEXT") // Using TEXT to store JSON payload
    private String payload;

    @CreationTimestamp
    @Column(name = "ingested_at")
    private LocalDateTime ingestedAt;
}
