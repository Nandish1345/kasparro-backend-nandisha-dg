package com.kasparro.backend.services;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kasparro.backend.models.NormalizedCoinDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class TransformationService {

    private final ObjectMapper objectMapper;

    public List<NormalizedCoinDto> transformCoinGeckoData(String jsonPayload) {
        List<NormalizedCoinDto> dtos = new ArrayList<>();
        try {
            List<Map<String, Object>> coins = objectMapper.readValue(jsonPayload, new TypeReference<>(){});
            for (Map<String, Object> coin : coins) {
                dtos.add(NormalizedCoinDto.builder()
                        .coinId((String) coin.get("id"))
                        .symbol((String) coin.get("symbol"))
                        .name((String) coin.get("name"))
                        .priceUsd(toBigDecimal(coin.get("current_price")))
                        .marketCapUsd(toBigDecimal(coin.get("market_cap")))
                        .source("COINGECKO")
                        .build());
            }
        } catch (Exception e) {
            log.error("Failed to transform CoinGecko data", e);
            throw new RuntimeException("Transformation failed", e);
        }
        return dtos;
    }

    public List<NormalizedCoinDto> transformCsvData(List<Map<String, String>> records, String filename) {
        List<NormalizedCoinDto> dtos = new ArrayList<>();
        // Detect source type based on filename or checking headers
        boolean isQuirky = filename.contains("quirky");

        for (Map<String, String> record : records) {
            try {
                if (isQuirky) {
                    // Mapping for quirky CSV
                    dtos.add(NormalizedCoinDto.builder()
                            .coinId(record.getOrDefault("id", "").toLowerCase())
                            .symbol(record.getOrDefault("ticker", "").toLowerCase())
                            .name(record.get("coin_name"))
                            .priceUsd(toBigDecimal(record.get("current_price")))
                            .marketCapUsd(toBigDecimal(record.get("market_valuation")))
                            .source("CSV_QUIRKY")
                            .build());
                } else {
                    // Mapping for standard CSV
                    dtos.add(NormalizedCoinDto.builder()
                            .coinId(record.getOrDefault("coin_id", "").toLowerCase())
                            .symbol(record.getOrDefault("symbol", "").toLowerCase())
                            .name(record.get("name"))
                            .priceUsd(toBigDecimal(record.get("price_usd")))
                            .marketCapUsd(toBigDecimal(record.get("market_cap_usd")))
                            .source("CSV_STANDARD")
                            .build());
                }
            } catch (Exception e) {
                log.warn("Skipping invalid row in {}: {}", filename, record, e);
            }
        }
        return dtos;
    }

    private BigDecimal toBigDecimal(Object value) {
        if (value == null) return null;
        try {
            return new BigDecimal(value.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
