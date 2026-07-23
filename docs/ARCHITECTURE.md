# Architecture

## Package Layout

| Package | Responsibility |
| --- | --- |
| `config` | Typed configuration, WebSocket broker setup, polling executor, shared clock |
| `machine` | Domain records for machines, sensor values, readings, and connection status |
| `modbus` | Hardware and simulation implementations of the `ModbusClient` port |
| `monitoring` | Scheduled polling, counter handling, retry backoff, metrics, status tracking |
| `persistence` | JPA entity, repository, and mapper for normalized readings |
| `api` | REST controllers, response DTOs, and exception mapping |
| `realtime` | STOMP publishing for machine updates |
| `health` | Actuator health detail for machine polling state |

## Runtime Flow

1. `HmiProperties` binds machine and Modbus settings from `application.yml` and environment variables.
2. `MachineCatalog` normalizes and validates the configured machine ids.
3. `MachineMonitoringCoordinator` starts one fixed-delay polling loop per machine after application readiness.
4. `MachineMonitoringService` reads the configured `ModbusClient`, applies total and daily counters, saves the reading, updates status, publishes a realtime event, and records Micrometer metrics.
5. Failed polls do not write synthetic readings. They update status, schedule exponential backoff, and leave the last persisted reading intact.
6. REST, STOMP, health, and the dashboard all read from the same persisted and in-memory status model.

## Data Model

The JavaFX prototype stored one table per machine. This remake uses a single normalized table:

```sql
machine_readings(
  id,
  machine_id,
  running,
  alarm_1,
  alarm_2,
  total_counter,
  daily_counter,
  velocity,
  temperature,
  recorded_at,
  created_at
)
```

The latest-reading path is indexed by `(machine_id, recorded_at desc, id desc)`. Range queries use `(machine_id, recorded_at)`.

## Profiles

- `simulated`: deterministic local sensor values, no external services required.
- `modbus`: JLibModbus-backed TCP reads against the configured host and machine ports.

No profile is selected by default so deployment intent is explicit.

## Reconnection

Each failed poll increments `consecutiveFailures`, records `lastFailedPollAt`, and calculates `nextRetryAt` with capped exponential backoff. The default delay starts at 2 seconds and caps at 30 seconds.

Realtime publishes only after a reading is successfully persisted. The service tracks the latest published timestamp per machine so an older sample cannot replace a newer one on the STOMP stream.
