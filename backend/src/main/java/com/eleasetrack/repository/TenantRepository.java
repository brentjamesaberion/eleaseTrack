package com.eleasetrack.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.eleasetrack.entity.Tenant;

public interface TenantRepository extends JpaRepository<Tenant, Long> {
}
