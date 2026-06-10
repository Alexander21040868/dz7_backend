package org.example.service;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.Tracer;
import io.opentelemetry.context.Scope;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.dto.PaymentRequest;
import org.example.dto.PaymentResult;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {

    private static final BigDecimal AUTO_APPROVE_LIMIT = new BigDecimal("1000");

    private final Tracer tracer;
    private final MeterRegistry meterRegistry;

    public PaymentResult process(PaymentRequest request) {
        Span span = tracer.spanBuilder("PaymentService.process").startSpan();
        try (Scope ignored = span.makeCurrent()) {
            BigDecimal amount = request.amount();
            String tier = request.customerTier();
            span.setAttribute("payment.amount", amount.doubleValue());
            span.setAttribute("payment.currency", request.currency());
            span.setAttribute("payment.tier", tier);

            if (amount.signum() <= 0) {
                log.warn("Payment rejected: amount {} {} is not positive", amount, request.currency());
                span.addEvent("payment.rejected.invalid_amount");
                span.setAttribute("payment.decision", "rejected");
                recordDecision("rejected", "invalid_amount");
                return new PaymentResult("REJECTED", "invalid_amount", "Amount must be positive");
            } else if (amount.compareTo(AUTO_APPROVE_LIMIT) <= 0) {
                log.info("Payment auto-approved: amount {} {} is within the auto-approve limit", amount, request.currency());
                span.addEvent("payment.approved.auto");
                span.setAttribute("payment.decision", "approved");
                recordDecision("approved", "auto");
                return new PaymentResult("APPROVED", "auto", "Approved automatically");
            } else if ("PREMIUM".equalsIgnoreCase(tier)) {
                log.info("Payment approved: large amount {} {} for premium customer", amount, request.currency());
                span.addEvent("payment.approved.premium");
                span.setAttribute("payment.decision", "approved");
                recordDecision("approved", "premium");
                return new PaymentResult("APPROVED", "premium", "Approved for premium customer");
            } else {
                log.info("Payment sent to manual review: amount {} {} for tier {}", amount, request.currency(), tier);
                span.addEvent("payment.manual_review");
                span.setAttribute("payment.decision", "review");
                recordDecision("review", "manual");
                return new PaymentResult("REVIEW", "manual", "Sent to manual review");
            }
        } finally {
            span.end();
        }
    }

    private void recordDecision(String decision, String reason) {
        Counter.builder("payment_decisions_total")
                .description("Number of payment decisions made by the business rules")
                .tag("decision", decision)
                .tag("reason", reason)
                .register(meterRegistry)
                .increment();
    }
}
