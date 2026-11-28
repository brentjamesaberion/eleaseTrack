package com.eleasetrack;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.eleasetrack.entity.Billing;
import com.eleasetrack.entity.Contract;
import com.eleasetrack.entity.Payment;
import com.eleasetrack.entity.Tenant;
import com.eleasetrack.entity.Property;
import com.eleasetrack.entity.User;
import com.eleasetrack.entity.UtilityAccount;
import com.eleasetrack.entity.UtilityPeriod;
import com.eleasetrack.repository.ContractRepository;
import com.eleasetrack.repository.PaymentRepository;
import com.eleasetrack.repository.TenantRepository;
import com.eleasetrack.repository.PropertyRepository;
import com.eleasetrack.repository.UserRepository;
import com.eleasetrack.repository.UtilityAccountRepository;
import com.eleasetrack.repository.UtilityPeriodRepository;
import com.eleasetrack.service.BillingService;
import com.eleasetrack.service.UtilityService;

/**
 * Fills an EMPTY database with sample data so the demo has something to show.
 * A CommandLineRunner's run() is called once when the backend starts.
 *
 * Logins it creates:
 *   landlord: admin / admin123
 *   tenants:  ana, carlo, juan, maria, pedro  (password for all: tenant123)
 */
@Component
public class DemoData implements CommandLineRunner {

    private final UserRepository users;
    private final PropertyRepository properties;
    private final TenantRepository tenants;
    private final ContractRepository contracts;
    private final PaymentRepository payments;
    private final UtilityAccountRepository utilityAccounts;
    private final UtilityPeriodRepository utilityPeriods;
    private final BillingService billingService;
    private final UtilityService utilityService;

    public DemoData(UserRepository users, PropertyRepository properties,
            TenantRepository tenants, ContractRepository contracts, PaymentRepository payments,
            UtilityAccountRepository utilityAccounts, UtilityPeriodRepository utilityPeriods,
            BillingService billingService, UtilityService utilityService) {
        this.users = users;
        this.properties = properties;
        this.tenants = tenants;
        this.contracts = contracts;
        this.payments = payments;
        this.utilityAccounts = utilityAccounts;
        this.utilityPeriods = utilityPeriods;
        this.billingService = billingService;
        this.utilityService = utilityService;
    }

    @Override
    public void run(String... args) {
        if (users.count() > 0) {
            return; // there's already data, leave it alone
        }

        // ---- The landlord ----
        User admin = new User();
        admin.username = "admin";
        admin.password = "admin123";
        admin.role = "ADMIN";
        admin = users.save(admin);

        // ---- The six properties (from the client interview) ----
        Property c1 = addProperty("C1", "COMMERCIAL", 18000, "Ground-floor commercial space");
        Property c23 = addProperty("C2-C3", "COMMERCIAL", 33000,
                "Two adjoining commercial spaces rented together by one tenant");
        Property a1 = addProperty("A1", "APARTMENT", 15000, null);
        Property a2 = addProperty("A2", "APARTMENT", 14500, null);
        Property a3 = addProperty("A3", "APARTMENT", 14500, null);
        addProperty("A4", "APARTMENT", 5000, "Small studio"); // stays vacant

        // ---- Tenants and contracts ----
        // Rent is due on the move-in day, so the day we pick decides the status today:
        // day 1 = already past this month, day 25/28 = still coming.
        YearMonth thisMonth = YearMonth.from(LocalDate.now());

        // Ana: everything paid -> PAID
        Contract ana = addTenant("Ana Villanueva", "0917 111 2222", c1, 5, 3, 1, "ana");
        // Carlo: this month not paid, due on the 1st -> OVERDUE
        Contract carlo = addTenant("Carlo Mendoza", "0917 222 3333", c23, 4, 1, 1, "carlo");
        // Juan: this month not paid, due on the 28th -> DUE_SOON
        Contract juan = addTenant("Juan Dela Cruz", "0917 333 4444", a1, 3, 28, 1, "juan");
        // Maria: last month only partly paid -> OVERDUE, and this month's payment is waiting
        Contract maria = addTenant("Maria Santos", "0917 444 5555", a2, 6, 10, 1, "maria");
        // Pedro: 2 months of advance cover his first 2 months; this month's payment is waiting
        Contract pedro = addTenant("Pedro Reyes", "0917 555 6666", a3, 2, 25, 2, "pedro");

        // ---- Payments ----
        payAllBills(ana, thisMonth);
        payAllBills(carlo, thisMonth.minusMonths(1));
        payAllBills(juan, thisMonth.minusMonths(1));
        payAllBills(maria, thisMonth.minusMonths(2));
        addPayment(maria, thisMonth.minusMonths(1), 10000, "APPROVED"); // P 4,500 still owed
        addPayment(maria, thisMonth, 14500, "PENDING");
        addPayment(pedro, thisMonth, 14500, "PENDING");

        // ---- Utility meters: one water + one electric per property ----
        for (Property property : properties.findAll()) {
            addUtilityAccount(property, "WATER", "MCWD", 15);
            addUtilityAccount(property, "ELECTRIC", "Visayan Electric", 20);
        }

        // Utility bills for only two months: this month and next month.
        // (November and December 2026 at the time of the demo.)

        // This month: Ana confirmed both, Juan confirmed water. Everyone else has not confirmed,
        // so their bills show as late once the due date (water 15th, electric 20th) has passed.
        utilityService.createMissingPeriods(thisMonth);
        for (UtilityPeriod p : utilityPeriods.findAll()) {
            boolean anasBill = p.tenantName.startsWith("Ana");
            boolean juansWater = p.tenantName.startsWith("Juan") && p.utilityType.equals("WATER");
            if (anasBill || juansWater) {
                p.status = "CONFIRMED";
                p.confirmedAt = p.dueDate.minusDays(2).atTime(18, 0);
                utilityPeriods.save(p);
            }
        }

        // Next month: water + electric for every tenant, all NOT confirmed yet (coming up).
        // Created after the loop above, so none of them get marked confirmed.
        utilityService.createMissingPeriods(thisMonth.plusMonths(1));
    }

