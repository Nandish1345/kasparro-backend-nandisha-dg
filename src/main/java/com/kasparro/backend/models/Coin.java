package com.kasparro.backend.models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "coins", indexes = {
        @Index(name = "idx_coin_symbol", columnList = "symbol"),
        @Index(name = "idx_coin_source", columnList = "source")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Coin {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "coin_id", nullable = false)
    private String coinId; // e.g. "bitcoin"

    @Column(nullable = false)
    private String symbol;

    @Column(nullable = false)
    private String name;

    @Column(name = "price_usd")
    private BigDecimal priceUsd;

    @Column(name = "market_cap_usd")
    private BigDecimal marketCapUsd;

    @Column(nullable = false)
    private String source;

    @UpdateTimestamp // or manually set
    @Column(name = "ingested_at")
    private LocalDateTime ingestedAt;
}
