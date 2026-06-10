package org.example.controller;

import io.micrometer.core.annotation.Timed;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.dto.PaymentRequest;
import org.example.dto.PaymentResult;
import org.example.service.PaymentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@Slf4j
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping
    @Timed(value = "payment.process", description = "Time to process a payment", histogram = true)
    public ResponseEntity<PaymentResult> process(@RequestBody PaymentRequest request) {
        log.info("Received payment request for {} {}", request.amount(), request.currency());
        return ResponseEntity.ok(paymentService.process(request));
    }
}
