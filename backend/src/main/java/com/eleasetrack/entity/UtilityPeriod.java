package com.eleasetrack.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.persistence.UniqueConstraint;

/**
 * "Did the tenant pay this utility bill this month?" One row per meter per month.
 *
 * The tenant pays the water company / Visayan Electric DIRECTLY. The landlord never gets
 * this money, so this is only a reminder record: it is never a Payment and never changes
 * the rent balance.
 */
@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = { "utility_account_id", "period" }))
public class UtilityPeriod {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    public Long utilityAccountId;
    public Long contractId;

    // Copied from the account and tenant so the board needs only one request.
    public Long tenantId;
    public String tenantName;
    public String propertyCode;
    public String utilityType; // "WATER" or "ELECTRIC"
    public String provider;

    public String period; // "2026-11"
    public LocalDate dueDate;
    public BigDecimal amount; // what the tenant says they paid (optional)

    public String status; // "UNCONFIRMED" until the tenant confirms, then "CONFIRMED"
    public LocalDateTime confirmedAt;
    public LocalDateTime lastRemindedAt; // when the landlord last copied a reminder

    /** The receipt / screenshot as a data URL, like Payment.proofImage. Optional. */
    @Lob
    @Column(columnDefinition = "LONGTEXT")
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    public String proofImage;

    public boolean getHasProof() {
        return proofImage != null && !proofImage.isEmpty();
    }

    // Not a column: filled in by UtilityService. 0 when confirmed or not due yet.
    @Transient
    public long daysPastDue;
}
