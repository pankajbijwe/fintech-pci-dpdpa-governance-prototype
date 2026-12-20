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
