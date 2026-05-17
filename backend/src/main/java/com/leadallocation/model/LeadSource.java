package com.leadallocation.model;

public enum LeadSource {
    OFFICIAL_WEBSITE("官网", 100),
    REFERRAL("转介绍", 90),
    EXHIBITION("展会", 80),
    BAIDU_AD("百度广告", 75),
    SOCIAL_MEDIA("社交媒体", 70),
    TELEMARKETING("电话营销", 60),
    OTHER("其他", 50);

    private String displayName;
    private int score;

    LeadSource(String displayName, int score) {
        this.displayName = displayName;
        this.score = score;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getScore() {
        return score;
    }
}