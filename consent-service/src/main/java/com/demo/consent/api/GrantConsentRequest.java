package com.demo.consent.api;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
public record GrantConsentRequest(
  @NotBlank @Size(max=64) @Pattern(regexp="[A-Za-z0-9_-]+") String customerId,
  @NotBlank @Pattern(regexp="PAYMENT_PROCESSING|FRAUD_MONITORING|MARKETING") String purpose) {}
