package com.gvitolo.hmi.persistence;

import com.gvitolo.hmi.machine.MachineReading;
import org.springframework.stereotype.Component;

@Component
public class MachineReadingMapper {
    public MachineReadingEntity toEntity(MachineReading reading) {
        return new MachineReadingEntity(
                reading.machineId(),
                reading.running(),
                reading.alarm1(),
                reading.alarm2(),
                reading.totalCounter(),
                reading.dailyCounter(),
                reading.velocity(),
                reading.temperature(),
                reading.recordedAt()
        );
    }

    public MachineReading toDomain(MachineReadingEntity entity) {
        return new MachineReading(
                entity.getMachineId(),
                entity.isRunning(),
                entity.isAlarm1(),
                entity.isAlarm2(),
                entity.getTotalCounter(),
                entity.getDailyCounter(),
                entity.getVelocity(),
                entity.getTemperature(),
                entity.getRecordedAt()
        );
    }
}
