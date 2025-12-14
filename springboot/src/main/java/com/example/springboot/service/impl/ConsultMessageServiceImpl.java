package com.example.springboot.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.springboot.entity.ConsultMessage;
import com.example.springboot.mapper.ConsultMessageMapper;
import com.example.springboot.service.ConsultMessageService;
import org.springframework.stereotype.Service;

@Service
public class ConsultMessageServiceImpl extends ServiceImpl<ConsultMessageMapper, ConsultMessage> implements ConsultMessageService {
}
