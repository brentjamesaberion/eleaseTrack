package com.eleasetrack.entity;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/** The agreement between a tenant and a property: how much rent, which day it's due, from when. */
@Entity
public class Contract {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    public Long tenantId;
    public Long propertyId;
    public String propertyCode; // copied from the property so screens can show it easily

    public BigDecimal monthlyRent;
    public Integer dueDay;        // rent is due on this day every month (= the move-in day)
    public LocalDate startDate;   // move-in date
    public LocalDate endDate;     // the day the tenant moved out (empty while they still live there)
    public BigDecimal depositAmount;
    public BigDecimal advanceAmount; // each whole month of advance pays for one of the first months

    public String status; // "ACTIVE" or "ENDED"
}
