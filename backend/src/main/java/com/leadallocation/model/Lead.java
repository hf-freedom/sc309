package com.leadallocation.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Lead {
    private String id;
    private String companyName;
    private String contactName;
    private String contactPhone;
    private String contactEmail;
    private LeadSource source;
    private Region region;
    private Industry industry;
    private Double estimatedAmount;
    private Integer score;
    private LeadStatus status;
    private String assignedSalesId;
    private LocalDateTime assignedTime;
    private LocalDateTime lastFollowTime;
    private LocalDateTime createTime;
    private String customerId;
    private List<String> notes;
    private String mergeFromLeadId;

    public Lead() {
        this.id = UUID.randomUUID().toString();
        this.createTime = LocalDateTime.now();
        this.status = LeadStatus.PENDING;
        this.notes = new ArrayList<>();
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

    public LeadSource getSource() {
        return source;
    }

    public void setSource(LeadSource source) {
        this.source = source;
    }

    public Region getRegion() {
        return region;
    }

    public void setRegion(Region region) {
        this.region = region;
    }

    public Industry getIndustry() {
        return industry;
    }

    public void setIndustry(Industry industry) {
        this.industry = industry;
    }

    public Double getEstimatedAmount() {
        return estimatedAmount;
    }

    public void setEstimatedAmount(Double estimatedAmount) {
        this.estimatedAmount = estimatedAmount;
    }

    public Integer getScore() {
        return score;
    }

    public void setScore(Integer score) {
        this.score = score;
    }

    public LeadStatus getStatus() {
        return status;
    }

    public void setStatus(LeadStatus status) {
        this.status = status;
    }

    public String getAssignedSalesId() {
        return assignedSalesId;
    }

    public void setAssignedSalesId(String assignedSalesId) {
        this.assignedSalesId = assignedSalesId;
    }

    public LocalDateTime getAssignedTime() {
        return assignedTime;
    }

    public void setAssignedTime(LocalDateTime assignedTime) {
        this.assignedTime = assignedTime;
    }

    public LocalDateTime getLastFollowTime() {
        return lastFollowTime;
    }

    public void setLastFollowTime(LocalDateTime lastFollowTime) {
        this.lastFollowTime = lastFollowTime;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public List<String> getNotes() {
        return notes;
    }

    public void setNotes(List<String> notes) {
        this.notes = notes;
    }

    public String getMergeFromLeadId() {
        return mergeFromLeadId;
    }

    public void setMergeFromLeadId(String mergeFromLeadId) {
        this.mergeFromLeadId = mergeFromLeadId;
    }

    public boolean isHighValue(int threshold) {
        return this.score != null && this.score >= threshold;
    }
}