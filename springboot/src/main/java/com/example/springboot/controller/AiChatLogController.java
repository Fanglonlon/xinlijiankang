package com.example.springboot.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.springboot.entity.AiChatLog;
import com.example.springboot.service.AiChatLogService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chat/logs")
public class AiChatLogController {

    private final AiChatLogService chatLogService;

    public AiChatLogController(AiChatLogService chatLogService) {
        this.chatLogService = chatLogService;
    }

    // 获取用户的聊天记录
    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getUserChatLogs(@PathVariable Long userId) {
        QueryWrapper<AiChatLog> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        queryWrapper.orderByAsc("created_at"); // 按时间顺序显示
        return ResponseEntity.ok(chatLogService.list(queryWrapper));
    }

    // 删除单条聊天记录
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteChatLog(@PathVariable Long id) {
        boolean removed = chatLogService.removeById(id);
        if (removed) {
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }
    
    // 清空用户的聊天记录
    @DeleteMapping("/user/{userId}")
    public ResponseEntity<?> clearUserChatLogs(@PathVariable Long userId) {
        QueryWrapper<AiChatLog> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        boolean removed = chatLogService.remove(queryWrapper);
        if (removed) {
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.ok().build(); // Even if nothing removed, return ok
    }
}
