package com.example.springboot.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.springboot.entity.Resource;
import com.example.springboot.service.ResourceService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/resources")
public class ResourceController {

    private final ResourceService resourceService;

    public ResourceController(ResourceService resourceService) {
        this.resourceService = resourceService;
    }

    @GetMapping
    public ResponseEntity<?> getResources(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String type) {
        LambdaQueryWrapper<Resource> query = new LambdaQueryWrapper<>();
        if (type != null && !type.isEmpty()) {
            query.eq(Resource::getType, type);
        }
        query.orderByDesc(Resource::getCreatedAt);
        return ResponseEntity.ok(resourceService.page(new Page<>(page, size), query));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getResource(@PathVariable Long id) {
        return ResponseEntity.ok(resourceService.getById(id));
    }
    
    // 管理员接口可另行添加 @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<?> createResource(@RequestBody Resource resource) {
        resource.setCreatedAt(LocalDateTime.now());
        resource.setUpdatedAt(LocalDateTime.now());
        resourceService.save(resource);
        return ResponseEntity.ok(Map.of("message", "资源已创建"));
    }
}