package com.example.springboot.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.springboot.entity.CounselorSchedule;
import com.example.springboot.mapper.CounselorScheduleMapper;
import com.example.springboot.service.CounselorScheduleService;
import org.springframework.stereotype.Service;

@Service
public class CounselorScheduleServiceImpl extends ServiceImpl<CounselorScheduleMapper, CounselorSchedule> implements CounselorScheduleService {
}