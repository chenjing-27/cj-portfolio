package com.timeproject.service;

import com.timeproject.entity.CheckIn;
import com.timeproject.entity.Schedule;
import com.timeproject.repository.CheckInRepository;
import com.timeproject.repository.ScheduleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ScheduleService {
    
    @Autowired
    private ScheduleRepository scheduleRepository;
    
    @Autowired
    private CheckInRepository checkInRepository;
    
    // 添加日程
    public Schedule addSchedule(Schedule schedule) {
        return scheduleRepository.save(schedule);
    }
    
    // 获取指定用户的所有日程
    public List<Schedule> getAllSchedulesByUserId(String userId) {
        List<Schedule> schedules = scheduleRepository.findByUserId(userId);
        
        // 获取用户所有与日程相关的打卡记录
        List<CheckIn> allScheduleCheckIns = checkInRepository.findByUserIdAndTargetType(userId, "schedule");
        
        // 将打卡记录关联到对应的日程
        for (Schedule schedule : schedules) {
            List<CheckIn> scheduleSpecificCheckIns = allScheduleCheckIns.stream()
                    .filter(checkIn -> checkIn.getTargetId().equals(schedule.getId()))
                    .collect(Collectors.toList());
            schedule.setCheckIns(scheduleSpecificCheckIns);
        }
        
        return schedules;
    }
    
    // 获取指定日期的所有日程（包括重复日程）
    public List<Schedule> getSchedulesByDate(String userId, String date) {
        List<Schedule> result = new ArrayList<>();
        
        // 1. 获取当天的单次日程
        List<Schedule> oneTimeSchedules = scheduleRepository.findByUserIdAndDateAndIsRepeatFalse(userId, date);
        result.addAll(oneTimeSchedules);
        
        // 2. 获取所有重复日程并筛选符合条件的
        List<Schedule> repeatSchedules = scheduleRepository.findByUserIdAndIsRepeatTrue(userId);
        
        for (Schedule schedule : repeatSchedules) {
            if (isScheduleOnDate(schedule, date)) {
                result.add(schedule);
            }
        }
        
        // 3. 获取当天所有与日程相关的打卡记录
        List<CheckIn> scheduleCheckIns = checkInRepository.findByUserIdAndCheckInDateAndTargetType(userId, date, "schedule");
        
        // 4. 将打卡记录关联到对应的日程
        for (Schedule schedule : result) {
            List<CheckIn> scheduleSpecificCheckIns = scheduleCheckIns.stream()
                    .filter(checkIn -> checkIn.getTargetId().equals(schedule.getId()))
                    .collect(Collectors.toList());
            schedule.setCheckIns(scheduleSpecificCheckIns);
        }
        
        return result;
    }
    
    // 检查重复日程是否在指定日期有效
    private boolean isScheduleOnDate(Schedule schedule, String date) {
        LocalDate checkDate = LocalDate.parse(date, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        int dayOfWeek = checkDate.getDayOfWeek().getValue(); // 1-7 周一到周日，转换为 0-6 周日到周六
        dayOfWeek = dayOfWeek == 7 ? 0 : dayOfWeek;
        String dayOfWeekStr = String.valueOf(dayOfWeek);
        
        String repeatType = schedule.getRepeatType();
        
        if ("weekly".equals(repeatType)) {
            // 每周重复：检查是否在选择的星期几中
            List<String> selectedWeekdays = schedule.getSelectedWeekdays();
            return selectedWeekdays != null && selectedWeekdays.contains(dayOfWeekStr);
        } else if ("weekdays".equals(repeatType)) {
            // 工作日重复：周一至周五 (1-5，对应 1-5)
            return dayOfWeek >= 1 && dayOfWeek <= 5;
        } else if ("custom".equals(repeatType)) {
            // 自定义日期范围
            String customStartDate = schedule.getCustomStartDate();
            String customEndDate = schedule.getCustomEndDate();
            
            if (customStartDate == null || customEndDate == null) {
                return false;
            }
            
            LocalDate startDate = LocalDate.parse(customStartDate, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            LocalDate endDate = LocalDate.parse(customEndDate, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            
            return !checkDate.isBefore(startDate) && !checkDate.isAfter(endDate);
        }
        
        return false;
    }
    
    // 删除日程
    @Transactional
    public void deleteScheduleById(Long id, String userId) {
        try {
            // 首先检查日程是否存在
            Schedule schedule = scheduleRepository.findById(id)
                    .filter(s -> s.getUserId().equals(userId))
                    .orElse(null);
            
            if (schedule == null) {
                throw new RuntimeException("日程不存在或不属于当前用户");
            }
            
            // 删除相关打卡记录
            checkInRepository.deleteByTargetIdAndTargetType(id, "schedule");
            
            // 删除日程
            scheduleRepository.deleteByIdAndUserId(id, userId);
            
            System.out.println("成功删除日程ID: " + id + ", 用户ID: " + userId);
        } catch (Exception e) {
            System.err.println("删除日程时发生错误: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("删除日程失败: " + e.getMessage());
        }
    }
    
    // 更新日程
    public Schedule updateSchedule(Schedule schedule) {
        return scheduleRepository.save(schedule);
    }
    
    // 获取日程详情
    public Schedule getScheduleById(Long id, String userId) {
        Schedule schedule = scheduleRepository.findById(id)
                .filter(s -> s.getUserId().equals(userId))
                .orElse(null);
        
        if (schedule != null) {
            // 获取该日程的所有打卡记录
            List<CheckIn> scheduleCheckIns = checkInRepository.findByUserIdAndTargetIdAndTargetType(userId, id, "schedule");
            schedule.setCheckIns(scheduleCheckIns);
        }
        
        return schedule;
    }
}