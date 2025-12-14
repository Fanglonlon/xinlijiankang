package com.example.springboot.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("user_assessments")
public class UserAssessment {
    @TableId(type = IdType.AUTO)
    private Long assessmentId;
    private Long userId;
    private Long questionnaireId;
    private Integer score;
    private String resultDescription;
    private LocalDateTime createdAt;
}