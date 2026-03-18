package com.timeproject.controller;

import com.timeproject.entity.Habit;
import com.timeproject.model.Response;
import com.timeproject.service.HabitService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/habit")
public class HabitController {
    @Autowired
    private HabitService habitService;

    @GetMapping("/user/{userId}")
    public ResponseEntity<Response<List<Habit>>> getHabitsByUserId(@PathVariable String userId) {
        List<Habit> habits = habitService.getHabitsByUserId(userId);
        return ResponseEntity.ok(Response.success("获取习惯列表成功", habits));
    }

    @GetMapping("/user/{userId}/category/{category}")
    public ResponseEntity<Response<List<Habit>>> getHabitsByCategory(@PathVariable String userId, @PathVariable String category) {
        List<Habit> habits = habitService.getHabitsByCategory(userId, category);
        return ResponseEntity.ok(Response.success("获取分类习惯列表成功", habits));
    }

    @PostMapping
    public ResponseEntity<Response<Habit>> createHabit(@RequestBody Habit habit) {
        Habit createdHabit = habitService.createHabit(habit);
        return ResponseEntity.status(HttpStatus.CREATED).body(Response.success("创建习惯成功", createdHabit));
    }

    @PutMapping
    public ResponseEntity<Response<Habit>> updateHabit(@RequestBody Habit habit) {
        Habit updatedHabit = habitService.updateHabit(habit);
        return ResponseEntity.ok(Response.success("更新习惯成功", updatedHabit));
    }

    @PostMapping("/check-in")
    public ResponseEntity<Response<Boolean>> checkInHabit(@RequestParam String userId, @RequestParam String habitId, @RequestParam(required = false, defaultValue = "0") Double durationHours) {
        // 将String类型的habitId手动转换为Long类型
        Long habitIdLong = Long.parseLong(habitId);
        boolean result = habitService.checkInHabit(userId, habitIdLong, durationHours);
        return ResponseEntity.ok(Response.success("习惯打卡成功", result));
    }

    @GetMapping("/check-in/status")
    public ResponseEntity<Response<Boolean>> isCheckedInToday(@RequestParam String userId, @RequestParam String habitId) {
        // 将String类型的habitId手动转换为Long类型
        Long habitIdLong = Long.parseLong(habitId);
        boolean isCheckedIn = habitService.isCheckedInToday(userId, habitIdLong);
        return ResponseEntity.ok(Response.success("获取打卡状态成功", isCheckedIn));
    }
    
    @GetMapping("/user/{userId}/date/{date}/check-in")
    public ResponseEntity<Response<List<Map<String, Object>>>> getHabitsWithCheckInStatus(
            @PathVariable String userId, 
            @PathVariable String date) {
        List<Map<String, Object>> habitsWithStatus = habitService.getHabitsWithCheckInStatus(userId, date);
        return ResponseEntity.ok(Response.success("获取习惯打卡状态成功", habitsWithStatus));
    }
    
    @DeleteMapping("/check-in")
    public ResponseEntity<Response<Boolean>> cancelCheckInHabit(@RequestParam String userId, @RequestParam String habitId) {
        // 将String类型的habitId手动转换为Long类型
        Long habitIdLong = Long.parseLong(habitId);
        boolean result = habitService.cancelCheckInHabit(userId, habitIdLong);
        return ResponseEntity.ok(Response.success("取消习惯打卡成功", result));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Response<Habit>> deleteHabit(@PathVariable Long id) {
        Habit deletedHabit = habitService.deleteHabit(id);
        return ResponseEntity.ok(Response.success("删除习惯成功", deletedHabit));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Response<Habit>> getHabitById(@PathVariable Long id) {
        Habit habit = habitService.getHabitById(id);
        return ResponseEntity.ok(Response.success("获取习惯详情成功", habit));
    }
}