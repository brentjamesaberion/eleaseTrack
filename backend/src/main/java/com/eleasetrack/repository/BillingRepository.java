package com.eleasetrack.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.eleasetrack.entity.Billing;

public interface BillingRepository extends JpaRepository<Billing, Long> {

    // SELECT * FROM billing WHERE contract_id = ? ORDER BY period   (oldest month first)
    List<Billing> findByContractIdOrderByPeriod(Long contractId);

    boolean existsByContractIdAndPeriod(Long contractId, String period);
}
