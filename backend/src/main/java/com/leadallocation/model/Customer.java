package com.leadallocation.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Customer {
    private String id;
    private String companyName;
    private String contactName;
    private String contactPhone;
    private String contactEmail;
    private List<String> leadIds;
    private LocalDateTime createTime;

    public Customer() {
        this.id = UUID.randomUUID().toString();
        this.createTime = LocalDateTime.now();
        this.leadIds = new ArrayList<>();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getContactName() {
        return contactName;
    }

    public void setContactName(String contactName) {
        this.contactName = contactName;
    }

    public String getContactPhone() {
        return contactPhone;
    }

    public void setContactPhone(String contactPhone) {
        this.contactPhone = contactPhone;
    }

    public String getContactEmail() {
        return contactEmail;
    }

    public void setContactEmail(String contactEmail) {
        this.contactEmail = contactEmail;
    }

    public List<String> getLeadIds() {
        return leadIds;
    }

    public void setLeadIds(List<String> leadIds) {
        this.leadIds = leadIds;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public void addLeadId(String leadId) {
        if (!this.leadIds.contains(leadId)) {
            this.leadIds.add(leadId);
        }
    }
}