package com.eleasetrack.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.eleasetrack.entity.UtilityPeriod;
import com.eleasetrack.service.UtilityService;

@RestController
public class UtilityController {

    private final UtilityService utilityService;

    public UtilityController(UtilityService utilityService) {
        this.utilityService = utilityService;
    }

    /**
     * GET /api/utilities              -> every utility row, newest first (the landlord's board)
     * GET /api/utilities?tenantId=3   -> only tenant 3's (their "My bills" page)
     */
    @GetMapping("/api/utilities")
    public List<UtilityPeriod> getUtilities(@RequestParam(required = false) Long tenantId) {
        return utilityService.getPeriods(tenantId);
    }

    /** PUT /api/utilities/4/remind -> {"message": "Hi Ana! Friendly reminder...", "lastRemindedAt": ...} */
    @PutMapping("/api/utilities/{id}/remind")
    public Map<String, Object> remind(@PathVariable Long id) {
        return utilityService.remind(id);
    }

    /**
     * PUT /api/utilities/4/confirm   (the tenant taps "Confirm paid")
     * body: {"tenantId":3, "amount":850, "proofImage":"data:image/jpeg;base64,..."}
     * amount and proofImage are optional.
     */
    @PutMapping("/api/utilities/{id}/confirm")
    public UtilityPeriod confirm(@PathVariable Long id, @RequestBody UtilityPeriod body) {
        return utilityService.confirm(id, body.tenantId, body.amount, body.proofImage);
    }

    /** GET /api/utilities/4/proof -> the receipt photo as a real image */
    @GetMapping("/api/utilities/{id}/proof")
    public ResponseEntity<byte[]> getProof(@PathVariable Long id) {
        return ProofImage.toResponse(utilityService.getPeriod(id).proofImage);
    }
}
