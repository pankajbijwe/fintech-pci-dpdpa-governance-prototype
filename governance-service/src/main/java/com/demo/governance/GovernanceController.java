package com.demo.governance;

import java.util.List;
import java.util.Map;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class GovernanceController {
    private final GovernanceRepository repo;

    public GovernanceController(GovernanceRepository repo) { this.repo = repo; }

    @GetMapping("/api/health")
    public Map<String, String> health() { return Map.of("status", "UP"); }

    @GetMapping({"/api/metrics", "/api/dashboard/overview"})
    public Map<String, Object> metrics() { return repo.metrics(); }

    @GetMapping("/api/events")
    public List<Map<String, Object>> recent(@RequestParam(defaultValue = "25") int limit) {
        return repo.recentEvents(Math.max(1, Math.min(100, limit)));
    }

    @GetMapping("/api/evidence")
    public List<Map<String, Object>> evidence() { return repo.evidence(); }

    @GetMapping(value="/api/evidence.csv", produces="text/csv")
    public ResponseEntity<String> exportEvidence() {
        StringBuilder csv = new StringBuilder("control,status,evidence\r\n");
        for (Map<String, Object> row : repo.evidence()) {
            csv.append(row.get("control")).append(',')
               .append(row.get("status")).append(',')
               .append(row.get("evidence")).append("\r\n");
        }
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=governance-evidence.csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(csv.toString());
    }
}