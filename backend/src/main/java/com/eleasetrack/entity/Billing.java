package com.eleasetrack.entity;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.persistence.UniqueConstraint;

/**
 * One month's rent bill for one contract, e.g. "contract 3, 2026-11, P 15,000, due Nov 5".
 * BillingService creates these automatically (see createMissingBills).
 *
 * The unique constraint means the database refuses a second bill for the same contract
 * and month, so a month can never be billed twice.
 */
@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = { "contract_id", "period" }))
public class Billing {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    public Long contractId;
    public String period; // "2026-11"
    public BigDecimal amountDue;
    public LocalDate dueDate;
    public boolean coveredByAdvance; // true = already paid by the advance given at move-in

    // Not columns: BillingService adds them up from the APPROVED payments.
    @Transient
    public BigDecimal paidAmount;
    @Transient
    public BigDecimal balance; // what is still owed on this bill
}
