package com.example.springboot.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.springboot.dto.UserUpdateRequest;
import com.example.springboot.entity.User;
import com.example.springboot.service.UserService;
import com.example.springboot.util.JwtUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/user")
public class UserSelfController {

    private final UserService userService;

    public UserSelfController(UserService userService) {
        this.userService = userService;
    }

    // 获取当前登录用户信息
    @GetMapping("/me")
    public ResponseEntity<?> getMe(@RequestHeader(value = "Authorization", required = false) String authorization) {
        Long userId = JwtUtils.getUserIdFromToken(authorization);
        if (userId == null) {
            Map<String, Object> body = new HashMap<>();
            body.put("message", "未授权或令牌无效");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(body);
        }
        User user = userService.getById(userId);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        // 避免泄露密码
        user.setPassword(null);
        return ResponseEntity.ok(user);
    }

    // 更新当前登录用户的个人信息（不包含密码、角色、激活状态）
    @PutMapping("/me")
    public ResponseEntity<?> updateMe(@RequestHeader(value = "Authorization", required = false) String authorization,
                                      @RequestBody UserUpdateRequest req) {
        Long userId = JwtUtils.getUserIdFromToken(authorization);
        if (userId == null) {
            Map<String, Object> body = new HashMap<>();
            body.put("message", "未授权或令牌无效");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(body);
        }
        User existing = userService.getById(userId);
        if (existing == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        // 唯一性校验：邮箱、手机号
        if (req.getEmail() != null && !req.getEmail().trim().isEmpty()) {
            long emailDup = userService.count(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<User>()
                    .eq(User::getEmail, req.getEmail().trim())
                    .ne(User::getUserId, userId));
            if (emailDup > 0) {
                Map<String, Object> body = new HashMap<>();
                body.put("message", "邮箱已被占用");
                return ResponseEntity.status(HttpStatus.CONFLICT).body(body);
            }
        }
        if (req.getPhone() != null && !req.getPhone().trim().isEmpty()) {
            long phoneDup = userService.count(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<User>()
                    .eq(User::getPhone, req.getPhone().trim())
                    .ne(User::getUserId, userId));
            if (phoneDup > 0) {
                Map<String, Object> body = new HashMap<>();
                body.put("message", "手机号已被占用");
                return ResponseEntity.status(HttpStatus.CONFLICT).body(body);
            }
        }

        // 业务校验：邮箱格式、手机号格式、年龄范围、性别枚举、头像URL
        if (req.getEmail() != null && !req.getEmail().trim().isEmpty()) {
            String email = req.getEmail().trim();
            if (!email.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
                Map<String, Object> body = new HashMap<>();
                body.put("message", "邮箱格式不正确");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
            }
        }
        if (req.getPhone() != null && !req.getPhone().trim().isEmpty()) {
            String phone = req.getPhone().trim();
            // 兼容中国大陆手机号或7-20位数字
            if (!(phone.matches("^1[3-9]\\d{9}$") || phone.matches("^\\d{7,20}$"))) {
                Map<String, Object> body = new HashMap<>();
                body.put("message", "手机号格式不正确");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
            }
        }
        if (req.getAge() != null) {
            Integer age = req.getAge();
            if (age < 0 || age > 120) {
                Map<String, Object> body = new HashMap<>();
                body.put("message", "年龄范围不合法");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
            }
        }
        if (req.getGender() != null && !req.getGender().trim().isEmpty()) {
            String g = req.getGender().trim().toUpperCase();
            if (!("MALE".equals(g) || "FEMALE".equals(g) || "OTHER".equals(g))) {
                Map<String, Object> body = new HashMap<>();
                body.put("message", "性别取值不合法");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
            }
        }
        if (req.getAvatarUrl() != null && !req.getAvatarUrl().trim().isEmpty()) {
            String url = req.getAvatarUrl().trim();
            if (url.length() > 512 || !(url.startsWith("http://") || url.startsWith("https://"))) {
                Map<String, Object> body = new HashMap<>();
                body.put("message", "头像URL不合法");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
            }
        }

        // 允许更新的字段
        if (req.getNickname() != null) existing.setNickname(req.getNickname());
        if (req.getEmail() != null) existing.setEmail(req.getEmail());
        if (req.getPhone() != null) existing.setPhone(req.getPhone());
        if (req.getAge() != null) existing.setAge(req.getAge());
        if (req.getGender() != null) existing.setGender(req.getGender());
        if (req.getOccupation() != null) existing.setOccupation(req.getOccupation());
        if (req.getAvatarUrl() != null) existing.setAvatarUrl(req.getAvatarUrl());
        // 不允许更新：角色、激活状态、用户名、密码

        existing.setUpdatedAt(java.time.LocalDateTime.now());
        boolean ok = userService.updateById(existing);
        if (!ok) {
            return ResponseEntity.badRequest().build();
        }
        existing.setPassword(null);
        return ResponseEntity.ok(existing);
    }
}