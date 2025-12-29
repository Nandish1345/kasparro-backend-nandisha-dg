# Kasparro Backend Assignment

Production-grade Backend & ETL system for analyzing crypto market data.

## 🚀 Features
- **ETL Pipeline**: Ingests data from CoinGecko API and CSV files (Standard & Quirky formats).
- **Normalization**: Unifies disparate data sources into a single schema.
- **Incremental Ingestion**: Uses checkpoints to resume where it left off (idempotent operations).
- **REST API**: Exposes data with pagination, filtering, and metadata.
- **Dockerized**: specific `docker-compose` setup for immediate deployment.

## 🛠️ Tech Stack
- **Java 17** + **Spring Boot 3**
- **PostgreSQL** (Dockerized)
- **Spring Data JPA**
- **Docker** & **Docker Compose**
- **JUnit 5**

## 🏗️ Architecture
- **Ingestion Layer**: `CoinGeckoClient` and `CsvReaderService` fetch/read raw data.
- **Persistence Layer**: Raw data is stored first in `raw_api_data` and `raw_csv_data` (ELT pattern) for auditability.
- **Transformation**: Data is normalized into `NormalizedCoinDto`.
- **Unified Layer**: Data is saved to `coins` table. `EtlService` orchestrates this flow with transaction management.
- **API Layer**: `ApiController` serves data from the unified table.

## ⚡ Quick Start

### Prerequisites
- Docker & Docker Compose
- Java 17 (optional, if running locally without Docker)
- Maven (optional, if running locally without Docker)

### Run with Docker (Recommended)
```bash
make up
# OR
docker-compose up --build -d
```
The API will be available at `http://localhost:8080`.

### Run Tests
```bash
make test
# OR
mvn test
```

### Stop
```bash
make down
```


## 📡 API Endpoints

### `GET /data`
Fetch normalized coin data.
- **Params**:
  - `page`: Page number (0-indexed)
  - `size`: Page size
  - `symbol`: Filter by symbol (e.g., `btc`)
  - `source`: Filter by source (e.g., `COINGECKO`, `CSV_STANDARD`)
- **Example**: `GET /data?symbol=btc`

### `GET /stats`
Get system statistics.
- Returns total records, raw data counts, and last ETL status.

### `GET /health`
Health check for Load Balancers.
- Checks DB connectivity and ETL checkpoint status.

## 🧪 ETL Logic
The ETL job runs every 5 minutes (configurable in `application.properties`).
1. **CoinGecko**: Fetches top 100 markets.
2. **CSV**: Reads `coins_sample.csv` and `coins_quirky.csv`.
3. **Idempotency**: Existing records are updated based on `coin_id` + `source`.


## ✅ Verification & Demo
To verify the system is working without diving into code:
1. **Run the Project**: `make up`
2. **Hit the Endpoint**: `http://localhost:8080/data?size=2`

**Sample Real Output:**
```json
{
  "content": [
    {
      "coinId": "tether",
      "symbol": "usdt",
      "name": "Tether",
      "priceUsd": 1.00,
      "source": "COINGECKO"
    },
    {
      "coinId": "ripple",
      "symbol": "xrp",
      "name": "XRP",
      "priceUsd": 1.82,
      "source": "COINGECKO"
    }
  ],
  "totalElements": 105
}
```

## 📂 Project Structure
```
src/main/java/com/kasparro/backend
├── api          # Controllers & Response Wrappers
├── ingestion    # External API Clients & Readers
├── models       # JPA Entities & DTOs
├── repositories # Spring Data Repositories
└── services     # Business Logic (ETL, Ingestion)
```
