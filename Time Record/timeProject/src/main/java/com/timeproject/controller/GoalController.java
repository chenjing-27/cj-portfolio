package com.timeproject.controller;

import com.timeproject.entity.Goal;
import com.timeproject.model.CancelCheckInRequest;
import com.timeproject.model.CheckInRequest;
import com.timeproject.model.Response;
import com.timeproject.service.GoalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/goal")
public class GoalController {
    @Autowired
    private GoalService goalService;

    @GetMapping("/user/{userId}")
    public ResponseEntity<Response<List<Goal>>> getGoalsByUserId(@PathVariable String userId) {
        List<Goal> goals = goalService.getGoalsByUserId(userId);
        return ResponseEntity.ok(Response.success("获取目标列表成功", goals));
    }

    @PostMapping
    public ResponseEntity<Response<Goal>> createGoal(@RequestBody Goal goal) {
        Goal createdGoal = goalService.createGoal(goal);
        return ResponseEntity.status(HttpStatus.CREATED).body(Response.success("创建目标成功", createdGoal));
    }

    @PutMapping
    public ResponseEntity<Response<Goal>> updateGoal(@RequestBody Goal goal) {
        Goal updatedGoal = goalService.updateGoal(goal);
        return ResponseEntity.ok(Response.success("更新目标成功", updatedGoal));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Response<Goal>> deleteGoal(@PathVariable Long id) {
        Goal deletedGoal = goalService.deleteGoal(id);
        return ResponseEntity.ok(Response.success("删除目标成功", deletedGoal));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Response<Goal>> getGoalById(@PathVariable Long id) {
        Goal goal = goalService.getGoalById(id);
        return ResponseEntity.ok(Response.success("获取目标详情成功", goal));
    }

    @PostMapping("/check-in")
    public ResponseEntity<Response<Boolean>> checkInGoal(@RequestBody CheckInRequest request) {
        boolean result = goalService.checkInGoal(request.getUserId(), request.getGoalId(), request.getDurationHours());
        return ResponseEntity.ok(Response.success("目标打卡成功", result));
    }

    @GetMapping("/check-in/status")
    public ResponseEntity<Response<Boolean>> isCheckedInToday(@RequestParam String userId, @RequestParam Long goalId) {
        boolean isCheckedIn = goalService.isCheckedInToday(userId, goalId);
        return ResponseEntity.ok(Response.success("获取打卡状态成功", isCheckedIn));
    }
    
    @DeleteMapping("/check-in")
    public ResponseEntity<Response<Boolean>> cancelCheckInGoal(@RequestBody CancelCheckInRequest request) {
        boolean result = goalService.cancelCheckInGoal(request.getUserId(), request.getGoalId());
        return ResponseEntity.ok(Response.success("取消目标打卡成功", result));
    }

    @GetMapping("/duration")
    public ResponseEntity<Response<Double>> getTotalDuration(@RequestParam String userId, @RequestParam Long goalId) {
        double totalDuration = goalService.getTotalDuration(userId, goalId);
        return ResponseEntity.ok(Response.success("获取总时长成功", totalDuration));
    }
}