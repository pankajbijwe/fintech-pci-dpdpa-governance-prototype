package com.demo.governance;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class GovernanceRepository {
    private final JdbcTemplate jdbc;

    public GovernanceRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public long count(String sql) {
        Long result = jdbc.queryForObject(sql, Long.class);
        return result == null ? 0L : result;
    }

    public Map<String, Object> metrics() {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("auditEvents", count("select count(*) from audit_events"));
        result.put("paymentEvents", count("select count(*) from audit_events where event_type='PAYMENT_CREATED'"));
        result.put("consentGrantedEvents", count("select count(*) from audit_events where event_type='CONSENT_GRANTED'"));
        result.put("consentRevokedEvents", count("select count(*) from audit_events where event_type='CONSENT_REVOKED'"));
        result.put("totalConsents", count("select count(*) from consents"));
        result.put("activeConsents", count("select count(*) from consents where status='ACTIVE'"));
        result.put("revokedConsents", count("select count(*) from consents where status='REVOKED'"));
        result.put("auditEventsMissingTimestamp", count("select count(*) from audit_events where timestamp is null"));
        return result;
    }

    public List<Map<String, Object>> recentEvents(int limit) {
        String sql = "select event_id,service,event_type,timestamp from audit_events "
                + "order by timestamp desc nulls last, event_id desc limit ?";
        return jdbc.query(sql, (rs, n) -> {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("eventId", rs.getString("event_id"));
            row.put("service", rs.getString("service"));
            row.put("eventType", rs.getString("event_type"));
            Timestamp stamp = rs.getTimestamp("timestamp");
            row.put("timestamp", stamp == null ? null : stamp.toInstant().toString());
            return row;
        }, limit);
    }

    public List<Map<String, Object>> evidence() {
        Map<String, Object> metrics = metrics();
        long events = ((Number)metrics.get("auditEvents")).longValue();
        long missing = ((Number)metrics.get("auditEventsMissingTimestamp")).longValue();
        List<Map<String, Object>> rows = new ArrayList<>();
        rows.add(check("AUDIT_STORAGE", events > 0, "At least one audit event stored"));
        rows.add(check("PAYMENT_TRACE", ((Number)metrics.get("paymentEvents")).longValue() > 0, "PAYMENT_CREATED observed"));
        rows.add(check("CONSENT_GRANT_TRACE", ((Number)metrics.get("consentGrantedEvents")).longValue() > 0, "CONSENT_GRANTED observed"));
        rows.add(check("CONSENT_REVOKE_TRACE", ((Number)metrics.get("consentRevokedEvents")).longValue() > 0, "CONSENT_REVOKED observed"));
        rows.add(check("AUDIT_TIMESTAMPS", events > 0 && missing == 0, "All stored audit events have timestamps"));
        return rows;
    }

    private Map<String, Object> check(String id, boolean observed, String description) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("control", id);
        row.put("status", observed ? "OBSERVED" : "GAP_OR_NOT_TESTED");
        row.put("evidence", description);
        return row;
    }
}