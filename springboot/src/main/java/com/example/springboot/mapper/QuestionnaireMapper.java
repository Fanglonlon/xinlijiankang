package com.example.springboot.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.springboot.entity.Questionnaire;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface QuestionnaireMapper extends BaseMapper<Questionnaire> {
}