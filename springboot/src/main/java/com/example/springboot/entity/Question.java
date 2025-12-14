package com.example.springboot.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.Data;
import java.util.List;

@Data
@TableName(value = "questions", autoResultMap = true)
public class Question {
    @TableId(type = IdType.AUTO)
    private Long questionId;
    private Long questionnaireId;
    private String content;
    
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> options;
    
    private String category;
    private Boolean isReverse;
    private Integer sequence;
}