    private Property addProperty(String code, String type, int rent, String description) {
        Property property = new Property();
        property.propertyCode = code;
        property.propertyType = type;
        property.defaultRent = new BigDecimal(rent);
        property.description = description;
        property.status = "VACANT";
        return properties.save(property);
    }

    /** Creates tenant + contract + login and marks the property occupied. */
    private Contract addTenant(String name, String phone, Property property, int monthsAgo, int dueDay,
            int advanceMonths, String username) {
        Tenant t = new Tenant();
        t.fullName = name;
        t.phone = phone;
        t.status = "ACTIVE";
        t = tenants.save(t);

        Contract c = new Contract();
        c.tenantId = t.id;
        c.propertyId = property.id;
        c.propertyCode = property.propertyCode;
        c.monthlyRent = property.defaultRent;
        c.startDate = LocalDate.now().minusMonths(monthsAgo).withDayOfMonth(dueDay);
        c.dueDay = dueDay;
        c.endDate = c.startDate.plusYears(1);
        c.depositAmount = property.defaultRent.multiply(new BigDecimal(2));
        c.advanceAmount = property.defaultRent.multiply(new BigDecimal(advanceMonths));
        c.status = "ACTIVE";
        c = contracts.save(c);

        property.status = "OCCUPIED";
        property.tenantId = t.id;
        property.tenantName = t.fullName;
        properties.save(property);

        User user = new User();
        user.username = username;
        user.password = "tenant123";
        user.role = "TENANT";
        user.tenantId = t.id;
        users.save(user);
        return c;
    }

    /** Approved full payments for every bill up to (and including) lastPaidMonth, except advance months. */
    private void payAllBills(Contract contract, YearMonth lastPaidMonth) {
        for (Billing bill : billingService.getBills(contract)) {
            if (!bill.coveredByAdvance && !YearMonth.parse(bill.period).isAfter(lastPaidMonth)) {
                addPayment(contract, YearMonth.parse(bill.period), contract.monthlyRent.intValue(), "APPROVED");
            }
        }
    }

    private void addPayment(Contract contract, YearMonth month, int amount, String status) {
        Billing bill = billingService.getBills(contract).stream()
                .filter(b -> b.period.equals(month.toString()))
                .findFirst().orElseThrow();
        Tenant tenant = tenants.findById(contract.tenantId).orElseThrow();

        // Paid 2 days before the due date, but never in the future.
        LocalDateTime sent = bill.dueDate.minusDays(2).atTime(10, 30);
        if (sent.isAfter(LocalDateTime.now())) {
            sent = LocalDateTime.now().minusHours(3);
        }

        Payment p = new Payment();
        p.billingId = bill.id;
        p.tenantId = tenant.id;
        p.tenantName = tenant.fullName;
        p.propertyCode = contract.propertyCode;
        p.period = bill.period;
        p.amount = new BigDecimal(amount);
        p.method = "GCASH";
        p.referenceNumber = "70" + tenant.id + bill.period.replace("-", "");
        p.status = status;
        p.submittedAt = sent;
        p.decidedAt = status.equals("PENDING") ? null : sent.plusHours(1);
        payments.save(p);
    }

    private void addUtilityAccount(Property property, String type, String provider, int dueDay) {
        UtilityAccount a = new UtilityAccount();
        a.propertyId = property.id;
        a.propertyCode = property.propertyCode;
        a.utilityType = type;
        a.provider = provider;
        a.accountNumber = (type.equals("WATER") ? "W-" : "E-") + (1000 + property.id);
        a.dueDay = dueDay;
        utilityAccounts.save(a);
    }
}
