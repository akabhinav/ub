package com.uber.trip.event;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class TripEventPublisher {

    private final KafkaTemplate<String, TripEvent> kafkaTemplate;
    private static final String TRIP_EVENTS_TOPIC = "trip-events";

    public void publishTripEvent(TripEvent event) {
        try {
            log.info("Publishing trip event: {} for trip ID: {}", event.getEventType(), event.getTripId());
            kafkaTemplate.send(TRIP_EVENTS_TOPIC, event.getTripId().toString(), event);
        } catch (Exception e) {
            log.error("Error publishing trip event: {}", event, e);
            // Don't throw exception to prevent transaction rollback
        }
    }
}
