package com.leadallocation.model;

import java.util.List;

public class ScanResult {
    private List<Lead> recycledLeads;
    private List<Lead> expiringSoonLeads;
    private List<Lead> highValueLeads;
    private int totalLeads;
    private String scanTime;

    public List<Lead> getRecycledLeads() {
        return recycledLeads;
    }

    public void setRecycledLeads(List<Lead> recycledLeads) {
        this.recycledLeads = recycledLeads;
    }

    public List<Lead> getExpiringSoonLeads() {
        return expiringSoonLeads;
    }

    public void setExpiringSoonLeads(List<Lead> expiringSoonLeads) {
        this.expiringSoonLeads = expiringSoonLeads;
    }

    public List<Lead> getHighValueLeads() {
        return highValueLeads;
    }

    public void setHighValueLeads(List<Lead> highValueLeads) {
        this.highValueLeads = highValueLeads;
    }

    public int getTotalLeads() {
        return totalLeads;
    }

    public void setTotalLeads(int totalLeads) {
        this.totalLeads = totalLeads;
    }

    public String getScanTime() {
        return scanTime;
    }

    public void setScanTime(String scanTime) {
        this.scanTime = scanTime;
    }
}