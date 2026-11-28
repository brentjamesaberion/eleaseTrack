package com.eleasetrack.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.eleasetrack.entity.UtilityAccount;

public interface UtilityAccountRepository extends JpaRepository<UtilityAccount, Long> {

    List<UtilityAccount> findByPropertyId(Long propertyId);
}
