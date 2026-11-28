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

    @GetMapping("/api/utilities")
    public List<UtilityPeriod> getUtilities(@RequestParam(required = false) Long tenantId) {
        return utilityService.getPeriods(tenantId);
    }

    @PutMapping("/api/utilities/{id}/remind")
    public Map<String, Object> remind(@PathVariable Long id) {
        return utilityService.remind(id);
    }

    @PutMapping("/api/utilities/{id}/confirm")
    public UtilityPeriod confirm(@PathVariable Long id, @RequestBody UtilityPeriod body) {
        return utilityService.confirm(id, body.amount, body.proofImage);
    }

    @GetMapping("/api/utilities/{id}/proof")
    public ResponseEntity<byte[]> getProof(@PathVariable Long id) {
        return ProofImage.toResponse(utilityService.getPeriod(id).proofImage);
    }
    
}
