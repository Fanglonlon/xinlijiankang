package com.example.springboot.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.springboot.entity.EmotionDiary;
import com.example.springboot.mapper.EmotionDiaryMapper;
import com.example.springboot.service.EmotionDiaryService;
import org.springframework.stereotype.Service;

@Service
public class EmotionDiaryServiceImpl extends ServiceImpl<EmotionDiaryMapper, EmotionDiary> implements EmotionDiaryService {
}