package com.demo.governance;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;

@RestController
@RequestMapping("/api/demo")
public class InteractiveDemoController {
    @Value("${demo.payment.url:http://payment-service:8081}") private String paymentBase;
    @Value("${demo.consent.url:http://consent-service:8083}") private String consentBase;
    private final HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(4)).build();
    private ResponseEntity<String> forward(String method, String url, String json) {
        try {
            HttpRequest.Builder b = HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(12))
                .header("Accept", "application/json");
            if ("POST".equals(method)) b.header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json == null ? "{}" : json));
            else if ("DELETE".equals(method)) b.DELETE();
            else b.GET();
            HttpResponse<String> r=client.send(b.build(),HttpResponse.BodyHandlers.ofString());
            String contentType=r.headers().firstValue("content-type").orElse("text/plain");
            MediaType type=contentType.contains("json")?MediaType.APPLICATION_JSON:MediaType.TEXT_PLAIN;
            return ResponseEntity.status(r.statusCode()).contentType(type).body(r.body());
        } catch(Exception e) {
            return ResponseEntity.status(502).contentType(MediaType.APPLICATION_JSON)
                .body("{\"error\":\"Downstream service unavailable\"}");
        }
    }
    @PostMapping("/payment") public ResponseEntity<String> payment(){return forward("POST",paymentBase+"/payments","{}");}
    @PostMapping("/consents") public ResponseEntity<String> grant(@RequestBody Map<String,String> body){
        String customer=body.getOrDefault("customerId", "");
        String purpose=body.getOrDefault("purpose", "");
        if(!customer.matches("[A-Za-z0-9_-]{1,32}") || !purpose.matches("[A-Za-z0-9_-]{1,64}"))
            return ResponseEntity.badRequest().body("Invalid demo consent fields");
        String json="{\"customerId\":\""+customer+"\",\"purpose\":\""+purpose+"\"}";
        return forward("POST",consentBase+"/consents",json);
    }
    @GetMapping("/consents/{customer}") public ResponseEntity<String> lookup(@PathVariable String customer){
        if(!customer.matches("[A-Za-z0-9_-]{1,32}"))return ResponseEntity.badRequest().body("Invalid customer");
        return forward("GET",consentBase+"/consents/customer/"+customer,null);
    }
    @DeleteMapping("/consents/{id}") public ResponseEntity<String> revoke(@PathVariable String id){
        if(!id.matches("[A-Za-z0-9_-]{1,64}"))return ResponseEntity.badRequest().body("Invalid ID");
        return forward("DELETE",consentBase+"/consents/"+id,null);
    }
}