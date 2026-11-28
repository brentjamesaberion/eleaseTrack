package com.eleasetrack.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.eleasetrack.entity.Contract;
import com.eleasetrack.entity.Tenant;
import com.eleasetrack.entity.Property;
import com.eleasetrack.entity.User;
import com.eleasetrack.repository.ContractRepository;
import com.eleasetrack.repository.TenantRepository;
import com.eleasetrack.repository.PropertyRepository;
import com.eleasetrack.repository.UserRepository;

/** The rules about tenants and their contracts. */
@Service
public class TenantService {

    private final TenantRepository tenants;
    private final ContractRepository contracts;
    private final PropertyRepository properties;
    private final UserRepository users;
    private final BillingService billingService; // a service can use another service

    public TenantService(TenantRepository tenants, ContractRepository contracts, PropertyRepository properties,
            UserRepository users, BillingService billingService) {
        this.tenants = tenants;
        this.contracts = contracts;
        this.properties = properties;
        this.users = users;
        this.billingService = billingService;
    }

    /** Every tenant (also the ones who moved out), each with contract, rent status and login. */
    public List<Tenant> getAllTenants() {
        List<Tenant> all = tenants.findAll();
        for (Tenant t : all) {
            addExtraInfo(t);
        }
        return all;
    }

    public Tenant getTenant(Long id) {
        Tenant tenant = tenants.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tenant not found"));
        addExtraInfo(tenant);
        return tenant;
    }

    /** Fills in the @Transient fields of Tenant: contract, rent and username. */
    private void addExtraInfo(Tenant tenant) {
        Contract contract = contracts.findFirstByTenantIdOrderByStartDateDesc(tenant.id).orElse(null);
        tenant.contract = contract;
        tenant.rent = null; // moved-out tenants have no rent status
        if (contract != null && contract.status.equals("ACTIVE")) {
            tenant.rent = RentStatusService.summarize(contract, billingService.getBills(contract), LocalDate.now());
        }
        users.findByTenantId(tenant.id).ifPresent(user -> tenant.username = user.username);
    }

    /**
     * Adds a tenant, their contract and (optionally) their login, and moves them into the property.
     * All checks happen BEFORE anything is saved, so a mistake never leaves half a tenant behind.
     * Throwing ResponseStatusException stops here and sends the error message to the frontend.
     */
    public Tenant addTenant(AddTenantForm form) {
        // ---- 1. Check ----
        if (isBlank(form.fullName) || isBlank(form.phone)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Enter the name and phone number");
        }
        if (form.propertyId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose a property");
        }
        Property property = properties.findById(form.propertyId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose a property"));
        if (property.status.equals("OCCUPIED")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "That property is already taken");
        }
        if (form.monthlyRent == null || form.monthlyRent.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Enter the monthly rent");
        }
        if (form.startDate == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Enter the move-in date");
        }
        boolean hasLogin = !isBlank(form.username);
        String username = hasLogin ? form.username.trim().toLowerCase() : null;
        if (hasLogin && isBlank(form.password)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Enter a password for the login");
        }
        if (hasLogin && users.findByUsername(username).isPresent()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "That username is already used");
        }

        // ---- 2. Save ----
        Tenant tenant = new Tenant();
        tenant.fullName = form.fullName.trim();
        tenant.phone = form.phone.trim();
        tenant.status = "ACTIVE";
        tenant = tenants.save(tenant);

        Contract contract = new Contract();
        contract.tenantId = tenant.id;
        contract.propertyId = property.id;
        contract.propertyCode = property.propertyCode;
        contract.monthlyRent = form.monthlyRent;
        contract.dueDay = form.startDate.getDayOfMonth(); // moved in on the 5th -> due every 5th
        contract.startDate = form.startDate;
        contract.endDate = form.endDate;
        contract.depositAmount = form.depositAmount != null ? form.depositAmount : BigDecimal.ZERO;
        contract.advanceAmount = form.advanceAmount != null ? form.advanceAmount : BigDecimal.ZERO;
        contract.status = "ACTIVE";
        contracts.save(contract);

        property.status = "OCCUPIED";
        property.tenantId = tenant.id;
        property.tenantName = tenant.fullName;
        properties.save(property);

        if (hasLogin) {
            User user = new User();
            user.username = username;
            user.password = form.password;
            user.role = "TENANT";
            user.tenantId = tenant.id;
            users.save(user);
        }

        return getTenant(tenant.id);
    }

    /**
     * The tenant leaves. We ARCHIVE, never delete: the tenant becomes MOVED_OUT, the contract
     * ENDED, and the property VACANT again. Their bills and payments stay in the database.
     */
    public Tenant moveOut(Long id) {
        Tenant tenant = getTenant(id);
        if (tenant.status.equals("MOVED_OUT")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "This tenant has already moved out");
        }

        tenant.status = "MOVED_OUT";
        tenants.save(tenant);

        Contract contract = tenant.contract;
        if (contract != null) {
            contract.status = "ENDED";
            contract.endDate = LocalDate.now();
            contracts.save(contract);

            Property property = properties.findById(contract.propertyId).orElseThrow();
            property.status = "VACANT";
            property.tenantId = null;
            property.tenantName = null;
            properties.save(property);
        }

        return getTenant(id);
    }

    private static boolean isBlank(String text) {
        return text == null || text.isBlank();
    }
}
