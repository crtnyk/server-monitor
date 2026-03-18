# server-monitor

REST API for collecting server resource metrics and event logs. Agents on your servers POST data here. Built with Spring Boot 3.4, PostgreSQL, Flyway.

## Stack

Java 17, Spring Boot, Spring Data JPA, PostgreSQL, Flyway, Bucket4j (rate limiting), SpringDoc OpenAPI, Lombok

## Setup

```bash
# database
docker run -d --name servermonitor-db \
  -e POSTGRES_DB=servermonitor \
  -e POSTGRES_USER=servermonitor \
  -e POSTGRES_PASSWORD=servermonitor \
  -p 5432:5432 postgres:16-alpine

# run (dev profile seeds a demo client + prints API key to console)
cp .env.example .env
SPRING_PROFILES_ACTIVE=dev ./mvnw spring-boot:run
```

## Endpoints

```
POST /api/v1/ingest/snapshot   - submit server metrics
POST /api/v1/ingest/events     - submit event log entries
GET  /health                   - health check
GET  /swagger-ui.html          - API docs
```

All `/api/*` endpoints require `X-API-Key` header.

## Usage

**Snapshot:**
```bash
curl -X POST http://localhost:8080/api/v1/ingest/snapshot \
  -H "Content-Type: application/json" \
  -H "X-API-Key: YOUR_KEY" \
  -d '{
    "hostname": "web-01",
    "collected_at": "2026-03-18T10:00:00Z",
    "cpu_usage_percent": 42.5,
    "memory_total_bytes": 17179869184,
    "memory_used_bytes": 12884901888,
    "disk_total_bytes": 536870912000,
    "disk_free_bytes": 214748364800,
    "uptime_seconds": 864000
  }'
```

**Event logs:**
```bash
curl -X POST http://localhost:8080/api/v1/ingest/events \
  -H "Content-Type: application/json" \
  -H "X-API-Key: YOUR_KEY" \
  -d '{
    "hostname": "web-01",
    "events": [
      {
        "event_time": "2026-03-18T09:45:00Z",
        "source": "Service Control Manager",
        "log_name": "System",
        "level": "ERROR",
        "event_id": 7034,
        "message": "The IIS Admin Service terminated unexpectedly."
      }
    ]
  }'
```

## Data Model

```
clients → servers → snapshots
                  → event_logs
```

Servers auto-register on first report. Per-client API keys, SHA-256 hashed with prefix index.

## Snapshot Fields

`hostname`*, `collected_at`*, `ip_address`, `os_type`, `os_version`, `agent_version`, `uptime_seconds`, `cpu_usage_percent`, `cpu_cores`, `memory_total_bytes`, `memory_used_bytes`, `memory_free_bytes`, `disk_total_bytes`, `disk_used_bytes`, `disk_free_bytes`, `network_in_bytes`, `network_out_bytes`, `process_count`, `top_processes` (JSON), `services_status` (JSON)

\* required

## Config

| Variable | Default |
|----------|---------|
| `DATABASE_URL` | `jdbc:postgresql://localhost:5432/servermonitor` |
| `DATABASE_USER` | `servermonitor` |
| `DATABASE_PASSWORD` | `servermonitor` |
| `PORT` | `8080` |
| `RATE_LIMIT_RPM` | `120` |

## License

MIT
