package com.kasparro.backend.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kasparro.backend.models.NormalizedCoinDto;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class TransformationServiceTest {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final TransformationService transformationService = new TransformationService(objectMapper);

    @Test
    void testTransformCoinGeckoData() throws Exception {
        String json = "[{\"id\":\"bitcoin\",\"symbol\":\"btc\",\"name\":\"Bitcoin\",\"current_price\":50000,\"market_cap\":1000000}]";
        List<NormalizedCoinDto> result = transformationService.transformCoinGeckoData(json);
        
        assertEquals(1, result.size());
        assertEquals("bitcoin", result.get(0).getCoinId());
        assertEquals(new BigDecimal("50000"), result.get(0).getPriceUsd());
    }

    @Test
    void testTransformCsvData_Standard() {
        Map<String, String> record = new HashMap<>();
        record.put("coin_id", "ethereum");
        record.put("symbol", "eth");
        record.put("name", "Ethereum");
        record.put("price_usd", "3000");
        record.put("market_cap_usd", "500000");
        
        List<NormalizedCoinDto> result = transformationService.transformCsvData(Collections.singletonList(record), "coins_sample.csv");
        
        assertEquals(1, result.size());
        assertEquals("ethereum", result.get(0).getCoinId());
        assertEquals("CSV_STANDARD", result.get(0).getSource());
    }

    @Test
    void testTransformCsvData_Quirky() {
        Map<String, String> record = new HashMap<>();
        record.put("id", "polkadot");
        record.put("ticker", "DOT");
        record.put("coin_name", "Polkadot");
        record.put("current_price", "7.50");
        record.put("market_valuation", "9000000");
        
        List<NormalizedCoinDto> result = transformationService.transformCsvData(Collections.singletonList(record), "coins_quirky.csv");
        
        assertEquals(1, result.size());
        assertEquals("polkadot", result.get(0).getCoinId()); // Should be lowercased
        assertEquals("dot", result.get(0).getSymbol()); // Should be lowercased
        assertEquals("CSV_QUIRKY", result.get(0).getSource());
    }
}
