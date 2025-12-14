package com.example.springboot.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("user_answers")
public class UserAnswer {
    @TableId(type = IdType.AUTO)
    private Long answerId;
    private Long assessmentId;
    private Long questionId;
    private Integer selectedOption;
    private Integer score;
}