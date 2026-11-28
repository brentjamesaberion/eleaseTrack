package com.eleasetrack.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/**
 * A water or electric meter that belongs to a property.
 * Each property has one water meter and one electric meter. C2-C3 is one property, so its
 * two spaces share one of each.
 */
@Entity
public class UtilityAccount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    public Long propertyId;
    public String propertyCode;  // copied from the property
    public String utilityType;   // "WATER" or "ELECTRIC"
    public String provider;      // e.g. "Visayan Electric"
    public String accountNumber; // optional
    public Integer dueDay;       // the supplier's due day each month
}
