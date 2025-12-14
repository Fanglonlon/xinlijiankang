package com.example.springboot.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("articles")
public class Article {
    @TableId(type = IdType.AUTO)
    private Long articleId;
    private String title;
    private String summary;
    private String content;
    private String tags;
    private String status; // DRAFT, PUBLISHED
    private Long authorId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}