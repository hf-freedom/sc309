package com.leadallocation.model;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class Salesperson {
    private String id;
    private String name;
    private String phone;
    private String email;
    private SalesLevel level;
    private int dailyLeadLimit;
    private int maxOpportunityQuota;
    private double conversionRate;
    private int totalLeads;
    private int convertedLeads;
    private Map<LocalDate, Integer> dailyLeadsCount;
    private int currentOpportunities;
    private double weight;
    private boolean active;

    public Salesperson() {
        this.id = UUID.randomUUID().toString();
        this.dailyLeadsCount = new HashMap<>();
        this.weight = 1.0;
        this.active = true;
        this.totalLeads = 0;
        this.convertedLeads = 0;
        this.conversionRate = 0.0;
        this.currentOpportunities = 0;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public SalesLevel getLevel() {
        return level;
    }

    public void setLevel(SalesLevel level) {
        this.level = level;
    }

    public int getDailyLeadLimit() {
        return dailyLeadLimit;
    }

    public void setDailyLeadLimit(int dailyLeadLimit) {
        this.dailyLeadLimit = dailyLeadLimit;
    }

    public int getMaxOpportunityQuota() {
        return maxOpportunityQuota;
    }

    public void setMaxOpportunityQuota(int maxOpportunityQuota) {
        this.maxOpportunityQuota = maxOpportunityQuota;
    }

    public double getConversionRate() {
        return conversionRate;
    }

    public void setConversionRate(double conversionRate) {
        this.conversionRate = conversionRate;
    }

    public int getTotalLeads() {
        return totalLeads;
    }

    public void setTotalLeads(int totalLeads) {
        this.totalLeads = totalLeads;
    }

    public int getConvertedLeads() {
        return convertedLeads;
    }

    public void setConvertedLeads(int convertedLeads) {
        this.convertedLeads = convertedLeads;
    }

    public Map<LocalDate, Integer> getDailyLeadsCount() {
        return dailyLeadsCount;
    }

    public void setDailyLeadsCount(Map<LocalDate, Integer> dailyLeadsCount) {
        this.dailyLeadsCount = dailyLeadsCount;
    }

    public int getCurrentOpportunities() {
        return currentOpportunities;
    }

    public void setCurrentOpportunities(int currentOpportunities) {
        this.currentOpportunities = currentOpportunities;
    }

    public double getWeight() {
        return weight;
    }

    public void setWeight(double weight) {
        this.weight = weight;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public boolean canReceiveLeadToday() {
        if (!active) return false;
        LocalDate today = LocalDate.now();
        int todayCount = dailyLeadsCount.getOrDefault(today, 0);
        return todayCount < dailyLeadLimit;
    }

    public boolean hasAvailableOpportunityQuota() {
        return currentOpportunities < maxOpportunityQuota;
    }

    public void incrementDailyLeadCount() {
        LocalDate today = LocalDate.now();
        dailyLeadsCount.put(today, dailyLeadsCount.getOrDefault(today, 0) + 1);
        totalLeads++;
    }

    public void incrementConvertedLeads() {
        convertedLeads++;
        currentOpportunities++;
        updateConversionRate();
    }

    public void updateConversionRate() {
        if (totalLeads > 0) {
            this.conversionRate = (double) convertedLeads / totalLeads;
        }
    }

    public void updateWeightBasedOnPerformance(double avgConversionRate) {
        if (avgConversionRate > 0) {
            this.weight = 1.0 + (this.conversionRate - avgConversionRate) * 2;
            if (this.weight < 0.5) this.weight = 0.5;
            if (this.weight > 2.0) this.weight = 2.0;
        }
    }
}