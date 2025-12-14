package com.example.springboot.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.springboot.entity.AiChatbotSettings;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AiChatbotSettingsMapper extends BaseMapper<AiChatbotSettings> {
}