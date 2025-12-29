package com.kasparro.backend.repositories;

import com.kasparro.backend.models.RawCsvData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface RawCsvDataRepository extends JpaRepository<RawCsvData, UUID> {
}
