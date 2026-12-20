package com.demo.consent.producer;
import com.demo.consent.entity.ConsentEntity;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
@Service
public class ConsentProducer {
  private final KafkaTemplate<String,String> kafka;
  private final ObjectMapper mapper;
  public ConsentProducer(KafkaTemplate<String,String> kafka,ObjectMapper mapper) { this.kafka=kafka; this.mapper=mapper; }
  public void publish(String eventType,ConsentEntity c) {
    try {
      // Keep payload limited to a purpose label; no raw personal data or card values.
      String body=mapper.writeValueAsString(Map.of(
        "eventId",UUID.randomUUID().toString(),
        "service","consent-service", "actor",c.customerId,
        "eventType",eventType,"payload",c.purpose,
        "timestamp",Instant.now().toString()));
      kafka.send("audit-topic",c.consentId,body).get();
    } catch (Exception e) {
      // DB already committed: demo limitation, requires outbox for atomic delivery.
      throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"Consent saved, audit publication unconfirmed",e);
    }
  }
}
