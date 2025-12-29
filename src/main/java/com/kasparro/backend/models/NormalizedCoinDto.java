package com.kasparro.backend.models;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class NormalizedCoinDto {
    private String coinId;
    private String symbol;
    private String name;
    private BigDecimal priceUsd;
    private BigDecimal marketCapUsd;
    private String source;
}
