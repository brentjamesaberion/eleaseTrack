package com.eleasetrack.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.eleasetrack.entity.Contract;

public interface ContractRepository extends JpaRepository<Contract, Long> {

    // SELECT * FROM contract WHERE status = ?
    List<Contract> findByStatus(String status);

    // The tenant's newest contract (LIMIT 1)
    Optional<Contract> findFirstByTenantIdOrderByStartDateDesc(Long tenantId);
}
