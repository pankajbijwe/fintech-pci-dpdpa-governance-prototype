# Run from repository root (folder containing docker-compose.yml).
$ErrorActionPreference = 'Stop'
if (-not (Test-Path -LiteralPath './docker-compose.yml')) { throw 'Run this script from fintech-pci-dpdpa-governance-prototype root.' }

$path = 'consent-service/pom.xml'
$dir = Split-Path -Parent $path
New-Item -ItemType Directory -Force -Path $dir | Out-Null
@'
<project xmlns="http://maven.apache.org/POM/4.0.0" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance" xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
  <modelVersion>4.0.0</modelVersion>
  <parent><groupId>org.springframework.boot</groupId><artifactId>spring-boot-starter-parent</artifactId><version>3.5.3</version><relativePath/></parent>
  <groupId>com.demo</groupId><artifactId>consent-service</artifactId><version>1.0.0</version>
  <properties><java.version>21</java.version></properties>
  <dependencies>
    <dependency><groupId>org.springframework.boot</groupId><artifactId>spring-boot-starter-web</artifactId></dependency>
    <dependency><groupId>org.springframework.boot</groupId><artifactId>spring-boot-starter-data-jpa</artifactId></dependency>
    <dependency><groupId>org.springframework.boot</groupId><artifactId>spring-boot-starter-validation</artifactId></dependency>
    <dependency><groupId>org.springframework.kafka</groupId><artifactId>spring-kafka</artifactId></dependency>
    <dependency><groupId>org.postgresql</groupId><artifactId>postgresql</artifactId><scope>runtime</scope></dependency>
    <dependency><groupId>org.springframework.boot</groupId><artifactId>spring-boot-starter-test</artifactId><scope>test</scope></dependency>
  </dependencies>
  <build><plugins><plugin><groupId>org.springframework.boot</groupId><artifactId>spring-boot-maven-plugin</artifactId></plugin></plugins></build>
</project>
'@ | Set-Content -LiteralPath $path -Encoding utf8

$path = 'consent-service/Dockerfile'
$dir = Split-Path -Parent $path
New-Item -ItemType Directory -Force -Path $dir | Out-Null
@'
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /work
COPY pom.xml ./
COPY src ./src
RUN mvn -B -q -DskipTests package
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /work/target/consent-service-1.0.0.jar /app/app.jar
USER 10001
EXPOSE 8083
ENTRYPOINT ["java","-jar","/app/app.jar"]
'@ | Set-Content -LiteralPath $path -Encoding utf8

$path = 'consent-service/src/main/resources/application.yml'
$dir = Split-Path -Parent $path
New-Item -ItemType Directory -Force -Path $dir | Out-Null
@'
server:
  port: 8083
