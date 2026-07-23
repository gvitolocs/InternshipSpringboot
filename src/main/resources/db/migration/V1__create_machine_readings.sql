CREATE TABLE machine_readings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    machine_id VARCHAR(16) NOT NULL,
    running BOOLEAN NOT NULL,
    alarm_1 BOOLEAN NOT NULL,
    alarm_2 BOOLEAN NOT NULL,
    total_counter BIGINT NOT NULL,
    daily_counter BIGINT NOT NULL,
    velocity DECIMAL(10, 3) NOT NULL,
    temperature DECIMAL(10, 3) NOT NULL,
    recorded_at TIMESTAMP(6) NOT NULL,
    created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
);

CREATE INDEX idx_machine_readings_latest
    ON machine_readings (machine_id, recorded_at DESC, id DESC);

CREATE INDEX idx_machine_readings_range
    ON machine_readings (machine_id, recorded_at);
