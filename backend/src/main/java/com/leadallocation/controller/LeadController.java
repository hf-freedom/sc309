package com.leadallocation.controller;

import com.leadallocation.config.DataStore;
import com.leadallocation.model.Lead;
import com.leadallocation.model.ScanResult;
import com.leadallocation.service.LeadAllocationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/leads")
@CrossOrigin(origins = "http://localhost:3006")
public class LeadController {

    @Autowired
    private DataStore dataStore;

    @Autowired
    private LeadAllocationService leadAllocationService;

    @PostMapping
    public Lead createLead(@RequestBody Lead lead) {
        return leadAllocationService.createAndAllocateLead(lead);
    }

    @GetMapping
    public List<Lead> getAllLeads() {
        return dataStore.getLeadsList();
    }

    @GetMapping("/{id}")
    public Lead getLeadById(@PathVariable String id) {
        return dataStore.getLeadById(id);
    }

    @PutMapping("/{id}/follow")
    public Lead followUpLead(@PathVariable String id, @RequestBody Map<String, String> body) {
        String note = body.get("note");
        return leadAllocationService.followUpLead(id, note);
    }

    @PostMapping("/{id}/convert")
    public Lead convertToOpportunity(@PathVariable String id) {
        return leadAllocationService.convertToOpportunity(id);
    }

    @GetMapping("/scan-result")
    public ScanResult getScanResult() {
        return dataStore.getLastScanResult();
    }

    @PostMapping("/scan")
    public void triggerScan() {
        dataStore.getLeadsList().forEach(lead -> {
            if (lead.getScore() == null) {
                lead.setScore(70);
            }
        });
        leadAllocationService.allocateAllPendingLeads();
    }
}