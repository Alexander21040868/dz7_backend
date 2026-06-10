package org.example.dto;

import java.math.BigDecimal;

public record PaymentRequest(BigDecimal amount, String currency, String customerTier) {
}
