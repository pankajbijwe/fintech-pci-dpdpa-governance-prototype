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
