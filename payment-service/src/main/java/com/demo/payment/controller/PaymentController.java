package com.demo.payment.controller;

import com.demo.payment.model.AuditEvent;

import com.demo.payment.service.AuditProducer;
import com.demo.payment.service.TokenizationService;

import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RequestParam;

import org.springframework.web.bind.annotation.RestController;


import java.util.UUID;

@RestController

@RequestMapping("/payments")
public class PaymentController {

    private final AuditProducer producer;

    private final TokenizationService tokenizationService;

    public PaymentController(
            AuditProducer producer,
            TokenizationService tokenizationService) {

        this.producer = producer;
        this.tokenizationService =
                tokenizationService;
    }

@PostMapping
public ResponseEntity<?> payment()
        throws Exception {

    AuditEvent event =
            new AuditEvent();

    event.setEventId(
            UUID.randomUUID()
                    .toString());

    event.setActor("customer1");

    event.setService(
            "payment-service");

    event.setEventType(
            "PAYMENT_CREATED");

    event.setPayload(
            "TOKEN123");

    event.setTimestamp(
        java.time.Instant.now().toString());

    producer.publish(event);

    return ResponseEntity.ok(
            event);
}
}