package com.eleasetrack.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Transient;

import com.eleasetrack.service.RentInfo;

/**
 * One row in the "tenant" table: only the PERSON. Their rent, property and dates are on the
 * Contract.
 */
@Entity
public class Tenant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    public String fullName;
    public String phone;

    // "ACTIVE", or "MOVED_OUT" when they leave. We never delete a tenant, so their
    // payment history stays.
    public String status;

    // ---- Extra info for the screens ----
    // @Transient = NOT a column in the database. TenantService fills these in before the
    // tenant is sent to the browser, so one request gives the page everything it needs.
    @Transient
    public Contract contract; // their latest contract (property, rent, dates)
    @Transient
    public RentInfo rent;     // Paid / Due soon / Overdue, balance, due date (null if moved out)
    @Transient
    public String username;   // their login, or null
}
