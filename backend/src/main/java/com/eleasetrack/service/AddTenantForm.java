package com.eleasetrack.service;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * What the Add tenant form sends. One form creates up to 3 rows (tenant, contract, user),
 * so it gets its own small class instead of being one entity.
 */
public class AddTenantForm {
    // the person
    public String fullName;
    public String phone;

    // the contract
    public Long propertyId;
    public BigDecimal monthlyRent;
    public LocalDate startDate;
    public LocalDate endDate; // optional
    public BigDecimal depositAmount;
    public BigDecimal advanceAmount;

    // the login (optional)
    public String username;
    public String password;
}
