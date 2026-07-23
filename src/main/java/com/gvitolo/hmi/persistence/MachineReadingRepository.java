package com.gvitolo.hmi.persistence;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.Optional;

public interface MachineReadingRepository extends JpaRepository<MachineReadingEntity, Long> {
    Optional<MachineReadingEntity> findTopByMachineIdOrderByRecordedAtDescIdDesc(String machineId);

    Page<MachineReadingEntity> findByMachineIdOrderByRecordedAtDescIdDesc(String machineId, Pageable pageable);

    Page<MachineReadingEntity> findByMachineIdAndRecordedAtBetweenOrderByRecordedAtDescIdDesc(
            String machineId,
            Instant from,
            Instant to,
            Pageable pageable
    );
}
