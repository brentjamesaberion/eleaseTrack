package com.eleasetrack.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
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
    private final UtilityService utilityService;

    public TenantService(TenantRepository tenants, ContractRepository contracts, PropertyRepository properties,
            UserRepository users, BillingService billingService, UtilityService utilityService) {
        this.tenants = tenants;
        this.contracts = contracts;
        this.properties = properties;
        this.users = users;
        this.billingService = billingService;
        this.utilityService = utilityService;
    }

    /** Every tenant, each with contract, rent status and login. */
    public List<Tenant> getAllTenants() {
        List<Tenant> all = tenants.findAll();
        for (Tenant t : all) {
            addExtraInfo(t);
        }
        return all;
    }

    public Tenant getTenant(Long id) {
        // orElse(null) = give back the tenant, or null if there is no tenant with this id
        Tenant tenant = tenants.findById(id).orElse(null);
        addExtraInfo(tenant);
        return tenant;
    }

    /**
     * Fills in the @Transient fields of Tenant: contract, rent and username.
     * Every tenant has a contract and a login (Add tenant always makes both).
     */
    private void addExtraInfo(Tenant tenant) {
        Contract contract = contracts.findFirstByTenantIdOrderByStartDateDesc(tenant.id).orElse(null);
        tenant.contract = contract;
        tenant.rent = RentStatusService.summarize(contract, billingService.getBills(contract), LocalDate.now());
        tenant.username = users.findByTenantId(tenant.id).orElse(null).username;
    }

    /**
     * Adds a tenant, their contract and their login, and moves them into the property.
     * The only check: the name and the login must be filled in. Everything else is trusted.
     *
     * @Transactional = all or nothing. If anything fails halfway (e.g. no property was picked),
     * every save in this method is undone, so we never keep a half-made tenant.
     */
    @Transactional
    public Tenant addTenant(AddTenantForm form) {
        // isBlank() = empty or only spaces. Checked BEFORE saving anything, so nothing half-saved is left behind.
        if (form.fullName.isBlank() || form.username.isBlank() || form.password.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Please fill in the name, username and password");
        }

        Property property = properties.findById(form.propertyId).orElse(null);

        Tenant tenant = new Tenant();
        tenant.fullName = form.fullName;
        tenant.phone = form.phone;
        tenant.status = "ACTIVE";
        tenant = tenants.save(tenant);

        Contract contract = new Contract();
        contract.tenantId = tenant.id;
        contract.propertyId = property.id;
        contract.propertyCode = property.propertyCode;
        contract.monthlyRent = form.monthlyRent;
        contract.dueDay = form.startDate.getDayOfMonth(); // moved in on the 5th -> due every 5th
        contract.startDate = form.startDate;
        contract.depositAmount = form.depositAmount;
        contract.advanceAmount = form.advanceAmount;
        contract.status = "ACTIVE";
        contracts.save(contract);

        property.status = "OCCUPIED";
        property.tenantId = tenant.id;
        property.tenantName = tenant.fullName;
        properties.save(property);

        User user = new User();
        user.username = form.username.toLowerCase(); // "Ana" -> "ana" (login also lowercases what is typed)
        user.password = form.password;
        user.role = "TENANT";
        user.tenantId = tenant.id;
        users.save(user);

        return getTenant(tenant.id);
    }

    /**
     * The tenant leaves. Everything about them is DELETED from the database: their rent bills,
     * payments, utility bills, contract, login and the tenant row itself.
     * Their property becomes VACANT again so a new tenant can move in.
     * @Transactional: all or nothing, like addTenant.
     */
    @Transactional
    public void moveOut(Long id) {
        Tenant tenant = getTenant(id); // also gives us tenant.contract
        Contract contract = tenant.contract;

        Property property = properties.findById(contract.propertyId).orElse(null);
        property.status = "VACANT";
        property.tenantId = null;
        property.tenantName = null;
        properties.save(property);

        billingService.deleteBillsAndPayments(contract);   // Feature 2's tables
        utilityService.deleteUtilityBills(tenant.id);       // Feature 3's table
        contracts.delete(contract);                         // DELETE FROM contract ...
        users.delete(users.findByTenantId(tenant.id).orElse(null)); // their login
        tenants.delete(tenant);                             // DELETE FROM tenant WHERE id = ...
    }
}
