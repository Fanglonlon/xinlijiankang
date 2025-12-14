package com.example.springboot.dto;

import java.util.List;

public class QuestionItem {
    private Integer sequence;
    private String content;
    private List<String> options; // 简单选项文本
    private String category;
    private Boolean isReverse;

    public Integer getSequence() { return sequence; }
    public void setSequence(Integer sequence) { this.sequence = sequence; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public List<String> getOptions() { return options; }
    public void setOptions(List<String> options) { this.options = options; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public Boolean getIsReverse() { return isReverse; }
    public void setIsReverse(Boolean isReverse) { this.isReverse = isReverse; }
}
