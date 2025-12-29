package com.kasparro.backend.ingestion;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Service;

import java.io.FileReader;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class CsvReaderService {

    public List<Map<String, String>> readCsv(String filePath) {
        List<Map<String, String>> records = new ArrayList<>();
        Path path = Paths.get(filePath);

        if (!Files.exists(path)) {
            log.warn("CSV file not found: {}", filePath);
            return records;
        }

        try (Reader reader = new FileReader(path.toFile());
             CSVParser csvParser = new CSVParser(reader, CSVFormat.DEFAULT
                     .builder()
                     .setHeader()
                     .setSkipHeaderRecord(true)
                     .setIgnoreHeaderCase(true)
                     .setTrim(true)
                     .setIgnoreSurroundingSpaces(true) // Handle spaces around delimiters
                     .setDelimiter(',') // Default to comma, might need detection for semi-colon
                     .build())) {

            for (CSVRecord csvRecord : csvParser) {
                records.add(csvRecord.toMap());
            }

        } catch (Exception e) {
            // Try different delimiter if comma failed or just generic error
             log.info("Standard CSV parsing failed, retrying with semicolon for file: {}", filePath);
             return readCsvWithSemicolon(filePath);
        }
        return records;
    }

    private List<Map<String, String>> readCsvWithSemicolon(String filePath) {
        List<Map<String, String>> records = new ArrayList<>();
        try (Reader reader = new FileReader(filePath);
             CSVParser csvParser = new CSVParser(reader, CSVFormat.DEFAULT
                     .builder()
                     .setHeader()
                     .setSkipHeaderRecord(true)
                     .setIgnoreHeaderCase(true)
                     .setTrim(true)
                     .setIgnoreSurroundingSpaces(true)
                     .setDelimiter(';') 
                     .build())) {

            for (CSVRecord csvRecord : csvParser) {
                records.add(csvRecord.toMap());
            }
        } catch (Exception e) {
            log.error("Failed to read CSV file: {}", filePath, e);
            throw new RuntimeException("CSV read failed for " + filePath, e);
        }
        return records;
    }
}
