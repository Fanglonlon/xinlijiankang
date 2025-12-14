package com.example.springboot.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.springboot.entity.AiChatLog;
import com.example.springboot.mapper.AiChatLogMapper;
import com.example.springboot.service.AiChatLogService;
import org.springframework.stereotype.Service;

@Service
public class AiChatLogServiceImpl extends ServiceImpl<AiChatLogMapper, AiChatLog> implements AiChatLogService {
}