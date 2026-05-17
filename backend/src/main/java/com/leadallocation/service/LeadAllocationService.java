package com.leadallocation.service;

import com.leadallocation.config.DataStore;
import com.leadallocation.model.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class LeadAllocationService {

    @Autowired
    private DataStore dataStore;

    @Autowired
    private LeadScoringService leadScoringService;

    @Autowired
    private CustomerMergeService customerMergeService;

    @Value("${lead.high-value-threshold:80}")
    private int highValueThreshold;

    public Lead createAndAllocateLead(Lead lead) {
        Optional<Customer> existingCustomer = customerMergeService.findExistingCustomer(lead);
        if (existingCustomer.isPresent()) {
            Customer customer = existingCustomer.get();
            lead.setCustomerId(customer.getId());
            lead.setStatus(LeadStatus.ASSIGNED);
            lead.getNotes().add(LocalDateTime.now() + ": 重复客户，已合并到现有客户");
            dataStore.addLead(lead);
            customer.addLeadId(lead.getId());
            return lead;
        }

        int score = leadScoringService.calculateScore(lead);
        lead.setScore(score);
        dataStore.addLead(lead);

        Customer newCustomer = new Customer();
        newCustomer.setCompanyName(lead.getCompanyName());
        newCustomer.setContactName(lead.getContactName());
        newCustomer.setContactPhone(lead.getContactPhone());
        newCustomer.setContactEmail(lead.getContactEmail());
        newCustomer.addLeadId(lead.getId());
        dataStore.addCustomer(newCustomer);
        lead.setCustomerId(newCustomer.getId());

        Lead allocatedLead = allocateLead(lead);
        if (allocatedLead.getStatus() == LeadStatus.PENDING) {
            lead.getNotes().add(LocalDateTime.now() + ": 暂未分配，所有销售人员今日线索已达上限");
        }
        return allocatedLead;
    }

    public Lead allocateLead(Lead lead) {
        if (lead.getStatus() != LeadStatus.PENDING) {
            return lead;
        }

        List<Salesperson> eligibleSales;
        boolean isHighValue = lead.isHighValue(highValueThreshold);

        if (isHighValue) {
            eligibleSales = dataStore.getSalespersonsList().stream()
                    .filter(s -> s.getLevel() == SalesLevel.SENIOR)
                    .filter(Salesperson::isActive)
                    .filter(Salesperson::canReceiveLeadToday)
                    .sorted(Comparator.comparingDouble(Salesperson::getWeight).reversed())
                    .collect(Collectors.toList());
        } else {
            eligibleSales = dataStore.getSalespersonsList().stream()
                    .filter(Salesperson::isActive)
                    .filter(Salesperson::canReceiveLeadToday)
                    .sorted(Comparator.comparingDouble(Salesperson::getWeight).reversed())
                    .collect(Collectors.toList());
        }

        if (!eligibleSales.isEmpty()) {
            Salesperson selectedSales = eligibleSales.get(0);
            lead.setAssignedSalesId(selectedSales.getId());
            lead.setAssignedTime(LocalDateTime.now());
            lead.setStatus(LeadStatus.ASSIGNED);
            selectedSales.incrementDailyLeadCount();
            
            if (isHighValue) {
                lead.getNotes().add(LocalDateTime.now() + ": 高价值线索（评分" + lead.getScore() + "分），已优先分配给高级销售 " + selectedSales.getName());
            } else {
                lead.getNotes().add(LocalDateTime.now() + ": 已分配给销售 " + selectedSales.getName());
            }
        } else {
            if (isHighValue) {
                lead.getNotes().add(LocalDateTime.now() + ": 高价值线索，所有高级销售今日线索已达上限，暂存待分配");
            }
        }

        return lead;
    }

    public void allocateAllPendingLeads() {
        List<Lead> pendingLeads = dataStore.getLeadsList().stream()
                .filter(l -> l.getStatus() == LeadStatus.PENDING)
                .collect(Collectors.toList());

        for (Lead lead : pendingLeads) {
            allocateLead(lead);
        }
    }

    public Lead convertToOpportunity(String leadId) {
        Lead lead = dataStore.getLeadById(leadId);
        if (lead == null || lead.getStatus() == LeadStatus.CONVERTED) {
            return lead;
        }

        Salesperson salesperson = dataStore.getSalespersonById(lead.getAssignedSalesId());
        if (salesperson != null && !salesperson.hasAvailableOpportunityQuota()) {
            throw new RuntimeException("销售人员商机额度已满");
        }

        Opportunity opportunity = new Opportunity();
        opportunity.setLeadId(leadId);
        opportunity.setSalesId(lead.getAssignedSalesId());
        opportunity.setCustomerId(lead.getCustomerId());
        opportunity.setEstimatedAmount(lead.getEstimatedAmount());
        dataStore.addOpportunity(opportunity);

        lead.setStatus(LeadStatus.CONVERTED);

        if (salesperson != null) {
            salesperson.incrementConvertedLeads();
            updateSalesWeights();
        }

        return lead;
    }

    private void updateSalesWeights() {
        List<Salesperson> salespersons = dataStore.getSalespersonsList();
        double avgConversionRate = salespersons.stream()
                .filter(s -> s.getTotalLeads() > 0)
                .mapToDouble(Salesperson::getConversionRate)
                .average()
                .orElse(0.0);

        for (Salesperson sp : salespersons) {
            sp.updateWeightBasedOnPerformance(avgConversionRate);
        }
    }

    public Lead followUpLead(String leadId, String note) {
        Lead lead = dataStore.getLeadById(leadId);
        if (lead == null) {
            return null;
        }
        lead.setStatus(LeadStatus.FOLLOWING);
        lead.setLastFollowTime(LocalDateTime.now());
        if (note != null && !note.isEmpty()) {
            lead.getNotes().add(LocalDateTime.now() + ": " + note);
        }
        return lead;
    }
}