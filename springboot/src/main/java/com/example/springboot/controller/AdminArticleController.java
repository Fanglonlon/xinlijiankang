package com.example.springboot.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.springboot.dto.ArticleRequest;
import com.example.springboot.entity.Article;
import com.example.springboot.service.ArticleService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/admin/articles")
public class AdminArticleController {

    private final ArticleService articleService;

    public AdminArticleController(ArticleService articleService) {
        this.articleService = articleService;
    }

    // 查询文章，支持按标题和状态筛选
    @GetMapping
    public ResponseEntity<List<Article>> list(@RequestParam(value = "title", required = false) String title,
                                              @RequestParam(value = "status", required = false) String status) {
        LambdaQueryWrapper<Article> wrapper = new LambdaQueryWrapper<>();
        if (title != null && !title.trim().isEmpty()) {
            wrapper.like(Article::getTitle, title.trim());
        }
        if (status != null && !status.trim().isEmpty()) {
            wrapper.eq(Article::getStatus, status.trim().toUpperCase());
        }
        List<Article> list = articleService.list(wrapper.orderByDesc(Article::getCreatedAt));
        return ResponseEntity.ok(list);
    }

    // 创建文章
    @PostMapping
    public ResponseEntity<Article> create(@RequestBody ArticleRequest req) {
        Article a = new Article();
        a.setTitle(req.getTitle());
        a.setSummary(req.getSummary());
        a.setContent(req.getContent());
        a.setTags(req.getTags());
        a.setStatus(req.getStatus() == null ? "DRAFT" : req.getStatus().trim().toUpperCase());
        a.setCreatedAt(LocalDateTime.now());
        a.setUpdatedAt(LocalDateTime.now());
        boolean ok = articleService.save(a);
        return ok ? ResponseEntity.ok(a) : ResponseEntity.badRequest().build();
    }

    // 更新文章
    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable("id") Long id, @RequestBody ArticleRequest req) {
        Article existing = articleService.getById(id);
        if (existing == null) {
            return ResponseEntity.notFound().build();
        }
        if (req.getTitle() != null) existing.setTitle(req.getTitle());
        if (req.getSummary() != null) existing.setSummary(req.getSummary());
        if (req.getContent() != null) existing.setContent(req.getContent());
        if (req.getTags() != null) existing.setTags(req.getTags());
        if (req.getStatus() != null) existing.setStatus(req.getStatus().trim().toUpperCase());
        existing.setUpdatedAt(LocalDateTime.now());
        boolean ok = articleService.updateById(existing);
        return ok ? ResponseEntity.ok(existing) : ResponseEntity.badRequest().build();
    }

    // 删除文章
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable("id") Long id) {
        boolean ok = articleService.removeById(id);
        return ok ? ResponseEntity.ok().build() : ResponseEntity.badRequest().build();
    }
}