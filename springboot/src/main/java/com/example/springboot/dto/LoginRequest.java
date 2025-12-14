package com.example.springboot.dto;

public class LoginRequest {
    private String username;
    private String password;
    // 新增：登录身份（USER/COUNSELOR）
    private String role;

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    // 新增 getter/setter
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}