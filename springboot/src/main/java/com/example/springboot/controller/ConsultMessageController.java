package com.example.springboot.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.springboot.entity.ConsultMessage;
import com.example.springboot.service.ConsultMessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/consult-messages")
public class ConsultMessageController {

    @Autowired
    private ConsultMessageService consultMessageService;

    @GetMapping
    public List<ConsultMessage> getMessages(@RequestParam Long appointmentId) {
        return consultMessageService.list(new QueryWrapper<ConsultMessage>()
                .eq("appointment_id", appointmentId)
                .orderByAsc("created_at"));
    }

    @PostMapping
    public boolean sendMessage(@RequestBody ConsultMessage message) {
        message.setCreatedAt(LocalDateTime.now());
        return consultMessageService.save(message);
    }
}
