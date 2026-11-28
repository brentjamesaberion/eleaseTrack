package com.eleasetrack.entity;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/**
 * One rentable property, e.g. "A1" (apartment) or "C2-C3" (two commercial spaces rented together).
 *
 * @Entity tells JPA "save objects of this class in a table". Each field becomes a column.
 * Fields are public to keep things short (no getters/setters needed).
 */
@Entity
public class Property {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // the database picks the id (1, 2, 3...)
    public Long id;

    @Column(unique = true)
    public String propertyCode;    // "C1", "C2-C3", "A1" ...
    public String description; // optional
    public String propertyType;    // "COMMERCIAL" or "APARTMENT"

    // Usual rent for this property. Only a suggestion: the rent actually charged is on the contract.
    public BigDecimal defaultRent; // money is BigDecimal, never double (double has rounding errors)

    public String status; // "VACANT" or "OCCUPIED"

    // Who rents it now (empty when VACANT). Copied here so the Properties page needs only one request.
    public Long tenantId;
    public String tenantName;
}
