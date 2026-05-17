package com.leadallocation.model;

public enum SalesLevel {
    JUNIOR("初级销售"),
    SENIOR("高级销售");

    private String displayName;

    SalesLevel(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}