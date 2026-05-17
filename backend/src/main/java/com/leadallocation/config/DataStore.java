package com.leadallocation.config;

import com.leadallocation.model.*;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class DataStore {
    private final Map<String, Lead> leads = new ConcurrentHashMap<>();
    private final Map<String, Salesperson> salespersons = new ConcurrentHashMap<>();
    private final Map<String, Customer> customers = new ConcurrentHashMap<>();
    private final Map<String, Opportunity> opportunities = new ConcurrentHashMap<>();
    private ScanResult lastScanResult;

    public Map<String, Lead> getLeads() {
        return leads;
    }

    public Map<String, Salesperson> getSalespersons() {
        return salespersons;
    }

    public Map<String, Customer> getCustomers() {
        return customers;
    }

    public Map<String, Opportunity> getOpportunities() {
        return opportunities;
    }

    public ScanResult getLastScanResult() {
        return lastScanResult;
    }

    public void setLastScanResult(ScanResult lastScanResult) {
        this.lastScanResult = lastScanResult;
    }

    public List<Lead> getLeadsList() {
        return new ArrayList<>(leads.values());
    }

    public List<Salesperson> getSalespersonsList() {
        return new ArrayList<>(salespersons.values());
    }

    public List<Customer> getCustomersList() {
        return new ArrayList<>(customers.values());
    }

    public List<Opportunity> getOpportunitiesList() {
        return new ArrayList<>(opportunities.values());
    }

    public void addLead(Lead lead) {
        leads.put(lead.getId(), lead);
    }

    public void addSalesperson(Salesperson salesperson) {
        salespersons.put(salesperson.getId(), salesperson);
    }

    public void addCustomer(Customer customer) {
        customers.put(customer.getId(), customer);
    }

    public void addOpportunity(Opportunity opportunity) {
        opportunities.put(opportunity.getId(), opportunity);
    }

    public Lead getLeadById(String id) {
        return leads.get(id);
    }

    public Salesperson getSalespersonById(String id) {
        return salespersons.get(id);
    }

    public Customer getCustomerById(String id) {
        return customers.get(id);
    }

    public Opportunity getOpportunityById(String id) {
        return opportunities.get(id);
    }

    public void removeLead(String id) {
        leads.remove(id);
    }

    public void initSampleData() {
        Salesperson sp1 = new Salesperson();
        sp1.setName("张三");
        sp1.setPhone("13800138001");
        sp1.setEmail("zhangsan@example.com");
        sp1.setLevel(SalesLevel.SENIOR);
        sp1.setDailyLeadLimit(15);
        sp1.setMaxOpportunityQuota(10);
        salespersons.put(sp1.getId(), sp1);

        Salesperson sp2 = new Salesperson();
        sp2.setName("李四");
        sp2.setPhone("13800138002");
        sp2.setEmail("lisi@example.com");
        sp2.setLevel(SalesLevel.JUNIOR);
        sp2.setDailyLeadLimit(10);
        sp2.setMaxOpportunityQuota(5);
        salespersons.put(sp2.getId(), sp2);

        Salesperson sp3 = new Salesperson();
        sp3.setName("王五");
        sp3.setPhone("13800138003");
        sp3.setEmail("wangwu@example.com");
        sp3.setLevel(SalesLevel.SENIOR);
        sp3.setDailyLeadLimit(12);
        sp3.setMaxOpportunityQuota(8);
        salespersons.put(sp3.getId(), sp3);
    }
}