package com.timeproject.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping
public class IndexController {

    @GetMapping
    public ResponseEntity<Map<String, Object>> index() {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "时间管理应用API服务");
        response.put("version", "1.0.0");
        
        Map<String, String> endpoints = new HashMap<>();
        endpoints.put("用户信息", "/api/user/{userId}");
        endpoints.put("用户习惯列表", "/api/habit/user/{userId}");
        endpoints.put("用户目标列表", "/api/goal/user/{userId}");
        
        response.put("available_endpoints", endpoints);
        
        return ResponseEntity.ok(response);
    }
}
