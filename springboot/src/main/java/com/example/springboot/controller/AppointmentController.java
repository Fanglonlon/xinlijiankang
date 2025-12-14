package com.example.springboot.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.springboot.entity.Appointment;
import com.example.springboot.service.AppointmentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @GetMapping
    public ResponseEntity<?> getAppointments(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Long counselorId) {
        LambdaQueryWrapper<Appointment> query = new LambdaQueryWrapper<>();
        if (userId != null) {
            query.eq(Appointment::getUserId, userId);
        }
        if (counselorId != null) {
            query.eq(Appointment::getCounselorId, counselorId);
        }
        query.orderByDesc(Appointment::getAppointmentTime);
        
        Page<Appointment> result = appointmentService.page(new Page<>(page, size), query);
        return ResponseEntity.ok(result);
    }

    @PostMapping
    public ResponseEntity<?> createAppointment(@RequestBody Appointment appointment) {
        appointment.setCreatedAt(LocalDateTime.now());
        appointment.setStatus("PENDING");
        appointmentService.save(appointment);
        return ResponseEntity.ok(Map.of("message", "预约已提交", "id", appointment.getAppointmentId()));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        String status = body.get("status");
        Appointment apt = appointmentService.getById(id);
        if (apt != null) {
            apt.setStatus(status);
            appointmentService.updateById(apt);
            return ResponseEntity.ok(Map.of("message", "状态已更新"));
        }
        return ResponseEntity.notFound().build();
    }
}