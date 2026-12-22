package com.stylesync.dto.recommendation;

public class RecommendationRequest {

    private String occasion;
    private String style;
    private String color;
    private String season;
    private String keyword;
    private int limit = 6;

    public String getOccasion() { return occasion; }
    public void setOccasion(String occasion) { this.occasion = occasion; }

    public String getStyle() { return style; }
    public void setStyle(String style) { this.style = style; }

    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }

    public String getSeason() { return season; }
    public void setSeason(String season) { this.season = season; }

    public String getKeyword() { return keyword; }
    public void setKeyword(String keyword) { this.keyword = keyword; }

    public int getLimit() { return limit; }
    public void setLimit(int limit) { this.limit = limit; }
}
