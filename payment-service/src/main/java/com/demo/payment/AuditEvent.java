package com.demo.payment;

import java.time.Instant;

public class AuditEvent {

    private String eventId;
    private String service;
    private String actor;
    private String eventType;
    private String outcome;
    private Instant timestamp;
    private String payload;

    public AuditEvent() {
    }

    public AuditEvent(
            String eventId,
            String service,
            String actor,
            String eventType,
            String outcome,
            Instant timestamp,
            String payload) {

        this.eventId = eventId;
        this.service = service;
        this.actor = actor;
        this.eventType = eventType;
        this.outcome = outcome;
        this.timestamp = timestamp;
        this.payload = payload;
    }

    public String getEventId() {
        return eventId;
    }

    public void setEventId(String eventId) {
        this.eventId = eventId;
    }

    public String getService() {
        return service;
    }

    public void setService(String service) {
        this.service = service;
    }

    public String getActor() {
        return actor;
    }

    public void setActor(String actor) {
        this.actor = actor;
    }

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public String getOutcome() {
        return outcome;
    }

    public void setOutcome(String outcome) {
        this.outcome = outcome;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }

    public String getPayload() {
        return payload;
    }

    public void setPayload(String payload) {
        this.payload = payload;
    }
}