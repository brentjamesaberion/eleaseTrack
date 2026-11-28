package com.eleasetrack.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.eleasetrack.entity.Payment;
import com.eleasetrack.service.PaymentService;

@RestController
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    /**
     * GET /api/payments              -> every payment, newest first
     * GET /api/payments?tenantId=3   -> only tenant 3's payments
     */
    @GetMapping("/api/payments")
    public List<Payment> getPayments(@RequestParam(required = false) Long tenantId) {
        return paymentService.getPayments(tenantId);
    }

    /** GET /api/payments/7 -> one payment */
    @GetMapping("/api/payments/{id}")
    public Payment getPayment(@PathVariable Long id) {
        return paymentService.getPayment(id);
    }

    /**
     * POST /api/payments  (the tenant's Send payment form)
     * body: {"tenantId":1, "billingId":12, "amount":15000, "method":"GCASH",
     *        "referenceNumber":"123", "proofImage":"data:image/png;base64,..."}
     */
    @PostMapping("/api/payments")
    public Payment addPayment(@RequestBody Payment payment) {
        return paymentService.addPayment(payment);
    }

    /** PUT /api/payments/7/approve -> the payment, now APPROVED (409 if already decided) */
    @PutMapping("/api/payments/{id}/approve")
    public Payment approve(@PathVariable Long id) {
        return paymentService.decide(id, "APPROVED");
    }

    /** PUT /api/payments/7/reject -> the payment, now REJECTED (409 if already decided) */
    @PutMapping("/api/payments/{id}/reject")
    public Payment reject(@PathVariable Long id) {
        return paymentService.decide(id, "REJECTED");
    }

    /** GET /api/payments/7/proof -> the screenshot as a real image */
    @GetMapping("/api/payments/{id}/proof")
    public ResponseEntity<byte[]> getProof(@PathVariable Long id) {
        return ProofImage.toResponse(paymentService.getPayment(id).proofImage);
    }
}
