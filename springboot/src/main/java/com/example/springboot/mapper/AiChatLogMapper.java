package com.example.springboot.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.springboot.entity.AiChatLog;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AiChatLogMapper extends BaseMapper<AiChatLog> {
}