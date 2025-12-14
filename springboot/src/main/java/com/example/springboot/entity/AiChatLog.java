package com.example.springboot.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("ai_chat_logs")
public class AiChatLog {
    @TableId(type = IdType.AUTO)
    private Long chatId;
    private Long userId;
    private String message;
    private Boolean isUserMessage;
    private LocalDateTime createdAt;
}