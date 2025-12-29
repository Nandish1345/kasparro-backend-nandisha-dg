package com.kasparro.backend.repositories;

import com.kasparro.backend.models.RawApiData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface RawApiDataRepository extends JpaRepository<RawApiData, UUID> {
}
