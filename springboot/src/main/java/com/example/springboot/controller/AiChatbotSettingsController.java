package com.example.springboot.controller;

import com.example.springboot.entity.AiChatbotSettings;
import com.example.springboot.service.AiChatbotSettingsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/admin/chatbot/settings")
public class AiChatbotSettingsController {

    private final AiChatbotSettingsService settingsService;

    public AiChatbotSettingsController(AiChatbotSettingsService settingsService) {
        this.settingsService = settingsService;
    }

    // 获取所有设置
    @GetMapping
    public ResponseEntity<?> getAllSettings() {
        return ResponseEntity.ok(settingsService.list());
    }

    // 获取当前启用的设置
    @GetMapping("/active")
    public ResponseEntity<?> getActiveSetting() {
        List<AiChatbotSettings> settings = settingsService.lambdaQuery()
                .eq(AiChatbotSettings::getEnabled, true)
                .list();
        if (settings.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(settings.get(0));
    }

    // 创建设置
    @PostMapping
    public ResponseEntity<?> createSetting(@RequestBody AiChatbotSettings setting) {
        setting.setUpdatedAt(LocalDateTime.now());
        boolean saved = settingsService.save(setting);
        if (saved) {
            return ResponseEntity.ok(setting);
        }
        return ResponseEntity.badRequest().body("Failed to create setting");
    }

    // 更新设置
    @PutMapping("/{id}")
    public ResponseEntity<?> updateSetting(@PathVariable Long id, @RequestBody AiChatbotSettings setting) {
        setting.setSettingId(id);
        setting.setUpdatedAt(LocalDateTime.now());
        boolean updated = settingsService.updateById(setting);
        if (updated) {
            return ResponseEntity.ok(setting);
        }
        return ResponseEntity.notFound().build();
    }

    // 删除设置
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteSetting(@PathVariable Long id) {
        boolean removed = settingsService.removeById(id);
        if (removed) {
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }
}
