package com.eleasetrack.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.eleasetrack.entity.UtilityPeriod;

public interface UtilityPeriodRepository extends JpaRepository<UtilityPeriod, Long> {

    boolean existsByUtilityAccountIdAndPeriod(Long utilityAccountId, String period);

    // Newest due date first
    List<UtilityPeriod> findAllByOrderByDueDateDesc();

    List<UtilityPeriod> findByTenantIdOrderByDueDateDesc(Long tenantId);
}
