package com.example.springboot.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.springboot.entity.Article;
import com.example.springboot.service.ArticleService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/articles")
public class ArticlePublicController {

    private final ArticleService articleService;

    public ArticlePublicController(ArticleService articleService) {
        this.articleService = articleService;
    }

    /**
     * 学生端公共文章列表
     * 支持：按标题模糊查询；按类别（NEWS/ANNOUNCEMENT）基于tags推断；强制只返回PUBLISHED
     */
    @GetMapping
    public ResponseEntity<List<Article>> list(
            @RequestParam(value = "title", required = false) String title,
            @RequestParam(value = "category", required = false) String category
    ) {
        LambdaQueryWrapper<Article> wrapper = new LambdaQueryWrapper<>();
        // 仅返回已发布
        wrapper.eq(Article::getStatus, "PUBLISHED");
        if (title != null && !title.trim().isEmpty()) {
            wrapper.like(Article::getTitle, title.trim());
        }
        if (category != null && !category.trim().isEmpty()) {
            String c = category.trim().toUpperCase();
            // 基于 tags 字段进行匹配（兼容中英文关键字）
            if ("NEWS".equals(c)) {
                wrapper.and(w -> w.like(Article::getTags, "news")
                        .or().like(Article::getTags, "NEWS")
                        .or().like(Article::getTags, "新闻"));
            } else if ("ANNOUNCEMENT".equals(c)) {
                wrapper.and(w -> w.like(Article::getTags, "announcement")
                        .or().like(Article::getTags, "ANNOUNCEMENT")
                        .or().like(Article::getTags, "公告"));
            }
        }
        List<Article> list = articleService.list(wrapper.orderByDesc(Article::getCreatedAt));
        return ResponseEntity.ok(list);
    }
}