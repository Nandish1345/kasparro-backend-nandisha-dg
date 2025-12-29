package com.kasparro.backend.ingestion;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

@Service
@Slf4j
public class CoinGeckoClient {

    private final RestTemplate restTemplate;

    @Value("${coingecko.api.key:}")
    private String apiKey;

    private static final String BASE_URL = "https://api.coingecko.com/api/v3";

    public CoinGeckoClient() {
        this.restTemplate = new RestTemplate();
    }

    public String fetchCoinMarketData() {
        // Fetch top 100 coins vs USD
        String url = UriComponentsBuilder.fromHttpUrl(BASE_URL + "/coins/markets")
                .queryParam("vs_currency", "usd")
                .queryParam("order", "market_cap_desc")
                .queryParam("per_page", 100)
                .queryParam("page", 1)
                .queryParam("sparkline", false)
                .toUriString();
        
        // If API key is present, could add header or param. Free tier doesn't strictly need it for low volume.
        // For Pro, it's x-cg-pro-api-key header or param.
        
        try {
            log.info("Fetching data from CoinGecko: {}", url);
            return restTemplate.getForObject(url, String.class);
        } catch (Exception e) {
            log.error("Failed to fetch data from CoinGecko", e);
            throw new RuntimeException("CoinGecko fetch failed", e);
        }
    }
}
