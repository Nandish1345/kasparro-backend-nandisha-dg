package com.kasparro.backend.repositories;

import com.kasparro.backend.models.Coin;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface CoinRepository extends JpaRepository<Coin, UUID> {
    Optional<Coin> findByCoinIdAndSource(String coinId, String source);
    Page<Coin> findBySymbolIgnoreCase(String symbol, Pageable pageable);
    Page<Coin> findBySource(String source, Pageable pageable);
}
