package com.example.springboot.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("questionnaires")
public class Questionnaire {
    @TableId(type = IdType.AUTO)
    private Long questionnaireId;
    private String title;
    private String description;
    private String type; // PHQ9, GAD7, SCL90, OTHER
    private String scoringRules;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}