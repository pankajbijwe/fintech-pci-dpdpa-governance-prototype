package com.demo.payment;

import java.time.Instant;
import java.util.UUID;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/payments")
public class PaymentController {

    private final KafkaTemplate<String,Object> kafka;

    public PaymentController(
            KafkaTemplate<String,Object> kafka) {

        this.kafka = kafka;
    }

    @PostMapping
    public String payment() {

        AuditEvent event =
                new AuditEvent(
                        UUID.randomUUID().toString(),
                        "payment-service",
                        "customer1",
                        "PAYMENT_CREATED",
                        "SUCCESS",
                        Instant.now(),
                        "TOKEN_123"
                );

        kafka.send(
                "audit-topic",
                event);

        return "PAYMENT OK";
    }
}