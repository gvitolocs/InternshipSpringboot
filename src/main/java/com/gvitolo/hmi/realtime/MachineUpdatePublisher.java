package com.gvitolo.hmi.realtime;

import com.gvitolo.hmi.api.MachineReadingResponse;
import com.gvitolo.hmi.api.MachineStatusResponse;
import com.gvitolo.hmi.machine.MachineConnectionStatus;
import com.gvitolo.hmi.machine.MachineReading;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

@Component
public class MachineUpdatePublisher {
    private static final Logger log = LoggerFactory.getLogger(MachineUpdatePublisher.class);

    private final SimpMessagingTemplate messagingTemplate;

    public MachineUpdatePublisher(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    public void publish(MachineReading reading, MachineConnectionStatus status) {
        try {
            messagingTemplate.convertAndSend(
                    "/topic/machines/" + reading.machineId(),
                    MachineUpdateResponse.from(reading, status)
            );
        } catch (RuntimeException e) {
            log.warn("Could not publish realtime update for {}", reading.machineId(), e);
        }
    }

    public record MachineUpdateResponse(
            MachineReadingResponse reading,
            MachineStatusResponse status
    ) {
        static MachineUpdateResponse from(MachineReading reading, MachineConnectionStatus status) {
            return new MachineUpdateResponse(
                    MachineReadingResponse.from(reading),
                    MachineStatusResponse.from(status)
            );
        }
    }
}
