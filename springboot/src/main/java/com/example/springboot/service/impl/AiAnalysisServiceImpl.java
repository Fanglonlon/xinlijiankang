package com.example.springboot.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.springboot.entity.AiAnalysis;
import com.example.springboot.mapper.AiAnalysisMapper;
import com.example.springboot.service.AiAnalysisService;
import org.springframework.stereotype.Service;

@Service
public class AiAnalysisServiceImpl extends ServiceImpl<AiAnalysisMapper, AiAnalysis> implements AiAnalysisService {
}