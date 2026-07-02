package com.mbc.helpdesk.dto;

public class SourceDto {
    private String title;
    private String department;
    private String excerpt;
    private double score;

    public SourceDto(String title, String department, String excerpt, double score) {
        this.title = title;
        this.department = department;
        this.excerpt = excerpt;
        this.score = score;
    }

    public String getTitle() {
        return title;
    }

    public String getDepartment() {
        return department;
    }

    public String getExcerpt() {
        return excerpt;
    }

    public double getScore() {
        return score;
    }
}
