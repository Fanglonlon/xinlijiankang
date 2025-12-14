package com.example.springboot.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.springboot.entity.AiChatbotSettings;
import com.example.springboot.mapper.AiChatbotSettingsMapper;
import com.example.springboot.service.AiChatbotSettingsService;
import org.springframework.stereotype.Service;

@Service
public class AiChatbotSettingsServiceImpl extends ServiceImpl<AiChatbotSettingsMapper, AiChatbotSettings> implements AiChatbotSettingsService {
}