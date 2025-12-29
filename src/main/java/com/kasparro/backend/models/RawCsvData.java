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
@Table(name = "raw_csv_data")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RawCsvData {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(columnDefinition = "TEXT")
    private String payload;

    @Column(name = "source_filename")
    private String sourceFilename;

    @CreationTimestamp
    @Column(name = "ingested_at")
    private LocalDateTime ingestedAt;
}
