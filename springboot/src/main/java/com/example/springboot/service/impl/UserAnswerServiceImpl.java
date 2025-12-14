package com.example.springboot.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.springboot.entity.UserAnswer;
import com.example.springboot.mapper.UserAnswerMapper;
import com.example.springboot.service.UserAnswerService;
import org.springframework.stereotype.Service;

@Service
public class UserAnswerServiceImpl extends ServiceImpl<UserAnswerMapper, UserAnswer> implements UserAnswerService {
}