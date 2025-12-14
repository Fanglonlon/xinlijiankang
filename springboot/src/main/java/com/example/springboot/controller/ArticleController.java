package com.example.springboot.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.springboot.entity.Article;
import com.example.springboot.service.ArticleService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/articles")
public class ArticleController {

    private final ArticleService articleService;

    public ArticleController(ArticleService articleService) {
        this.articleService = articleService;
    }

    // 获取文章列表（分页 + 搜索）
    @GetMapping
    public ResponseEntity<?> getArticles(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String status) {
        
        Page<Article> articlePage = new Page<>(page, size);
        QueryWrapper<Article> queryWrapper = new QueryWrapper<>();
        
        if (title != null && !title.isEmpty()) {
            queryWrapper.like("title", title);
        }
        if (status != null && !status.isEmpty()) {
            queryWrapper.eq("status", status);
        }
        
        queryWrapper.orderByDesc("created_at");
        
        return ResponseEntity.ok(articleService.page(articlePage, queryWrapper));
    }

    // 获取单篇文章详情
    @GetMapping("/{id}")
    public ResponseEntity<?> getArticle(@PathVariable Long id) {
        Article article = articleService.getById(id);
        if (article == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(article);
    }

    // 创建文章
    @PostMapping
    public ResponseEntity<?> createArticle(@RequestBody Article article) {
        article.setCreatedAt(LocalDateTime.now());
        article.setUpdatedAt(LocalDateTime.now());
        if (article.getStatus() == null) {
            article.setStatus("DRAFT");
        }
        boolean saved = articleService.save(article);
        if (saved) {
            return ResponseEntity.ok(article);
        }
        return ResponseEntity.badRequest().body("Failed to create article");
    }

    // 更新文章
    @PutMapping("/{id}")
    public ResponseEntity<?> updateArticle(@PathVariable Long id, @RequestBody Article article) {
        Article existing = articleService.getById(id);
        if (existing == null) {
            return ResponseEntity.notFound().build();
        }
        
        article.setArticleId(id);
        article.setUpdatedAt(LocalDateTime.now());
        // Keep original creation time
        article.setCreatedAt(existing.getCreatedAt());
        
        boolean updated = articleService.updateById(article);
        if (updated) {
            return ResponseEntity.ok(article);
        }
        return ResponseEntity.badRequest().body("Failed to update article");
    }

    // 删除文章
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteArticle(@PathVariable Long id) {
        boolean removed = articleService.removeById(id);
        if (removed) {
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }
}
