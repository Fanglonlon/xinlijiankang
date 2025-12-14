package com.example.springboot.controller;

import com.example.springboot.service.DeepSeekService;
import com.example.springboot.service.AiChatbotSettingsService;
import com.example.springboot.entity.AiChatbotSettings;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/chat")
public class AiChatController {

    private final DeepSeekService deepSeekService;
    private final AiChatbotSettingsService settingsService;

    public AiChatController(DeepSeekService deepSeekService, AiChatbotSettingsService settingsService) {
        this.deepSeekService = deepSeekService;
        this.settingsService = settingsService;
    }

    @PostMapping("/send")
    public ResponseEntity<?> chat(@RequestBody Map<String, String> body) {
        String userMessage = body.get("message");
        if (userMessage == null || userMessage.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("message", "内容不能为空"));
        }

        // 获取启用的配置
        AiChatbotSettings settings = settingsService.lambdaQuery()
                .eq(AiChatbotSettings::getEnabled, true)
                .one();
        
        String systemPrompt = (settings != null) ? settings.getSystemPrompt() : null;
        String model = (settings != null) ? settings.getModel() : "deepseek-chat";
        Double temperature = (settings != null && settings.getTemperature() != null) ? settings.getTemperature().doubleValue() : 0.7;
        Double topP = (settings != null && settings.getTopP() != null) ? settings.getTopP().doubleValue() : 1.0;
        Integer maxTokens = (settings != null) ? settings.getMaxTokens() : 1024;

        String reply = deepSeekService.chat(systemPrompt, userMessage, model, temperature, topP, maxTokens);
        return ResponseEntity.ok(Map.of("reply", reply));
    }
}