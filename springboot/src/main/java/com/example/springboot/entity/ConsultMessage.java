package com.example.springboot.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("consult_messages")
public class ConsultMessage {
    @TableId(type = IdType.AUTO)
    private Long messageId;
    private Long appointmentId;
    private Long senderId;
    private String content;
    private LocalDateTime createdAt;
}
