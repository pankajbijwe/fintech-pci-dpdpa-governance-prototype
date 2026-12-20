package com.demo.consent.api;
import com.demo.consent.entity.ConsentEntity;
import java.time.Instant;
public record ConsentResponse(String consentId,String customerId,String purpose,String status,Instant grantedAt,Instant revokedAt) {
  public static ConsentResponse from(ConsentEntity c) {
    return new ConsentResponse(c.consentId,c.customerId,c.purpose,c.status,c.grantedAt,c.revokedAt);
  }
}
