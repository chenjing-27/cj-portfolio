package com.timeproject.controller;

import com.timeproject.entity.Schedule;
import com.timeproject.model.Response;
import com.timeproject.service.ScheduleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;
import javax.validation.Valid;

import java.util.List;

@RestController
@RequestMapping("/schedule")
public class ScheduleController {
    
    @Autowired
    private ScheduleService scheduleService;
    
    // 添加日程
    @PostMapping
    public ResponseEntity<Response<Schedule>> addSchedule(@Valid @RequestBody Schedule schedule, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            // 收集验证错误信息
            StringBuilder errorMsg = new StringBuilder();
            for (FieldError error : bindingResult.getFieldErrors()) {
                errorMsg.append(error.getDefaultMessage()).append(";");
            }
            return ResponseEntity.badRequest().body(Response.error(errorMsg.toString(), 400));
        }
        Schedule addedSchedule = scheduleService.addSchedule(schedule);
        return ResponseEntity.status(HttpStatus.CREATED).body(Response.success("添加日程成功", addedSchedule));
    }
    
    // 获取用户所有日程
    @GetMapping("/user/{userId}")
    public ResponseEntity<Response<List<Schedule>>> getAllSchedulesByUserId(@PathVariable String userId) {
        List<Schedule> schedules = scheduleService.getAllSchedulesByUserId(userId);
        return ResponseEntity.ok(Response.success("获取所有日程成功", schedules));
    }
    
    // 获取指定日期的日程
    @GetMapping("/date")
    public ResponseEntity<Response<List<Schedule>>> getSchedulesByDate(
            @RequestParam String userId,
            @RequestParam String date) {
        List<Schedule> schedules = scheduleService.getSchedulesByDate(userId, date);
        return ResponseEntity.ok(Response.success("获取日期日程成功", schedules));
    }
    
    // 获取日程详情
    @GetMapping("/{id}")
    public ResponseEntity<Response<Schedule>> getScheduleById(
            @PathVariable Long id,
            @RequestParam String userId) {
        Schedule schedule = scheduleService.getScheduleById(id, userId);
        return ResponseEntity.ok(Response.success("获取日程详情成功", schedule));
    }
    
    // 更新日程
    @PutMapping
    public ResponseEntity<Response<Schedule>> updateSchedule(@Valid @RequestBody Schedule schedule, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            // 收集验证错误信息
            StringBuilder errorMsg = new StringBuilder();
            for (FieldError error : bindingResult.getFieldErrors()) {
                errorMsg.append(error.getDefaultMessage()).append(";");
            }
            return ResponseEntity.badRequest().body(Response.error(errorMsg.toString(), 400));
        }
        Schedule updatedSchedule = scheduleService.updateSchedule(schedule);
        return ResponseEntity.ok(Response.success("更新日程成功", updatedSchedule));
    }
    
    // 删除日程
    @DeleteMapping("/{id}")
    public ResponseEntity<Response<Void>> deleteSchedule(
            @PathVariable Long id,
            @RequestParam String userId) {
        scheduleService.deleteScheduleById(id, userId);
        return ResponseEntity.ok(Response.success("删除日程成功", null));
    }
}