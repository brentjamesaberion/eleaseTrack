package com.eleasetrack.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import org.springframework.stereotype.Service;

import com.eleasetrack.entity.Billing;
import com.eleasetrack.entity.Contract;
import com.eleasetrack.entity.Payment;
import com.eleasetrack.repository.BillingRepository;
import com.eleasetrack.repository.ContractRepository;
import com.eleasetrack.repository.PaymentRepository;

/**
 * Monthly rent bills.
 *
 * How bills are made: "generate on read". Nobody has to press a button at the start of the
 * month. Whenever a contract's bills are read, any missing month (from move-in up to this
 * month) is created first. Running it twice changes nothing, because existing months are
 * skipped (and the database's unique rule refuses duplicates anyway).
 */
@Service
public class BillingService {

    private final BillingRepository billings;
    private final ContractRepository contracts;
    private final PaymentRepository payments;

    public BillingService(BillingRepository billings, ContractRepository contracts, PaymentRepository payments) {
        this.billings = billings;
        this.contracts = contracts;
        this.payments = payments;
    }

    /** One contract's bills, oldest first, with paidAmount and balance filled in. */
    public List<Billing> getBills(Contract contract) {
        createMissingBills(contract);

        List<Billing> bills = billings.findByContractIdOrderByPeriod(contract.id);
        List<Payment> approved = payments.findByTenantIdAndStatus(contract.tenantId, "APPROVED");

        for (Billing bill : bills) {
            // Add up the approved payments for this bill. Pending/rejected ones don't count.
            BigDecimal paid = BigDecimal.ZERO;
            for (Payment p : approved) {
                if (p.billingId.equals(bill.id)) {
                    paid = paid.add(p.amount);
                }
            }
            bill.paidAmount = paid;

            if (bill.coveredByAdvance) {
                bill.balance = BigDecimal.ZERO;
            } else {
                bill.balance = bill.amountDue.subtract(paid).max(BigDecimal.ZERO); // never below 0
            }
        }
        return bills;
    }

    /** The bills of a tenant's newest contract (empty list if they have none). */
    public List<Billing> getBillsForTenant(Long tenantId) {
        Contract contract = contracts.findFirstByTenantIdOrderByStartDateDesc(tenantId).orElse(null);
        if (contract == null) {
            return List.of();
        }
        return getBills(contract);
    }

    /** When a tenant moves out (TenantService calls this), their rent bills and payments are deleted. */
    public void deleteBillsAndPayments(Contract contract) {
        billings.deleteAll(billings.findByContractIdOrderByPeriod(contract.id));
        payments.deleteAll(payments.findByTenantIdOrderBySubmittedAtDesc(contract.tenantId));
    }

    public Billing getBill(Long id) {
        return billings.findById(id).orElse(null); // the bill, or null if there is none
    }

    /** Creates any missing monthly bill for this contract, from the move-in month up to this month. */
    public void createMissingBills(Contract contract) {
        if (!contract.status.equals("ACTIVE")) {
            return; // an ended contract gets no new bills
        }

        // How many whole months the advance pays for. P 30,000 advance / P 15,000 rent = 2 months.
        int advanceMonths = contract.advanceAmount.divide(contract.monthlyRent, 0, RoundingMode.DOWN).intValue();

        YearMonth month = YearMonth.from(contract.startDate);
        YearMonth thisMonth = YearMonth.from(LocalDate.now());
        int monthNumber = 0; // 0 = the move-in month, 1 = the month after...

        while (!month.isAfter(thisMonth)) {
            if (!billings.existsByContractIdAndPeriod(contract.id, month.toString())) {
                Billing bill = new Billing();
                bill.contractId = contract.id;
                bill.period = month.toString(); // "2026-11"
                bill.amountDue = contract.monthlyRent;
                bill.dueDate = RentStatusService.dueDateIn(month, contract.dueDay);
                bill.coveredByAdvance = monthNumber < advanceMonths;
                billings.save(bill);
            }
            month = month.plusMonths(1);
            monthNumber++;
        }
    }
}
