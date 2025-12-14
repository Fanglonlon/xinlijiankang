package com.example.springboot.dto;

import java.util.List;

public class QuestionsBulkCreateRequest {
    private List<QuestionItem> items;

    public List<QuestionItem> getItems() { return items; }
    public void setItems(List<QuestionItem> items) { this.items = items; }
}