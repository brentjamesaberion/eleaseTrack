package com.eleasetrack.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.eleasetrack.entity.Payment;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    // SELECT * FROM payment ORDER BY submitted_at DESC   (newest first)
    List<Payment> findAllByOrderBySubmittedAtDesc();

    // SELECT * FROM payment WHERE tenant_id = ? ORDER BY submitted_at DESC
    List<Payment> findByTenantIdOrderBySubmittedAtDesc(Long tenantId);

    // SELECT * FROM payment WHERE billing_id = ? AND status = ?
    List<Payment> findByBillingIdAndStatus(Long billingId, String status);
}
