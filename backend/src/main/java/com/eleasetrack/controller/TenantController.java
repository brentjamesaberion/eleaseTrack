package com.eleasetrack.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.eleasetrack.entity.Tenant;
import com.eleasetrack.service.AddTenantForm;
import com.eleasetrack.service.TenantService;

@RestController
public class TenantController {

    private final TenantService tenantService;

    public TenantController(TenantService tenantService) {
        this.tenantService = tenantService;
    }

    /** GET /api/tenants -> all tenants, each with "contract", "rent" and "username" */
    @GetMapping("/api/tenants")
    public List<Tenant> getTenants() {
        return tenantService.getAllTenants();
    }

    /** GET /api/tenants/5 -> tenant number 5 (or a 404 error) */
    @GetMapping("/api/tenants/{id}")
    public Tenant getTenant(@PathVariable Long id) {
        return tenantService.getTenant(id);
    }

    /** POST /api/tenants  body: the Add tenant form as JSON -> the saved tenant */
    @PostMapping("/api/tenants")
    public Tenant addTenant(@RequestBody AddTenantForm form) {
        return tenantService.addTenant(form);
    }

    /** PUT /api/tenants/5/move-out -> the tenant, now MOVED_OUT (the property becomes vacant) */
    @PutMapping("/api/tenants/{id}/move-out")
    public Tenant moveOut(@PathVariable Long id) {
        return tenantService.moveOut(id);
    }
}
