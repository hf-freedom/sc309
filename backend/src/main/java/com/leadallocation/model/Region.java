package com.leadallocation.model;

public enum Region {
    BEIJING("北京", 100),
    SHANGHAI("上海", 95),
    GUANGZHOU("广州", 90),
    SHENZHEN("深圳", 90),
    HANGZHOU("杭州", 85),
    CHENGDU("成都", 80),
    WUHAN("武汉", 80),
    XIAN("西安", 75),
    OTHER("其他", 60);

    private String displayName;
    private int score;

    Region(String displayName, int score) {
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