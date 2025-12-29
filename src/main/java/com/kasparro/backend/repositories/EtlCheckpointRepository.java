package com.kasparro.backend.repositories;

import com.kasparro.backend.models.EtlCheckpoint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EtlCheckpointRepository extends JpaRepository<EtlCheckpoint, String> {
}
