package com.eleasetrack.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.eleasetrack.entity.Contract;
import com.eleasetrack.entity.Tenant;
import com.eleasetrack.entity.UtilityAccount;
import com.eleasetrack.entity.UtilityPeriod;
import com.eleasetrack.repository.ContractRepository;
import com.eleasetrack.repository.TenantRepository;
import com.eleasetrack.repository.UtilityAccountRepository;
import com.eleasetrack.repository.UtilityPeriodRepository;

/**
 * Utility REMINDERS (water and electricity).
 *
 * Tenants pay the supplier themselves. The landlord collects nothing; he only wants to know
 * who hasn't paid BEFORE the disconnection notice arrives. So this service never creates a
 * Payment and never touches the rent balance. It only tracks "confirmed" or "not confirmed".
 */
@Service
public class UtilityService {

    private final UtilityPeriodRepository periods;
    private final UtilityAccountRepository accounts;
    private final ContractRepository contracts;
    private final TenantRepository tenants;

    public UtilityService(UtilityPeriodRepository periods, UtilityAccountRepository accounts,
            ContractRepository contracts, TenantRepository tenants) {
        this.periods = periods;
        this.accounts = accounts;
        this.contracts = contracts;
        this.tenants = tenants;
    }

    /** All utility rows (newest first), or one tenant's. This month's rows are created first if missing. */
    public List<UtilityPeriod> getPeriods(Long tenantId) {
        createMissingPeriods(YearMonth.from(LocalDate.now()));

        List<UtilityPeriod> list = tenantId != null
                ? periods.findByTenantIdOrderByDueDateDesc(tenantId)
                : periods.findAllByOrderByDueDateDesc();
        for (UtilityPeriod p : list) {
            p.daysPastDue = daysPastDue(p);
        }
        return list;
    }

    public UtilityPeriod getPeriod(Long id) {
        return periods.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utility bill not found"));
    }

    /**
     * Same idea as bills: one row per meter per month, for every occupied property.
     * Months that already have a row are skipped, so running it twice is harmless.
     */
    public void createMissingPeriods(YearMonth month) {
        for (Contract contract : contracts.findByStatus("ACTIVE")) {
            if (YearMonth.from(contract.startDate).isAfter(month)) {
                continue; // they hadn't moved in yet that month
            }
            Tenant tenant = tenants.findById(contract.tenantId).orElseThrow();

            for (UtilityAccount account : accounts.findByPropertyId(contract.propertyId)) {
                if (periods.existsByUtilityAccountIdAndPeriod(account.id, month.toString())) {
                    continue;
                }
                UtilityPeriod p = new UtilityPeriod();
                p.utilityAccountId = account.id;
                p.contractId = contract.id;
                p.tenantId = tenant.id;
                p.tenantName = tenant.fullName;
                p.propertyCode = account.propertyCode;
                p.utilityType = account.utilityType;
                p.provider = account.provider;
                p.period = month.toString();
                p.dueDate = RentStatusService.dueDateIn(month, account.dueDay);
                p.status = "UNCONFIRMED";
                periods.save(p);
            }
        }
    }

    /**
     * The landlord taps "Copy reminder". We remember WHEN he reminded, and give back a message
     * ready to paste into Messenger.
     */
    public Map<String, Object> remind(Long id) {
        UtilityPeriod p = getPeriod(id);
        if (p.status.equals("CONFIRMED")) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This bill is already confirmed as paid");
        }
        p.lastRemindedAt = LocalDateTime.now();
        periods.save(p);

        String firstName = p.tenantName.split(" ")[0];
        String what = p.utilityType.equals("WATER") ? "water" : "electric";
        String month = YearMonth.parse(p.period).format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH));
        String due = p.dueDate.format(DateTimeFormatter.ofPattern("MMM d", Locale.ENGLISH));
        String when = daysPastDue(p) > 0 ? "was due on " + due : "is due on " + due;

        String message = "Hi " + firstName + "! Friendly reminder: the " + what + " bill (" + p.provider + ") for "
                + p.propertyCode + ", " + month + ", " + when + ". Please pay it and tap \"Confirm paid\" in "
                + "eLeaseTrack so we avoid a disconnection. Salamat!";
        return Map.of("message", message, "lastRemindedAt", p.lastRemindedAt);
    }

    /** The tenant says "I paid this utility bill", optionally with the amount and a photo. */
    public UtilityPeriod confirm(Long id, Long tenantId, BigDecimal amount, String proofImage) {
        UtilityPeriod p = getPeriod(id);
        if (!p.tenantId.equals(tenantId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "That bill belongs to someone else");
        }
        if (p.status.equals("CONFIRMED")) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "You already confirmed this bill");
        }
        p.amount = amount;
        p.proofImage = proofImage;
        p.status = "CONFIRMED";
        p.confirmedAt = LocalDateTime.now();
        periods.save(p);
        p.daysPastDue = 0;
        return p;
    }

    /** How many days late an unconfirmed bill is (0 if confirmed or not due yet). */
    private static long daysPastDue(UtilityPeriod p) {
        LocalDate today = LocalDate.now();
        if (p.status.equals("CONFIRMED") || !p.dueDate.isBefore(today)) {
            return 0;
        }
        return ChronoUnit.DAYS.between(p.dueDate, today);
    }
}
