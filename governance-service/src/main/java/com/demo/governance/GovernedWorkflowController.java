package com.demo.governance;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import jakarta.annotation.PostConstruct;
import java.net.URI;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.time.Duration;
import java.util.*;

@RestController
@RequestMapping("/api/workflow")
public class GovernedWorkflowController {
  private final JdbcTemplate jdbc;
  private final ObjectMapper mapper;
  private final HttpClient http=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(4)).build();
  @Value("${demo.payment.url:http://payment-service:8081}") private String paymentBase;
  @Value("${demo.consent.url:http://consent-service:8083}") private String consentBase;
  public GovernedWorkflowController(JdbcTemplate jdbc,ObjectMapper mapper){this.jdbc=jdbc;this.mapper=mapper;}
  @PostConstruct public void init(){
    jdbc.execute("CREATE TABLE IF NOT EXISTS governance_decision_ledger (id BIGSERIAL PRIMARY KEY, correlation_id UUID NOT NULL, consent_id TEXT, customer_id TEXT NOT NULL, purpose TEXT NOT NULL, decision TEXT NOT NULL, reason TEXT NOT NULL, occurred_at TIMESTAMPTZ NOT NULL DEFAULT clock_timestamp(), prev_hash TEXT NOT NULL, record_hash TEXT NOT NULL)");
    jdbc.execute("CREATE INDEX IF NOT EXISTS governance_decision_correlation_idx ON governance_decision_ledger(correlation_id)");
  }
  private String sha(String value){try{byte[] d=MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));return HexFormat.of().formatHex(d);}catch(Exception e){throw new IllegalStateException(e);}}
  private synchronized void record(UUID cid,String consent,String customer,String purpose,String decision,String reason){
    String prev=jdbc.query("SELECT record_hash FROM governance_decision_ledger ORDER BY id DESC LIMIT 1",r->r.next()?r.getString(1):"GENESIS");
    Instant at=Instant.now().truncatedTo(java.time.temporal.ChronoUnit.MICROS);String hash=sha(prev+"|"+cid+"|"+consent+"|"+customer+"|"+purpose+"|"+decision+"|"+reason+"|"+at);
    jdbc.update("INSERT INTO governance_decision_ledger(correlation_id,consent_id,customer_id,purpose,decision,reason,occurred_at,prev_hash,record_hash) VALUES (?::uuid,?,?,?,?,?,?,?,?)",cid.toString(),consent,customer,purpose,decision,reason,java.sql.Timestamp.from(at),prev,hash);
  }
  private boolean matching(JsonNode node,String purpose){
    if(node==null||node.isNull())return false;
    if(node.isArray()){for(JsonNode child:node)if(matching(child,purpose))return true;return false;}
    return node.isObject() && "ACTIVE".equalsIgnoreCase(node.path("status").asText()) && purpose.equalsIgnoreCase(node.path("purpose").asText());
  }
  private String consentId(JsonNode node,String purpose){
    if(node==null)return "";if(node.isArray()){for(JsonNode child:node)if(matching(child,purpose))return child.path("consentId").asText("");return "";}
    return node.path("consentId").asText("");
  }
  @PostMapping("/authorize") public ResponseEntity<Map<String,Object>> authorize(@RequestBody Map<String,String> body){
    String customer=body.getOrDefault("customerId","").trim(),purpose=body.getOrDefault("purpose","").trim();
    if(!customer.matches("[A-Za-z0-9_-]{1,32}")||!purpose.matches("[A-Za-z0-9_-]{1,64}"))return ResponseEntity.badRequest().body(Map.of("error","Invalid synthetic customer or purpose"));
    UUID cid=UUID.randomUUID();String consent="";
    try{
      HttpRequest req=HttpRequest.newBuilder(URI.create(consentBase+"/consents/customer/"+customer)).timeout(Duration.ofSeconds(8)).GET().build();
      HttpResponse<String> r=http.send(req,HttpResponse.BodyHandlers.ofString());
      if(r.statusCode()!=200){record(cid,"",customer,purpose,"DENIED","CONSENT_NOT_AVAILABLE");return ResponseEntity.status(403).body(Map.of("decision","DENIED","reason","CONSENT_NOT_AVAILABLE","correlationId",cid.toString()));}
      JsonNode data=mapper.readTree(r.body());
      if(!matching(data,purpose)){record(cid,"",customer,purpose,"DENIED","NO_ACTIVE_PURPOSE_CONSENT");return ResponseEntity.status(403).body(Map.of("decision","DENIED","reason","NO_ACTIVE_PURPOSE_CONSENT","correlationId",cid.toString()));}
      consent=consentId(data,purpose);
    }catch(Exception e){record(cid,"",customer,purpose,"DENIED","CONSENT_SERVICE_UNAVAILABLE");return ResponseEntity.status(503).body(Map.of("decision","DENIED","reason","CONSENT_SERVICE_UNAVAILABLE","correlationId",cid.toString()));}
    try{
      HttpRequest pay=HttpRequest.newBuilder(URI.create(paymentBase+"/payments")).timeout(Duration.ofSeconds(10)).header("X-Correlation-ID",cid.toString()).POST(HttpRequest.BodyPublishers.ofString("{}")).build();
      HttpResponse<String> response=http.send(pay,HttpResponse.BodyHandlers.ofString());
      String decision=response.statusCode()>=200&&response.statusCode()<300?"SUBMITTED":"FAILED";
      record(cid,consent,customer,purpose,decision,"PAYMENT_HTTP_"+response.statusCode());
      return ResponseEntity.status(response.statusCode()>=200&&response.statusCode()<300?200:502).body(Map.of("decision",decision,"correlationId",cid.toString(),"consentId",consent,"paymentHttpStatus",response.statusCode(),"note","Payment service may not persist correlation header in its own audit event"));
    }catch(Exception e){record(cid,consent,customer,purpose,"FAILED","PAYMENT_UNAVAILABLE");return ResponseEntity.status(502).body(Map.of("decision","FAILED","reason","PAYMENT_UNAVAILABLE","correlationId",cid.toString()));}
  }
  @GetMapping("/ledger") public Map<String,Object> ledger(){
    List<Map<String,Object>> rows=jdbc.queryForList("SELECT correlation_id,consent_id,customer_id,purpose,decision,reason,occurred_at,prev_hash,record_hash FROM governance_decision_ledger ORDER BY id ASC");
    String prev="GENESIS";boolean valid=true;
    for(Map<String,Object> row:rows){String time=((java.sql.Timestamp)row.get("occurred_at")).toInstant().toString();String expected=sha(prev+"|"+row.get("correlation_id")+"|"+Objects.toString(row.get("consent_id"),"")+"|"+row.get("customer_id")+"|"+row.get("purpose")+"|"+row.get("decision")+"|"+row.get("reason")+"|"+time);if(!expected.equals(row.get("record_hash"))||!prev.equals(row.get("prev_hash")))valid=false;prev=(String)row.get("record_hash");}
    return Map.of("rows",rows.size(),"hashChainValid",valid,"note","Tamper-evident demonstration only; database administrators can modify data. No WORM retention configured.","recent",rows.stream().skip(Math.max(0,rows.size()-20)).toList());
  }
  @GetMapping("/tests") public Map<String,Object> tests(){
    Long missing=jdbc.queryForObject("SELECT count(*) FROM governance_decision_ledger WHERE occurred_at IS NULL",Long.class);
    Long count=jdbc.queryForObject("SELECT count(*) FROM governance_decision_ledger",Long.class);
    Map<String,Object> result=new LinkedHashMap<>();
    result.put("workflowTimestampCompleteness",missing==0?"PASS":"FAIL");result.put("workflowLedgerRows",count);
    result.put("workflowHashChain",ledger().get("hashChainValid"));
    result.put("consentDenialRule","Configured: requires ACTIVE matching purpose; verify with negative integration test");
    result.put("historicalAuditTimestamps","Not remediated by workflow ledger");
    result.put("retentionPolicy","NOT ENFORCED; configure external immutable retention/WORM");
    return result;
  }
}
