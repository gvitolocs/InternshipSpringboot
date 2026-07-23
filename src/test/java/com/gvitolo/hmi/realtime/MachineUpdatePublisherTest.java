package com.gvitolo.hmi.realtime;

import com.gvitolo.hmi.TestFixtures;
import com.gvitolo.hmi.machine.MachineConnectionStatus;
import com.gvitolo.hmi.machine.MachineReading;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class MachineUpdatePublisherTest {
    @Mock
    private SimpMessagingTemplate messagingTemplate;

    @Test
    void publishesMachineSpecificTopic() {
        MachineUpdatePublisher publisher = new MachineUpdatePublisher(messagingTemplate);
        MachineReading reading = TestFixtures.reading("CS879", Instant.parse("2026-07-23T10:00:00Z"));
        MachineConnectionStatus status = MachineConnectionStatus.disconnected("CS879", true).success(reading.recordedAt(), true);

        publisher.publish(reading, status);

        ArgumentCaptor<MachineUpdatePublisher.MachineUpdateResponse> payloadCaptor =
                ArgumentCaptor.forClass(MachineUpdatePublisher.MachineUpdateResponse.class);
        verify(messagingTemplate).convertAndSend(eq("/topic/machines/CS879"), payloadCaptor.capture());
        assertThat(payloadCaptor.getValue().reading().machineId()).isEqualTo("CS879");
        assertThat(payloadCaptor.getValue().status().connected()).isTrue();
    }

    @Test
    void swallowsMessagingFailuresSoPollingCanContinue() {
        MachineUpdatePublisher publisher = new MachineUpdatePublisher(messagingTemplate);
        MachineReading reading = TestFixtures.reading("CS879", Instant.parse("2026-07-23T10:00:00Z"));
        MachineConnectionStatus status = MachineConnectionStatus.disconnected("CS879", true);
        doThrow(new IllegalStateException("broker down")).when(messagingTemplate)
                .convertAndSend(any(String.class), any(MachineUpdatePublisher.MachineUpdateResponse.class));

        publisher.publish(reading, status);

        verify(messagingTemplate).convertAndSend(
                eq("/topic/machines/CS879"),
                any(MachineUpdatePublisher.MachineUpdateResponse.class)
        );
    }
}
