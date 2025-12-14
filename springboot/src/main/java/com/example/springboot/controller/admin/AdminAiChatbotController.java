package com.example.springboot.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.springboot.entity.AiChatbotSettings;
import com.example.springboot.mapper.AiChatbotSettingsMapper;
import com.example.springboot.service.DeepSeekService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/admin/ai-chatbot")
public class AdminAiChatbotController {

    @Autowired
    private AiChatbotSettingsMapper settingsMapper;

    @Autowired
    private DeepSeekService deepSeekService;

    @GetMapping("/settings")
    public AiChatbotSettings getSettings() {
        AiChatbotSettings s = settingsMapper.selectById(1L);
        if (s == null) {
            s = new AiChatbotSettings();
            s.setSettingId(1L);
            s.setModel("deepseek-chat");
            s.setTemperature(BigDecimal.valueOf(0.7));
            s.setTopP(BigDecimal.valueOf(1.0));
            s.setMaxTokens(1024);
            s.setEnabled(true);
            s.setSystemPrompt("你是一名心理健康助理，提供同理心支持与循证建议，遇到高风险内容时建议立即寻求专业帮助，不进行医疗诊断或开药。");
            settingsMapper.insert(s);
        }
        return s;
    }

    @PutMapping("/settings")
    public AiChatbotSettings saveSettings(@RequestBody AiChatbotSettings settings) {
        if (settings.getSettingId() == null) settings.setSettingId(1L);
        AiChatbotSettings existing = settingsMapper.selectById(1L);
        if (existing == null) {
            settingsMapper.insert(settings);
        } else {
            settingsMapper.updateById(settings);
        }
        return settingsMapper.selectById(1L);
    }

    public static class ChatReq {
        public String message;
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
    }

    @PostMapping("/test")
    public Map<String, Object> testChat(@RequestBody ChatReq req) {
        AiChatbotSettings s = settingsMapper.selectById(1L);
        if (s == null || Boolean.FALSE.equals(s.getEnabled())) {
            Map<String, Object> r = new HashMap<>();
            r.put("reply", "AI 聊天机器人未启用或未配置。");
            return r;
        }
        String reply = deepSeekService.chat(
                s.getSystemPrompt(),
                req.getMessage(),
                s.getModel(),
                s.getTemperature() != null ? s.getTemperature().doubleValue() : 0.7,
                s.getTopP() != null ? s.getTopP().doubleValue() : 1.0,
                s.getMaxTokens()
        );
        Map<String, Object> res = new HashMap<>();
        res.put("reply", reply);
        return res;
    }
}