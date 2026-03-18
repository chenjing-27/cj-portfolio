package com.timeproject.controller;

import com.timeproject.model.Response;
import com.timeproject.service.StatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/statistics")
public class StatisticsController {
    @Autowired
    private StatisticsService statisticsService;

    @GetMapping("/habits/{userId}")
    public ResponseEntity<Response<Map<String, Object>>> getHabitStatistics(@PathVariable String userId) {
        Map<String, Object> statistics = statisticsService.getHabitStatistics(userId);
        return ResponseEntity.ok(Response.success("获取习惯统计信息成功", statistics));
    }

    @GetMapping("/goals/{userId}")
    public ResponseEntity<Response<Map<String, Object>>> getGoalStatistics(@PathVariable String userId) {
        Map<String, Object> statistics = statisticsService.getGoalStatistics(userId);
        return ResponseEntity.ok(Response.success("获取目标统计信息成功", statistics));
    }

    @GetMapping("/overview/{userId}")
    public ResponseEntity<Response<Map<String, Object>>> getOverviewStatistics(@PathVariable String userId) {
        Map<String, Object> statistics = statisticsService.getOverviewStatistics(userId);
        return ResponseEntity.ok(Response.success("获取概览统计信息成功", statistics));
    }

    @GetMapping("/check-ins/{userId}")
    public ResponseEntity<Response<Map<String, Object>>> getCheckInStatistics(@PathVariable String userId) {
        Map<String, Object> statistics = statisticsService.getCheckInStatistics(userId);
        return ResponseEntity.ok(Response.success("获取打卡统计信息成功", statistics));
    }
}