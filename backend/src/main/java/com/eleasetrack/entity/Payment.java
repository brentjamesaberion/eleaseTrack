package com.eleasetrack.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;

/**
 * A tenant saying "I paid this much for this bill". A bill can have several payments
 * (P 10,000 now, P 5,000 later).
 */
@Entity
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    public Long billingId; // which month's bill this pays

    // Copied when the payment is sent, so the Payments list can show them without more requests.
    public Long tenantId;
    public String tenantName;
    public String propertyCode;
    public String period; // "2026-11", the bill's month

    public BigDecimal amount;
    public String method;          // "GCASH", "CASH" or "BANK"
    public String referenceNumber; // required for GCASH and BANK

    public String status; // "PENDING" -> landlord decides -> "APPROVED" or "REJECTED" (only once)

    public LocalDateTime submittedAt;
    public LocalDateTime decidedAt; // when it was approved/rejected

    /**
     * The screenshot, saved as text: "data:image/png;base64,iVBORw0KG..."
     * (the browser turns the picture into this text before sending it).
     *
     * WRITE_ONLY = the frontend may SEND it, but it is left out of the JSON we send BACK,
     * because pictures are big. The picture is loaded on its own from /api/payments/{id}/proof.
     */
    @Lob
    @Column(columnDefinition = "LONGTEXT")
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    public String proofImage;

    /** Adds "hasProof": true/false to the JSON, so the page knows if there's a picture to show. */
    public boolean getHasProof() {
        return proofImage != null && !proofImage.isEmpty();
    }
}
