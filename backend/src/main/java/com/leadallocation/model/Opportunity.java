package com.leadallocation.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class Opportunity {
    private String id;
    private String leadId;
    private String salesId;
    private String customerId;
    private Double estimatedAmount;
    private LocalDateTime createTime;
    private String stage;

    public Opportunity() {
        this.id = UUID.randomUUID().toString();
        this.createTime = LocalDateTime.now();
        this.stage = "初步接触";
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getLeadId() {
        return leadId;
    }

    public void setLeadId(String leadId) {
        this.leadId = leadId;
    }

    public String getSalesId() {
        return salesId;
    }

    public void setSalesId(String salesId) {
        this.salesId = salesId;
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public Double getEstimatedAmount() {
        return estimatedAmount;
    }

    public void setEstimatedAmount(Double estimatedAmount) {
        this.estimatedAmount = estimatedAmount;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public String getStage() {
        return stage;
    }

    public void setStage(String stage) {
        this.stage = stage;
    }
}