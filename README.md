# Industrial HMI

Spring Boot remake of the JavaFX industrial HMI prototype for machines `CS879`, `CS880`, and `CS881`.

The app polls Modbus TCP, persists normalized machine readings, exposes REST and STOMP realtime APIs, and serves a browser dashboard from `/`.

## Stack

- Java 17
- Spring Boot `4.1.0`
- Maven Wrapper
- Spring Web MVC, Spring Data JPA, Bean Validation
- Flyway, MySQL Connector/J, H2 for local simulation
- Actuator health/info/metrics
- WebSocket STOMP simple broker
- JUnit 5, Spring Boot test starters, Testcontainers dependencies

Spring Boot `4.1.0` was selected from Spring's stable documentation on July 23, 2026. Spring's system requirements page lists Spring Boot 4.1.x as Java 17+ compatible.

## Quick Start

Run with simulated readings and the default local H2 database:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=simulated
```

Open:

- Dashboard: http://localhost:8080/
- Machines API: http://localhost:8080/api/machines
- Health: http://localhost:8080/actuator/health

The app intentionally has no default `ModbusClient` bean. Choose `simulated` for local demos or `modbus` when real devices or Modbus simulators are available.

## MySQL

Create a local `.env` from `.env.example` and set real passwords locally:

```bash
cp .env.example .env
docker compose --env-file .env up -d mysql
```

Then run against MySQL:

```bash
export HMI_DB_URL="jdbc:mysql://localhost:3306/industrial_hmi?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true"
export HMI_DB_USER="industrial_hmi"
export HMI_DB_PASSWORD="change-me-locally"
./mvnw spring-boot:run -Dspring-boot.run.profiles=simulated
```

Use the hardware-backed client with:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=modbus
```

## Modbus Defaults

All three machines default to host `127.0.0.1`, unit id `1`, holding register address `1`, register count `3`, coil address `3`, coil count `3`, and scale `1000`.

| Machine | Port |
| --- | ---: |
| CS879 | 1502 |
| CS880 | 1503 |
| CS881 | 1504 |

Register and coil mapping:

| Source | Offset | Meaning |
| --- | ---: | --- |
| holding register | 0 | velocity / scale |
| holding register | 1 | temperature / scale |
| coil | 0 | running |
| coil | 1 | alarm 1 |
| coil | 2 | alarm 2 |

Override ports with `HMI_CS879_PORT`, `HMI_CS880_PORT`, and `HMI_CS881_PORT`. Override host with `HMI_MODBUS_HOST`.

## REST API

- `GET /api/machines`
- `GET /api/machines/{machineId}`
- `GET /api/machines/{machineId}/latest`
- `GET /api/machines/{machineId}/readings?page=0&size=50`
- `GET /api/machines/{machineId}/readings?from=2026-07-23T00:00:00Z&to=2026-07-23T23:59:59Z`

`size` is capped at 200.

## Realtime API

Connect to `/ws` with STOMP and subscribe to:

- `/topic/machines/CS879`
- `/topic/machines/CS880`
- `/topic/machines/CS881`

Messages contain:

```json
{
  "reading": {
    "machineId": "CS879",
    "running": true,
    "alarm1": false,
    "alarm2": false,
    "totalCounter": 12,
    "dailyCounter": 12,
    "velocity": 3.4,
    "temperature": 60.1,
    "recordedAt": "2026-07-23T10:15:30Z"
  },
  "status": {
    "machineId": "CS879",
    "connected": true,
    "simulated": true,
    "consecutiveFailures": 0
  }
}
```

## Verification

Run the full local verification suite:

```bash
./mvnw clean test
./mvnw verify
```

When Docker is available, the optional MySQL Testcontainers test runs automatically. Without Docker it is skipped.
