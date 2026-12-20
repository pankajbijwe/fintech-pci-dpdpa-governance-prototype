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
