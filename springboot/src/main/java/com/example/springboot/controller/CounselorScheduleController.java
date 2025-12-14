package com.example.springboot.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.springboot.entity.CounselorSchedule;
import com.example.springboot.service.CounselorScheduleService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/schedules")
public class CounselorScheduleController {

    private final CounselorScheduleService scheduleService;

    public CounselorScheduleController(CounselorScheduleService scheduleService) {
        this.scheduleService = scheduleService;
    }

    // 获取排班列表
    @GetMapping
    public ResponseEntity<?> getSchedules(
            @RequestParam(required = false) Long counselorId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end) {
        
        QueryWrapper<CounselorSchedule> queryWrapper = new QueryWrapper<>();
        
        if (counselorId != null) {
            queryWrapper.eq("counselor_id", counselorId);
        }
        if (status != null && !status.isEmpty()) {
            queryWrapper.eq("status", status);
        }
        if (start != null) {
            queryWrapper.ge("start_time", start);
        }
        if (end != null) {
            queryWrapper.le("end_time", end);
        }
        
        queryWrapper.orderByAsc("start_time");
        
        return ResponseEntity.ok(scheduleService.list(queryWrapper));
    }

    // 创建排班
    @PostMapping
    public ResponseEntity<?> createSchedule(@RequestBody CounselorSchedule schedule) {
        if (schedule.getStatus() == null) {
            schedule.setStatus("AVAILABLE");
        }
        boolean saved = scheduleService.save(schedule);
        if (saved) {
            return ResponseEntity.ok(schedule);
        }
        return ResponseEntity.badRequest().body("Failed to create schedule");
    }

    // 更新排班
    @PutMapping("/{id}")
    public ResponseEntity<?> updateSchedule(@PathVariable Long id, @RequestBody CounselorSchedule schedule) {
        schedule.setScheduleId(id);
        boolean updated = scheduleService.updateById(schedule);
        if (updated) {
            return ResponseEntity.ok(schedule);
        }
        return ResponseEntity.notFound().build();
    }

    // 删除排班
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteSchedule(@PathVariable Long id) {
        boolean removed = scheduleService.removeById(id);
        if (removed) {
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }
}
