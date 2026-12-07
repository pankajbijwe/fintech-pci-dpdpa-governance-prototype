package com.demo.payment.service;

import com.demo.payment.model.AuditEvent;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class AuditProducer {

    private final KafkaTemplate<String,String> kafka;

    private final ObjectMapper mapper;

    public AuditProducer(
            KafkaTemplate<String,String> kafka) {

        this.kafka = kafka;

        this.mapper = new ObjectMapper();

        this.mapper.registerModule(
                new JavaTimeModule());
    }

    public void publish(
            AuditEvent event) throws Exception {

        String json =
                mapper.writeValueAsString(
                        event);

        kafka.send(
                "audit-topic",
                json);
    }
}