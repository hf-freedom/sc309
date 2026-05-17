package com.leadallocation.model;

public enum Industry {
    FINANCE("金融", 100),
    INTERNET("互联网", 95),
    REAL_ESTATE("房地产", 90),
    MANUFACTURING("制造业", 85),
    EDUCATION("教育", 80),
    HEALTHCARE("医疗健康", 85),
    RETAIL("零售", 75),
    LOGISTICS("物流", 70),
    OTHER("其他", 60);

    private String displayName;
    private int score;

    Industry(String displayName, int score) {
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