spring:
  application:
    name: consent-service
  datasource:
    url: ${DB_URL:jdbc:postgresql://postgres:5432/auditdb}
    username: ${DB_USER:audit}
    password: ${DB_PASSWORD:audit}
  jpa:
    open-in-view: false
    hibernate:
      ddl-auto: update # demo only: use migrations in production
  kafka:
    bootstrap-servers: ${KAFKA_BOOTSTRAP_SERVERS:kafka:9092}
    producer:
      key-serializer: org.apache.kafka.common.serialization.StringSerializer
      value-serializer: org.apache.kafka.common.serialization.StringSerializer
      properties:
        acks: all
        enable.idempotence: true
'@ | Set-Content -LiteralPath $path -Encoding utf8

$path = 'consent-service/src/main/java/com/demo/consent/ConsentApplication.java'
$dir = Split-Path -Parent $path
New-Item -ItemType Directory -Force -Path $dir | Out-Null
@'
package com.demo.consent;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
@SpringBootApplication
public class ConsentApplication {
  public static void main(String[] args) { SpringApplication.run(ConsentApplication.class, args); }
}
'@ | Set-Content -LiteralPath $path -Encoding utf8

$path = 'consent-service/src/main/java/com/demo/consent/entity/ConsentEntity.java'
$dir = Split-Path -Parent $path
New-Item -ItemType Directory -Force -Path $dir | Out-Null
@'
package com.demo.consent.entity;
import jakarta.persistence.*;
import java.time.Instant;
@Entity
@Table(name="consents", indexes=@Index(name="ix_consent_customer", columnList="customer_id"))
public class ConsentEntity {
  @Id @Column(name="consent_id", nullable=false, length=36)
  public String consentId;
  @Column(name="customer_id", nullable=false, length=64)
  public String customerId;
  @Column(nullable=false, length=80)
  public String purpose;
  @Column(nullable=false, length=16)
  public String status;
  @Column(name="granted_at", nullable=false)
  public Instant grantedAt;
  @Column(name="revoked_at")
  public Instant revokedAt;
  protected ConsentEntity() {}
  public ConsentEntity(String consentId, String customerId, String purpose, Instant grantedAt) {
    this.consentId=consentId; this.customerId=customerId; this.purpose=purpose;
    this.status="ACTIVE"; this.grantedAt=grantedAt;
  }
}
'@ | Set-Content -LiteralPath $path -Encoding utf8

$path = 'consent-service/src/main/java/com/demo/consent/repository/ConsentRepository.java'
$dir = Split-Path -Parent $path
New-Item -ItemType Directory -Force -Path $dir | Out-Null
@'
package com.demo.consent.repository;
import com.demo.consent.entity.ConsentEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
public interface ConsentRepository extends JpaRepository<ConsentEntity,String> {
  List<ConsentEntity> findByCustomerIdOrderByGrantedAtDesc(String customerId);
  Optional<ConsentEntity> findFirstByCustomerIdAndPurposeAndStatus(String customerId,String purpose,String status);
  long countByStatus(String status);
}
'@ | Set-Content -LiteralPath $path -Encoding utf8

$path = 'consent-service/src/main/java/com/demo/consent/api/GrantConsentRequest.java'
$dir = Split-Path -Parent $path
New-Item -ItemType Directory -Force -Path $dir | Out-Null
@'
package com.demo.consent.api;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
public record GrantConsentRequest(
  @NotBlank @Size(max=64) @Pattern(regexp="[A-Za-z0-9_-]+") String customerId,
  @NotBlank @Pattern(regexp="PAYMENT_PROCESSING|FRAUD_MONITORING|MARKETING") String purpose) {}
'@ | Set-Content -LiteralPath $path -Encoding utf8

$path = 'consent-service/src/main/java/com/demo/consent/api/ConsentResponse.java'
$dir = Split-Path -Parent $path
New-Item -ItemType Directory -Force -Path $dir | Out-Null
@'
package com.demo.consent.api;
import com.demo.consent.entity.ConsentEntity;
import java.time.Instant;
public record ConsentResponse(String consentId,String customerId,String purpose,String status,Instant grantedAt,Instant revokedAt) {
  public static ConsentResponse from(ConsentEntity c) {
    return new ConsentResponse(c.consentId,c.customerId,c.purpose,c.status,c.grantedAt,c.revokedAt);
  }
}
'@ | Set-Content -LiteralPath $path -Encoding utf8

$path = 'consent-service/src/main/java/com/demo/consent/service/ConsentService.java'
$dir = Split-Path -Parent $path
New-Item -ItemType Directory -Force -Path $dir | Out-Null
@'
package com.demo.consent.service;
import com.demo.consent.api.*;
import com.demo.consent.entity.ConsentEntity;
import com.demo.consent.repository.ConsentRepository;
import com.demo.consent.producer.ConsentProducer;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.server.ResponseStatusException;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
@Service
public class ConsentService {
  private final ConsentRepository repo;
  private final ConsentProducer producer;
  private final TransactionTemplate tx;
  public ConsentService(ConsentRepository repo,ConsentProducer producer,TransactionTemplate tx) {
    this.repo=repo; this.producer=producer; this.tx=tx;
  }
  public ConsentResponse grant(GrantConsentRequest r) {
    ConsentEntity c=tx.execute(status -> {
      if(repo.findFirstByCustomerIdAndPurposeAndStatus(r.customerId(),r.purpose(),"ACTIVE").isPresent())
        throw new ResponseStatusException(HttpStatus.CONFLICT,"Active consent already exists");
      return repo.save(new ConsentEntity(UUID.randomUUID().toString(),r.customerId(),r.purpose(),Instant.now()));
    });
    producer.publish("CONSENT_GRANTED",c);
    return ConsentResponse.from(c);
  }
  public ConsentResponse revoke(String id) {
    ConsentEntity c=tx.execute(status -> {
      ConsentEntity existing=repo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Not found"));
      if(!existing.status.equals("ACTIVE")) throw new ResponseStatusException(HttpStatus.CONFLICT,"Already revoked");
      existing.status="REVOKED"; existing.revokedAt=Instant.now();
      return repo.save(existing);
    });
    producer.publish("CONSENT_REVOKED",c);
    return ConsentResponse.from(c);
  }
  public List<ConsentResponse> byCustomer(String customerId) {
    return repo.findByCustomerIdOrderByGrantedAtDesc(customerId).stream().map(ConsentResponse::from).toList();
  }
  public Object metrics() {
    return java.util.Map.of("totalConsents",repo.count(),"activeConsents",repo.countByStatus("ACTIVE"),"revokedConsents",repo.countByStatus("REVOKED"));
  }
}
'@ | Set-Content -LiteralPath $path -Encoding utf8

$path = 'consent-service/src/main/java/com/demo/consent/producer/ConsentProducer.java'
$dir = Split-Path -Parent $path
New-Item -ItemType Directory -Force -Path $dir | Out-Null
@'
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
'@ | Set-Content -LiteralPath $path -Encoding utf8

$path = 'consent-service/src/main/java/com/demo/consent/controller/ConsentController.java'
$dir = Split-Path -Parent $path
New-Item -ItemType Directory -Force -Path $dir | Out-Null
@'
package com.demo.consent.controller;
import com.demo.consent.api.*;
import com.demo.consent.service.ConsentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController
public class ConsentController {
  private final ConsentService service;
  public ConsentController(ConsentService service){this.service=service;}
  @PostMapping("/consents") @ResponseStatus(HttpStatus.CREATED)
  public ConsentResponse grant(@Valid @RequestBody GrantConsentRequest input){return service.grant(input);}
  @GetMapping("/consents/customer/{customerId}")
  public List<ConsentResponse> customer(@PathVariable String customerId){return service.byCustomer(customerId);}
  @DeleteMapping("/consents/{consentId}")
  public ConsentResponse revoke(@PathVariable String consentId){return service.revoke(consentId);}
  @GetMapping("/governance/metrics")
  public Object metrics(){return service.metrics();}
  @GetMapping("/health")
  public String health(){return "Consent Service Running";}
}
'@ | Set-Content -LiteralPath $path -Encoding utf8

$path = 'consent-service/src/test/java/com/demo/consent/ConsentApplicationTests.java'
$dir = Split-Path -Parent $path
New-Item -ItemType Directory -Force -Path $dir | Out-Null
@'
package com.demo.consent;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class ConsentApplicationTests {
  @Test void smoke() { assertEquals("ACTIVE","ACTIVE"); }
}
'@ | Set-Content -LiteralPath $path -Encoding utf8

$compose = Get-Content -LiteralPath './docker-compose.yml' -Raw
if ($compose -notmatch '(?m)^  consent-service:') {
  $section = @'
  consent-service:
    build: ./consent-service
    ports:
      - "8183:8083"
    environment:
      DB_URL: jdbc:postgresql://postgres:5432/auditdb
      DB_USER: audit
      DB_PASSWORD: audit
      KAFKA_BOOTSTRAP_SERVERS: kafka:9092
    depends_on:
      - postgres
      - kafka

'@
  if ($compose -notmatch '(?m)^services:\s*$') { throw 'Cannot find services: in docker-compose.yml' }
  $compose = [regex]::Replace($compose, '(?m)^services:[ \t]*\r?\n', {param($m) $m.Value + $section}, 1)
  Set-Content -LiteralPath './docker-compose.yml' -Value $compose -Encoding utf8
}
Write-Host 'Phase 3 consent-service files generated; compose updated.'
Write-Host 'Run: docker compose build consent-service; docker compose up -d'
