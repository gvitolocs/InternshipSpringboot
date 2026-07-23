# Interview Notes

## Project Summary

This is a Spring Boot HMI service that remakes a JavaFX industrial monitoring prototype. It polls three Modbus TCP machines, stores each sample in a normalized relational table, exposes REST and realtime STOMP APIs, and serves a browser dashboard.

## Design Choices

- Spring Boot 4.1 and Java 17 were chosen because Spring's current system requirements support Java 17 and Maven Central publishes the stable Boot 4.1.0 parent.
- Polling is owned by a scheduler rather than a UI loop, so the backend can continue collecting data without a browser connected.
- The database schema is managed by Flyway and validated by Hibernate on startup.
- The Modbus adapter is behind an interface, which makes testing and simulation straightforward.
- The realtime stream publishes only after persistence succeeds, so browser state reflects committed readings.
- Failure handling keeps the latest good reading while separately reporting connection state and retry timing.

## Demonstration Path

1. Run `./mvnw spring-boot:run -Dspring-boot.run.profiles=simulated`.
2. Open `http://localhost:8080/`.
3. Show `GET /api/machines`.
4. Show `GET /actuator/health`.
5. Point to `src/main/resources/db/migration/V1__create_machine_readings.sql` for schema ownership.

## Talking Points

- The original JavaFX app mixed UI, polling, Modbus, and persistence concerns. The remake separates these into packages with narrow responsibilities.
- The simulated profile gives a reliable demo without masking the production `modbus` profile.
- The normalized table is easier to index, query, and extend than one table per machine.
- The polling service uses capped backoff so a failing machine does not consume the scheduler continuously.
- The browser dashboard is intentionally small and consumes the same public APIs that another client would use.
