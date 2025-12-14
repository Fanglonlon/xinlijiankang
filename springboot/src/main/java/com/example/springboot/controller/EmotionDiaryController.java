package com.example.springboot.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.springboot.entity.EmotionDiary;
import com.example.springboot.entity.User;
import com.example.springboot.service.EmotionDiaryService;
import com.example.springboot.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/diaries")
public class EmotionDiaryController {

    private final EmotionDiaryService emotionDiaryService;
    private final UserService userService;

    public EmotionDiaryController(EmotionDiaryService emotionDiaryService, UserService userService) {
        this.emotionDiaryService = emotionDiaryService;
        this.userService = userService;
    }

    // 获取当前用户的日记列表
    @GetMapping
    public ResponseEntity<?> getMyDiaries(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long userId) {
        
        Long finalUserId = userId;
        if (finalUserId == null) {
            Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            if (principal instanceof String) {
                String username = (String) principal;
                User user = userService.lambdaQuery().eq(User::getUsername, username).one();
                if (user != null) {
                    finalUserId = user.getUserId();
                }
            }
        }
        
        if (finalUserId == null) {
             return ResponseEntity.badRequest().body("无法确定用户身份，请登录或提供userId");
        }

        Page<EmotionDiary> diaryPage = new Page<>(page, size);
        LambdaQueryWrapper<EmotionDiary> query = new LambdaQueryWrapper<>();
        query.eq(EmotionDiary::getUserId, finalUserId);
        query.orderByDesc(EmotionDiary::getCreatedAt);
        
        return ResponseEntity.ok(emotionDiaryService.page(diaryPage, query));
    }
    
    @PostMapping
    public ResponseEntity<?> createDiary(@RequestBody EmotionDiary diary) {
        if (diary.getUserId() == null) {
             Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
             if (principal instanceof String) {
                 String username = (String) principal;
                 User user = userService.lambdaQuery().eq(User::getUsername, username).one();
                 if (user != null) {
                     diary.setUserId(user.getUserId());
                 }
             }
        }
        
        if (diary.getUserId() == null) {
             return ResponseEntity.badRequest().body("UserId不能为空");
        }

        diary.setCreatedAt(LocalDateTime.now());
        emotionDiaryService.save(diary);
        return ResponseEntity.ok(Map.of("message", "日记已保存", "diaryId", diary.getDiaryId()));
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteDiary(@PathVariable Long id) {
        emotionDiaryService.removeById(id);
        return ResponseEntity.ok(Map.of("message", "日记已删除"));
    }
}