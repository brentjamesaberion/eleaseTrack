package com.eleasetrack.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import com.eleasetrack.entity.Billing;
import com.eleasetrack.entity.Contract;

/**
 * THE rent rule. This is the only place Paid / Due soon / Overdue is decided, so the
 * Dashboard, Tenant list, Tenant details and Tenant home can never disagree.
 * The status is never saved: it is calculated fresh from the bills every time.
 *
 * Rules (confirmed with the client):
 *   PAID      = every bill so far is fully paid (by approved payments or by the advance)
 *   OVERDUE   = ANY bill is unpaid and its due date has passed (not just this month's)
 *   DUE_SOON  = something is unpaid, but nothing is past its due date yet
 *
 * "static" = you call it without creating an object: RentStatusService.summarize(...).
 * It only looks at what you give it (no database), so it is easy to test by hand.
 */
public final class RentStatusService {

    /**
     * contract = the tenant's contract
     * bills    = its bills, OLDEST FIRST, with balance filled in (BillingService does that)
     * today    = today's date
     */
    public static RentInfo summarize(Contract contract, List<Billing> bills, LocalDate today) {
        BigDecimal totalOwed = BigDecimal.ZERO;
        LocalDate oldestUnpaidDue = null;
        boolean anythingLate = false;

        for (Billing bill : bills) {
            if (bill.balance.compareTo(BigDecimal.ZERO) > 0) { // this bill is not fully paid
                totalOwed = totalOwed.add(bill.balance);
                if (oldestUnpaidDue == null) {
                    oldestUnpaidDue = bill.dueDate;
                }
                if (bill.dueDate.isBefore(today)) {
                    anythingLate = true;
                }
            }
        }

        RentInfo info = new RentInfo();
        info.balance = totalOwed;

        if (totalOwed.compareTo(BigDecimal.ZERO) == 0) {
            info.status = "PAID";
            // Paid up: show when the NEXT bill will be due.
            YearMonth next = YearMonth.from(contract.startDate); // no bills yet (moves in later): the move-in month
            if (!bills.isEmpty()) {
                Billing lastBill = bills.get(bills.size() - 1);
                next = YearMonth.parse(lastBill.period).plusMonths(1); // the month after the last bill
            }
            info.dueDate = dueDateIn(next, contract.dueDay);
        } else if (anythingLate) {
            info.status = "OVERDUE";
            info.dueDate = oldestUnpaidDue;
        } else {
            info.status = "DUE_SOON";
            info.dueDate = oldestUnpaidDue;
        }
        return info;
    }

    /** dueDateIn(2026-02, 31) -> 2026-02-28 (months without that day use their last day) */
    public static LocalDate dueDateIn(YearMonth month, int dueDay) {
        return month.atDay(Math.min(dueDay, month.lengthOfMonth()));
    }
}
