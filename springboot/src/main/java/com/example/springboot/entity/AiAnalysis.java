package com.example.springboot.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.Map;

@Data
@TableName(value = "ai_analysis", autoResultMap = true)
public class AiAnalysis {
    @TableId(type = IdType.AUTO)
    private Long analysisId;
    private Long userId;
    private Long chatId;
    
    @TableField(typeHandler = JacksonTypeHandler.class)
    private Map<String, Object> emotionScore;
    
    private String riskLevel; // LOW, MEDIUM, HIGH
    private String feedback;
    private LocalDateTime createdAt;
}