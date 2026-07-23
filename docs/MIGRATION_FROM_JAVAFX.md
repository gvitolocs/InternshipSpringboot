# Migration From JavaFX

The source project was a desktop JavaFX HMI that polled Modbus TCP and wrote readings to MySQL. This repository keeps the machine behavior while moving presentation, scheduling, persistence, and integration boundaries into Spring Boot.

## Preserved Behavior

- Machine ids: `CS879`, `CS880`, `CS881`
- Host default: `127.0.0.1`
- Ports: `1502`, `1503`, `1504`
- Unit id: `1`
- Holding register address/count: `1` / `3`
- Coil address/count: `3` / `3`
- Scale: `1000`
- Running and alarm values come from coils.
- Velocity and temperature come from holding registers.
- Total and daily counters increment only while the machine is running.
- Daily counters reset on date boundary.

## Major Changes

| JavaFX prototype | Spring Boot remake |
| --- | --- |
| Desktop UI thread | Browser dashboard served from `/` |
| UI-controlled timers | Spring-managed scheduled polling executor |
| Direct database code | Spring Data JPA repository with Flyway migration |
| One table per machine | Single normalized `machine_readings` table |
| Local-only state | REST API, actuator health, STOMP realtime topics |
| Manual setup expectations | Maven Wrapper, CI workflow, `.env.example`, compose file |

## Why Normalize Readings

One table per machine makes every API and migration repeat the same shape. A single `machine_readings` table keeps the schema stable as machines are added, makes dashboard and history queries uniform, and allows indexes to be shared by all machines.

## Hardware Boundary

The `ModbusClient` interface isolates machine communication. `JLibModbusClient` is enabled only with the `modbus` profile, while `SimulatedModbusClient` is enabled only with the `simulated` profile.

This keeps local development deterministic and makes production startup intentional.
