package com.kasparro.backend.api;

import com.kasparro.backend.models.Coin;
import com.kasparro.backend.models.EtlCheckpoint;
import com.kasparro.backend.repositories.CoinRepository;
import com.kasparro.backend.repositories.EtlCheckpointRepository;
import com.kasparro.backend.repositories.RawApiDataRepository;
import com.kasparro.backend.repositories.RawCsvDataRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class ApiController {

    private final CoinRepository coinRepository;
    private final EtlCheckpointRepository etlCheckpointRepository;
    private final RawApiDataRepository rawApiDataRepository;
    private final RawCsvDataRepository rawCsvDataRepository;
    private final DataSource dataSource;

    @GetMapping("/data")
    public ResponseEntity<ApiResponse<Page<Coin>>> getData(
            @RequestParam(required = false) String symbol,
            @RequestParam(required = false) String source,
            Pageable pageable) {
        long startTime = System.currentTimeMillis();

        Page<Coin> result;
        if (symbol != null && !symbol.isEmpty()) {
            result = coinRepository.findBySymbolIgnoreCase(symbol, pageable);
        } else if (source != null && !source.isEmpty()) {
            result = coinRepository.findBySource(source, pageable);
        } else {
            result = coinRepository.findAll(pageable);
        }

        return ResponseEntity.ok(ApiResponse.success(result, startTime));
    }

    @GetMapping("/health")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getHealth() {
        long startTime = System.currentTimeMillis();
        Map<String, Object> status = new HashMap<>();

        // DB Connectivity
        boolean dbUp = false;
        try (Connection conn = dataSource.getConnection()) {
            dbUp = conn.isValid(2);
        } catch (SQLException e) {
            dbUp = false;
        }
        status.put("database", dbUp ? "UP" : "DOWN");

        // ETL Status (Last Run check)
        List<EtlCheckpoint> checkpoints = etlCheckpointRepository.findAll();
        status.put("etl_checkpoints", checkpoints);

        return ResponseEntity.ok(ApiResponse.success(status, startTime));
    }

    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getStats() {
        long startTime = System.currentTimeMillis();
        Map<String, Object> stats = new HashMap<>();

        stats.put("total_coins_unified", coinRepository.count());
        stats.put("raw_api_records", rawApiDataRepository.count());
        stats.put("raw_csv_records", rawCsvDataRepository.count());

        List<EtlCheckpoint> checkpoints = etlCheckpointRepository.findAll();
        LocalDateTime lastSuccess = checkpoints.stream()
                .filter(c -> "SUCCESS".equals(c.getStatus()))
                .map(EtlCheckpoint::getLastProcessedAt)
                .max(LocalDateTime::compareTo)
                .orElse(null);
        
        LocalDateTime lastFailure = checkpoints.stream()
                .filter(c -> "FAILED".equals(c.getStatus()))
                .map(EtlCheckpoint::getLastProcessedAt)
                .max(LocalDateTime::compareTo)
                .orElse(null);

        stats.put("last_etl_success", lastSuccess);
        stats.put("last_etl_failure", lastFailure);

        return ResponseEntity.ok(ApiResponse.success(stats, startTime));
    }
}
