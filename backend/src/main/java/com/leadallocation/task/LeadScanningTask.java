package com.leadallocation.task;

import com.leadallocation.config.DataStore;
import com.leadallocation.model.Lead;
import com.leadallocation.model.LeadStatus;
import com.leadallocation.model.ScanResult;
import com.leadallocation.service.LeadAllocationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class LeadScanningTask {

    @Autowired
    private DataStore dataStore;

    @Autowired
    private LeadAllocationService leadAllocationService;

    @Value("${lead.allocation.timeout-hours:24}")
    private int timeoutHours;

    @Value("${lead.high-value-threshold:80}")
    private int highValueThreshold;

    @Scheduled(fixedRate = 300000)
    public void scanLeads() {
        List<Lead> recycledLeads = recycleTimeoutLeads();
        List<Lead> expiringSoonLeads = findExpiringSoonLeads();
        List<Lead> highValueLeads = findHighValueLeads();

        leadAllocationService.allocateAllPendingLeads();

        ScanResult result = new ScanResult();
        result.setRecycledLeads(recycledLeads);
        result.setExpiringSoonLeads(expiringSoonLeads);
        result.setHighValueLeads(highValueLeads);
        result.setTotalLeads(dataStore.getLeadsList().size());
        result.setScanTime(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));

        dataStore.setLastScanResult(result);
    }

    private List<Lead> recycleTimeoutLeads() {
        List<Lead> recycledLeads = new ArrayList<>();
        LocalDateTime timeoutThreshold = LocalDateTime.now().minusHours(timeoutHours);

        for (Lead lead : dataStore.getLeadsList()) {
            if (shouldRecycleLead(lead, timeoutThreshold)) {
                lead.setStatus(LeadStatus.RECYCLED);
                lead.getNotes().add(LocalDateTime.now() + ": 线索超时未跟进，已自动回收");
                recycledLeads.add(lead);
            }
        }
        return recycledLeads;
    }

    private boolean shouldRecycleLead(Lead lead, LocalDateTime timeoutThreshold) {
        if (lead.getStatus() != LeadStatus.ASSIGNED && lead.getStatus() != LeadStatus.FOLLOWING) {
            return false;
        }
        LocalDateTime lastActivityTime = lead.getLastFollowTime();
        if (lastActivityTime == null) {
            lastActivityTime = lead.getAssignedTime();
        }
        return lastActivityTime != null && lastActivityTime.isBefore(timeoutThreshold);
    }

    private List<Lead> findExpiringSoonLeads() {
        LocalDateTime expiringThreshold = LocalDateTime.now().minusHours(timeoutHours / 2);

        return dataStore.getLeadsList().stream()
                .filter(lead -> lead.getStatus() == LeadStatus.ASSIGNED || lead.getStatus() == LeadStatus.FOLLOWING)
                .filter(lead -> {
                    LocalDateTime lastActivityTime = lead.getLastFollowTime();
                    if (lastActivityTime == null) {
                        lastActivityTime = lead.getAssignedTime();
                    }
                    return lastActivityTime != null && lastActivityTime.isBefore(expiringThreshold);
                })
                .collect(Collectors.toList());
    }

    private List<Lead> findHighValueLeads() {
        return dataStore.getLeadsList().stream()
                .filter(lead -> lead.getScore() != null && lead.getScore() >= highValueThreshold)
                .filter(lead -> lead.getStatus() == LeadStatus.PENDING || lead.getStatus() == LeadStatus.ASSIGNED)
                .collect(Collectors.toList());
    }
}