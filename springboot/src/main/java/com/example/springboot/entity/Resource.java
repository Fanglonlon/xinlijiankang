package com.example.springboot.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("resources")
public class Resource {
    @TableId(type = IdType.AUTO)
    private Long resourceId;
    private String title;
    private String type; // ARTICLE, AUDIO, VIDEO, EXERCISE
    private String contentUrl;
    private String description;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}