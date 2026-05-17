package com.leadallocation.model;

public enum LeadStatus {
    PENDING("待分配"),
    ASSIGNED("已分配"),
    FOLLOWING("跟进中"),
    CONVERTED("已转商机"),
    CLOSED("已关闭"),
    RECYCLED("已回收");

    private String displayName;

    LeadStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}