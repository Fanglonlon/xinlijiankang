package com.example.springboot.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.springboot.entity.AiAnalysis;
import com.example.springboot.service.AiAnalysisService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/analysis")
public class AiAnalysisController {

    private final AiAnalysisService analysisService;

    public AiAnalysisController(AiAnalysisService analysisService) {
        this.analysisService = analysisService;
    }

    // 获取用户的分析记录
    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getUserAnalysis(@PathVariable Long userId) {
        QueryWrapper<AiAnalysis> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        queryWrapper.orderByDesc("created_at");
        return ResponseEntity.ok(analysisService.list(queryWrapper));
    }

    // 获取分析详情
    @GetMapping("/{id}")
    public ResponseEntity<?> getAnalysis(@PathVariable Long id) {
        AiAnalysis analysis = analysisService.getById(id);
        if (analysis == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(analysis);
    }

    // 创建分析记录
    @PostMapping
    public ResponseEntity<?> createAnalysis(@RequestBody AiAnalysis analysis) {
        analysis.setCreatedAt(LocalDateTime.now());
        boolean saved = analysisService.save(analysis);
        if (saved) {
            return ResponseEntity.ok(analysis);
        }
        return ResponseEntity.badRequest().body("Failed to create analysis");
    }
    
    // 删除分析记录
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteAnalysis(@PathVariable Long id) {
        boolean removed = analysisService.removeById(id);
        if (removed) {
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }
}
