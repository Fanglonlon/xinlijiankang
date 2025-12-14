package com.example.springboot.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.springboot.entity.UserAssessment;
import com.example.springboot.mapper.UserAssessmentMapper;
import com.example.springboot.service.UserAssessmentService;
import org.springframework.stereotype.Service;

@Service
public class UserAssessmentServiceImpl extends ServiceImpl<UserAssessmentMapper, UserAssessment> implements UserAssessmentService {
}