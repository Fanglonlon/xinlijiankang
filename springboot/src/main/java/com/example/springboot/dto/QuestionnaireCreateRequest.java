package com.example.springboot.dto;

public class QuestionnaireCreateRequest {
    private String title;
    private String description;
    private String type; // PHQ9/GAD7/SCL90/OTHER
    private String scoringRules;

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getScoringRules() { return scoringRules; }
    public void setScoringRules(String scoringRules) { this.scoringRules = scoringRules; }
}