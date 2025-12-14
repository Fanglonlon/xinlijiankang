package com.example.springboot.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.springboot.dto.LoginRequest;
import com.example.springboot.dto.RegisterRequest;
import com.example.springboot.entity.User;
import com.example.springboot.service.UserService;
import com.example.springboot.util.JwtUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;

    public AuthController(UserService userService, PasswordEncoder passwordEncoder) {
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
    }

    // 规范化角色输入：支持 USER/学生、COUNSELOR/咨询师、ADMIN/管理员；默认 USER
    private String normalizeRole(String role) {
        if (role == null || role.trim().isEmpty()) {
            return "USER";
        }
        String trimmed = role.trim();
        String r = trimmed.toUpperCase();
        if ("COUNSELOR".equals(r) || "咨询师".equals(trimmed)) {
            return "COUNSELOR";
        }
        if ("ADMIN".equals(r) || "管理员".equals(trimmed)) {
            return "ADMIN";
        }
        // 支持中文“学生”映射到 USER
        if ("学生".equals(trimmed)) {
            return "USER";
        }
        return "USER";
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest req) {
        User user = new User();
        user.setUsername(req.getUsername());
        user.setPassword(req.getPassword()); // 将在service中加密
        user.setEmail(req.getEmail());
        user.setPhone(req.getPhone());
        user.setNickname(req.getNickname());
        // 使用前端选择的身份进行注册
        user.setRole(normalizeRole(req.getRole()));
        boolean ok = userService.register(user);
        if (!ok) {
            Map<String, Object> body = new HashMap<>();
            body.put("message", "用户名/邮箱/手机号已存在");
            return ResponseEntity.status(HttpStatus.CONFLICT).body(body);
        }
        Map<String, Object> body = new HashMap<>();
        body.put("message", "注册成功");
        return ResponseEntity.ok(body);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest req) {
        User user = userService.getOne(new LambdaQueryWrapper<User>().eq(User::getUsername, req.getUsername()));
        if (user == null || Boolean.FALSE.equals(user.getIsActive())) {
            Map<String, Object> body = new HashMap<>();
            body.put("message", "用户不存在或未激活");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(body);
        }
        if (!passwordEncoder.matches(req.getPassword(), user.getPassword())) {
            Map<String, Object> body = new HashMap<>();
            body.put("message", "用户名或密码错误");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(body);
        }
        // 校验登录时选择的身份与账号实际身份是否一致
        String selectedRole = normalizeRole(req.getRole());
        if (!selectedRole.equalsIgnoreCase(user.getRole())) {
            Map<String, Object> body = new HashMap<>();
            body.put("message", "请选择正确的身份");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(body);
        }

        String token = JwtUtils.generateToken(user.getUserId(), user.getUsername(), user.getRole());
        Map<String, Object> body = new HashMap<>();
        body.put("token", token);
        // 前端判断是小写，这里返回小写角色
        body.put("role", user.getRole() == null ? "user" : user.getRole().toLowerCase());
        body.put("userId", user.getUserId());
        body.put("username", user.getUsername());
        body.put("nickname", user.getNickname());
        body.put("avatarUrl", user.getAvatarUrl());
        return ResponseEntity.ok(body);
    }
}