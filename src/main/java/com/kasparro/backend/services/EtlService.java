package com.kasparro.backend.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kasparro.backend.ingestion.CoinGeckoClient;
import com.kasparro.backend.ingestion.CsvReaderService;
import com.kasparro.backend.models.Coin;
import com.kasparro.backend.models.EtlCheckpoint;
import com.kasparro.backend.models.NormalizedCoinDto;
import com.kasparro.backend.repositories.CoinRepository;
import com.kasparro.backend.repositories.EtlCheckpointRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class EtlService {

    private final CoinGeckoClient coinGeckoClient;
    private final CsvReaderService csvReaderService;
    private final IngestionService ingestionService;
    private final TransformationService transformationService;
    private final CoinRepository coinRepository;
    private final EtlCheckpointRepository etlCheckpointRepository;
    private final ObjectMapper objectMapper; // For serializing CSV raw payload

    @Scheduled(fixedRateString = "${etl.scheduler.fixed-rate}")
    public void runEtlJob() {
        log.info("Starting ETL Job...");
        runCoinGeckoEtl();
        runCsvEtl("coins_sample.csv");
        runCsvEtl("coins_quirky.csv");
        log.info("ETL Job Finished.");
    }

    public void runCoinGeckoEtl() {
        String sourceId = "COINGECKO";
        try {
            log.info("Starting ETL for {}", sourceId);
            // Extract
            String rawJson = coinGeckoClient.fetchCoinMarketData();

            // Load Raw
            ingestionService.saveRawApiData(rawJson);

            // Transform
            List<NormalizedCoinDto> dtos = transformationService.transformCoinGeckoData(rawJson);

            // Load Unified
            saveNormalizedCoins(dtos);

            // Checkpoint
            updateCheckpoint(sourceId, "SUCCESS", null);
            log.info("ETL Success for {}", sourceId);

        } catch (Exception e) {
            log.error("ETL Failed for {}", sourceId, e);
            updateCheckpoint(sourceId, "FAILED", e.getMessage());
        }
    }

    public void runCsvEtl(String filename) {
        String sourceId = "CSV_" + filename.toUpperCase();
        try {
            log.info("Starting ETL for {}", sourceId);
            // Extract
            List<Map<String, String>> records = csvReaderService.readCsv(filename);
            
            if (records.isEmpty()) {
                log.info("No records found for {}", filename);
                return;
            }

            // Load Raw (Store strict JSON representation of CSV)
            String rawPayload = objectMapper.writeValueAsString(records);
            ingestionService.saveRawCsvData(rawPayload, filename);

            // Transform
            List<NormalizedCoinDto> dtos = transformationService.transformCsvData(records, filename);

            // Load Unified
            saveNormalizedCoins(dtos);

            // Checkpoint
            updateCheckpoint(sourceId, "SUCCESS", null);
            log.info("ETL Success for {}", sourceId);

        } catch (Exception e) {
            log.error("ETL Failed for {}", sourceId, e);
            updateCheckpoint(sourceId, "FAILED", e.getMessage());
        }
    }

    @Transactional
    protected void saveNormalizedCoins(List<NormalizedCoinDto> dtos) {
        for (NormalizedCoinDto dto : dtos) {
            Optional<Coin> existing = coinRepository.findByCoinIdAndSource(dto.getCoinId(), dto.getSource());
            if (existing.isPresent()) {
                Coin coin = existing.get();
                coin.setPriceUsd(dto.getPriceUsd());
                coin.setMarketCapUsd(dto.getMarketCapUsd());
                coin.setName(dto.getName());
                coin.setSymbol(dto.getSymbol());
                coin.setIngestedAt(LocalDateTime.now());
                coinRepository.save(coin);
            } else {
                Coin coin = Coin.builder()
                        .coinId(dto.getCoinId())
                        .symbol(dto.getSymbol())
                        .name(dto.getName())
                        .priceUsd(dto.getPriceUsd())
                        .marketCapUsd(dto.getMarketCapUsd())
                        .source(dto.getSource())
                        .ingestedAt(LocalDateTime.now())
                        .build();
                coinRepository.save(coin);
            }
        }
    }

    private void updateCheckpoint(String sourceId, String status, String errorMessage) {
        EtlCheckpoint checkpoint = etlCheckpointRepository.findById(sourceId)
                .orElse(EtlCheckpoint.builder().sourceId(sourceId).build());

        checkpoint.setLastProcessedAt(LocalDateTime.now());
        checkpoint.setStatus(status);
        checkpoint.setErrorMessage(errorMessage);
        etlCheckpointRepository.save(checkpoint);
    }
}
