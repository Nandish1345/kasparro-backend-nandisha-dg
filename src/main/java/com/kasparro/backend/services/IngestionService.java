package com.kasparro.backend.services;

import com.kasparro.backend.models.RawApiData;
import com.kasparro.backend.models.RawCsvData;
import com.kasparro.backend.repositories.RawApiDataRepository;
import com.kasparro.backend.repositories.RawCsvDataRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class IngestionService {

    private final RawApiDataRepository rawApiDataRepository;
    private final RawCsvDataRepository rawCsvDataRepository;

    @Transactional
    public void saveRawApiData(String payload) {
        RawApiData rawData = RawApiData.builder()
                .payload(payload)
                .build();
        rawApiDataRepository.save(rawData);
        log.info("Saved raw API data. ID: {}", rawData.getId());
    }

    @Transactional
    public void saveRawCsvData(String payload, String filename) {
        RawCsvData rawData = RawCsvData.builder()
                .payload(payload)
                .sourceFilename(filename)
                .build();
        rawCsvDataRepository.save(rawData);
        log.info("Saved raw CSV data. ID: {}", rawData.getId());
    }
}
