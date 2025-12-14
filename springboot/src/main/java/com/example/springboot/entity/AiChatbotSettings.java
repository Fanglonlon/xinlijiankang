package com.example.springboot.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("ai_chatbot_settings")
public class AiChatbotSettings {
    @TableId(type = IdType.AUTO)
    private Long settingId;
    private String model;
    private String systemPrompt;
    private BigDecimal temperature;
    private BigDecimal topP;
    private Integer maxTokens;
    private Boolean enabled;
    private LocalDateTime updatedAt;
}