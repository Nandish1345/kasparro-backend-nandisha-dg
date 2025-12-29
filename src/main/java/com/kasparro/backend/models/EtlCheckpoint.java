package com.kasparro.backend.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "etl_checkpoint")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EtlCheckpoint {

    @Id
    @Column(name = "source_id")
    private String sourceId; // e.g. "COINGECKO", "CSV_FILE_1"

    @Column(name = "last_processed_at")
    private LocalDateTime lastProcessedAt;

    private String status; // SUCCESS, FAILED

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;
}
