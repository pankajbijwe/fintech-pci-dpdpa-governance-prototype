package com.demo.audit.consumer;
import java.time.Instant;
import com.demo.audit.AuditEvent;
import com.demo.audit.entity.AuditEntity;
import com.demo.audit.repository.AuditRepository;

import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
@Component
public class AuditConsumer {

    private final AuditRepository repository;

    private final ObjectMapper mapper =
            new ObjectMapper();

    public AuditConsumer(
            AuditRepository repository) {

        this.repository = repository;
    }

    @KafkaListener(
            topics = "audit-topic",
            groupId = "audit-group")
    public void consume(
            String message)
            throws Exception {

        AuditEvent event =
                mapper.readValue(
                        message,
                        AuditEvent.class);

        AuditEntity entity =
                new AuditEntity();

        entity.setEventId(
                event.getEventId());

        entity.setActor(
                event.getActor());

        entity.setService(
                event.getService());

        entity.setEventType(
                event.getEventType());

        entity.setPayload(
                event.getPayload());

		if (event.getTimestamp() != null &&
			!event.getTimestamp().isBlank()) {

			entity.setTimestamp(
				Instant.parse(event.getTimestamp())
			);
		}

        repository.save(entity);

        System.out.println(
            "AUDIT EVENT SAVED");
    }
}