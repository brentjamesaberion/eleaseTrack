package com.eleasetrack.service;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * The answer RentStatusService gives for one tenant. Not saved anywhere: it is calculated
 * fresh every time. Sent to the browser as {"status":"OVERDUE", "balance":5000, "dueDate":"2026-11-05"}.
 */
public class RentInfo {
    public String status;      // "PAID", "DUE_SOON" or "OVERDUE"
    public BigDecimal balance; // everything still owed, all months added up
    public LocalDate dueDate;  // oldest unpaid bill's due date, or next month's if paid up
}
