package com.example.springboot.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.springboot.dto.UserUpdateRequest;
import com.example.springboot.entity.User;
import com.example.springboot.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin")
public class AdminController {

    private final UserService userService;

    public AdminController(UserService userService) {
        this.userService = userService;
    }

    // 列出用户，可选按角色/用户名筛选
    @GetMapping("/users")
    public ResponseEntity<List<User>> listUsers(@RequestParam(value = "role", required = false) String role,
                                                @RequestParam(value = "username", required = false) String username) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (role != null && !role.trim().isEmpty()) {
            wrapper.eq(User::getRole, role.trim().toUpperCase());
        }
        if (username != null && !username.trim().isEmpty()) {
            wrapper.like(User::getUsername, username.trim());
        }
        List<User> users = userService.list(wrapper);
        return ResponseEntity.ok(users);
    }

    // 更新用户基本信息（不包含密码）
    @PutMapping("/users/{id}")
    public ResponseEntity<?> updateUser(@PathVariable("id") Long id, @RequestBody UserUpdateRequest req) {
        User existing = userService.getById(id);
        if (existing == null) {
            return ResponseEntity.notFound().build();
        }
        if (req.getNickname() != null) existing.setNickname(req.getNickname());
        if (req.getEmail() != null) existing.setEmail(req.getEmail());
        if (req.getPhone() != null) existing.setPhone(req.getPhone());
        if (req.getRole() != null) existing.setRole(req.getRole().trim().toUpperCase());
        if (req.getIsActive() != null) existing.setIsActive(req.getIsActive());
        if (req.getAge() != null) existing.setAge(req.getAge());
        if (req.getGender() != null) existing.setGender(req.getGender());
        if (req.getOccupation() != null) existing.setOccupation(req.getOccupation());
        if (req.getAvatarUrl() != null) existing.setAvatarUrl(req.getAvatarUrl());
        boolean ok = userService.updateById(existing);
        return ok ? ResponseEntity.ok(existing) : ResponseEntity.badRequest().build();
    }

    // 删除用户
    @DeleteMapping("/users/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable("id") Long id) {
        boolean ok = userService.removeById(id);
        return ok ? ResponseEntity.ok().build() : ResponseEntity.badRequest().build();
    }
}