package com.eleasetrack.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.eleasetrack.entity.Billing;
import com.eleasetrack.entity.Contract;
import com.eleasetrack.entity.Payment;
import com.eleasetrack.entity.Tenant;
import com.eleasetrack.repository.ContractRepository;
import com.eleasetrack.repository.PaymentRepository;
import com.eleasetrack.repository.TenantRepository;

/** The rules about rent payments. */
@Service
public class PaymentService {

    private final PaymentRepository payments;
    private final ContractRepository contracts;
    private final TenantRepository tenants;
    private final BillingService billingService;

    public PaymentService(PaymentRepository payments, ContractRepository contracts, TenantRepository tenants,
            BillingService billingService) {
        this.payments = payments;
        this.contracts = contracts;
        this.tenants = tenants;
        this.billingService = billingService;
    }

    /** All payments newest first, or only one tenant's if tenantId is given. */
    public List<Payment> getPayments(Long tenantId) {
        if (tenantId != null) {
            return payments.findByTenantIdOrderBySubmittedAtDesc(tenantId);
        }
        return payments.findAllByOrderBySubmittedAtDesc();
    }

    public Payment getPayment(Long id) {
        return payments.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Payment not found"));
    }

    /** A tenant sends a payment for one of their bills. All checks first, then save. */
    public Payment addPayment(Payment payment) {
        Billing bill = billingService.getBill(payment.billingId);
        Contract contract = contracts.findById(bill.contractId).orElseThrow();
        if (!contract.tenantId.equals(payment.tenantId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "That bill belongs to someone else");
        }
        if (payment.amount == null || payment.amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Enter the amount you sent");
        }
        if (!Set.of("GCASH", "CASH", "BANK").contains(payment.method)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose a payment method");
        }
        // Rule: GCash and bank need a reference number AND a screenshot. Cash needs neither.
        if (!payment.method.equals("CASH")) {
            if (payment.referenceNumber == null || payment.referenceNumber.isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Enter the reference number");
            }
            if (!payment.getHasProof()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Attach a screenshot of the payment");
            }
        }

        Tenant tenant = tenants.findById(contract.tenantId).orElseThrow();
        payment.tenantName = tenant.fullName;
        payment.propertyCode = contract.propertyCode;
        payment.period = bill.period;
        payment.status = "PENDING"; // rule: always pending, only the landlord can approve
        payment.submittedAt = LocalDateTime.now();
        payment.decidedAt = null;
        return payments.save(payment);
    }

    /**
     * The landlord approves or rejects. newStatus is "APPROVED" or "REJECTED".
     * Rule: a payment can only be decided ONCE. Deciding it again gives a 409 error.
     */
    public Payment decide(Long id, String newStatus) {
        Payment payment = getPayment(id);
        if (!payment.status.equals("PENDING")) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "This payment was already " + payment.status.toLowerCase());
        }
        payment.status = newStatus;
        payment.decidedAt = LocalDateTime.now();
        return payments.save(payment); // save() on an existing id = UPDATE
    }
}
