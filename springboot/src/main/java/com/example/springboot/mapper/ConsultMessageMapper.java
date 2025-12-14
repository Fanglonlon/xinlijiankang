package com.example.springboot.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.springboot.entity.ConsultMessage;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ConsultMessageMapper extends BaseMapper<ConsultMessage> {
}
