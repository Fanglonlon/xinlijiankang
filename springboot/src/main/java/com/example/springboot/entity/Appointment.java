package com.example.springboot.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("appointments")
public class Appointment {
    @TableId(type = IdType.AUTO)
    private Long appointmentId;
    private Long userId;
    private Long counselorId;
    private Long scheduleId;
    private LocalDateTime appointmentTime;
    private String status; // PENDING, CONFIRMED, COMPLETED, CANCELED
    private String type; // TEXT, VOICE, VIDEO
    private LocalDateTime createdAt;
}