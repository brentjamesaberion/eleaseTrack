package com.eleasetrack.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.eleasetrack.entity.Billing;
import com.eleasetrack.service.BillingService;

@RestController
public class BillingController {

    private final BillingService billingService;

    public BillingController(BillingService billingService) {
        this.billingService = billingService;
    }

    /** GET /api/billings?tenantId=3 -> that tenant's monthly bills, oldest first, with paidAmount and balance */
    @GetMapping("/api/billings")
    public List<Billing> getBills(@RequestParam Long tenantId) {
        return billingService.getBillsForTenant(tenantId);
    }
}
