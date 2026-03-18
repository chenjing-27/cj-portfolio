package com.timeproject.service;

import com.timeproject.entity.CheckIn;
import com.timeproject.entity.Habit;
import com.timeproject.exception.BadRequestException;
import com.timeproject.exception.ResourceNotFoundException;
import com.timeproject.repository.CheckInRepository;
import com.timeproject.repository.HabitRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class HabitService {
    @Autowired
    private HabitRepository habitRepository;

    @Autowired
    private CheckInRepository checkInRepository;

    public List<Habit> getHabitsByUserId(String userId) {
        List<Habit> habits = habitRepository.findByUserIdAndIsActiveTrue(userId);
        if (habits == null || habits.isEmpty()) {
            return habits; // 返回空列表而不是抛出异常
        }
        return habits;
    }

    public List<Habit> getHabitsByCategory(String userId, String category) {
        // 不验证分类，允许查询自定义分类
        return habitRepository.findByUserIdAndCategoryAndIsActiveTrue(userId, category);
    }

    public Habit createHabit(Habit habit) {
        // 验证习惯数据
        validateHabit(habit);
        // 设置默认值
        habit.setStreakDays(0);
        habit.setTotalDays(0);
        habit.setIsActive(true);

        // 设置默认目标天数
        if (habit.getTargetDays() == null) {
            habit.setTargetDays(0);
        }
        return habitRepository.save(habit);
    }

    public Habit updateHabit(Habit habit) {
        // 先验证并设置默认值
        validateHabit(habit);
        
        // 检查习惯是否存在
        Habit existingHabit = habitRepository.findById(habit.getId())
                .orElseThrow(() -> new ResourceNotFoundException("习惯不存在，ID: " + habit.getId()));
        
        // 更新习惯信息
        existingHabit.setHabitName(habit.getHabitName());
        existingHabit.setCategory(habit.getCategory());
        if (habit.getDescription() != null) {
            existingHabit.setDescription(habit.getDescription());
        }
        existingHabit.setTargetDays(habit.getTargetDays());
        existingHabit.setStreakDays(habit.getStreakDays());
        existingHabit.setTotalDays(habit.getTotalDays());
        existingHabit.setCompletionRate(habit.getCompletionRate());
        existingHabit.setIsActive(habit.getIsActive());
        
        return habitRepository.save(existingHabit);
    }

    @Transactional
    public boolean checkInHabit(String userId, Long habitId, Double durationHours) {
        // 检查习惯是否存在
        Habit habit = habitRepository.findById(habitId)
                .orElseThrow(() -> new ResourceNotFoundException("习惯不存在，ID: " + habitId));
        
        // 检查习惯是否属于该用户
        if (!habit.getUserId().equals(userId)) {
            throw new BadRequestException("该习惯不属于当前用户");
        }
        
        // 验证时长
        if (durationHours != null && durationHours < 0) {
            throw new BadRequestException("时长不能为负数");
        }

        // 获取当前日期
        String currentDate = new SimpleDateFormat("yyyy-MM-dd").format(new Date());

        // 检查今天是否已经打卡
        Optional<CheckIn> existingCheckIn = checkInRepository.findByUserIdAndTargetIdAndTargetTypeAndCheckInDate(userId, habitId, "habit", currentDate);
        if (existingCheckIn.isPresent()) {
            throw new BadRequestException("今天已经打卡，不能重复打卡");
        }

        // 创建打卡记录
        CheckIn checkIn = new CheckIn();
        checkIn.setUserId(userId);
        checkIn.setTargetId(habitId);
        checkIn.setTargetType("habit");
        checkIn.setCheckInDate(currentDate);
        checkIn.setDurationHours(durationHours != null ? durationHours : 0.0);
        checkInRepository.save(checkIn);

        // 更新习惯的连续天数和总天数
        habit.setStreakDays(habit.getStreakDays() + 1);
        habit.setTotalDays(habit.getTotalDays() + 1);
        habitRepository.save(habit);

        return true;
    }

    public boolean isCheckedInToday(String userId, Long habitId) {
        // 检查习惯是否存在
        if (!habitRepository.existsById(habitId)) {
            throw new ResourceNotFoundException("习惯不存在，ID: " + habitId);
        }
        
        String currentDate = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
        Optional<CheckIn> checkIn = checkInRepository.findByUserIdAndTargetIdAndTargetTypeAndCheckInDate(userId, habitId, "habit", currentDate);
        return checkIn.isPresent();
    }
    
    public List<Map<String, Object>> getHabitsWithCheckInStatus(String userId, String date) {
        // 获取用户的所有活跃习惯
        List<Habit> habits = habitRepository.findByUserIdAndIsActiveTrue(userId);
        
        // 获取该日期的所有打卡记录
        List<CheckIn> checkIns = checkInRepository.findByUserIdAndCheckInDateAndTargetType(userId, date, "habit");
        
        // 将打卡记录转换为Map以便快速查找
        Map<Long, CheckIn> checkInMap = new java.util.HashMap<>();
        for (CheckIn checkIn : checkIns) {
            checkInMap.put(checkIn.getTargetId(), checkIn);
        }
        
        // 构建返回结果
        List<Map<String, Object>> result = new java.util.ArrayList<>();
        for (Habit habit : habits) {
            Map<String, Object> habitWithStatus = new java.util.HashMap<>();
            habitWithStatus.put("id", habit.getId());
            habitWithStatus.put("name", habit.getHabitName());
            habitWithStatus.put("completed", checkInMap.containsKey(habit.getId()));
            
            // 如果有打卡记录，添加打卡时间等信息
            if (checkInMap.containsKey(habit.getId())) {
                CheckIn checkIn = checkInMap.get(habit.getId());
                habitWithStatus.put("checkInTime", checkIn.getCheckInTime());
                habitWithStatus.put("durationHours", checkIn.getDurationHours());
            }
            
            result.add(habitWithStatus);
        }
        
        return result;
    }

    @Transactional
    public boolean cancelCheckInHabit(String userId, Long habitId) {
        // 检查习惯是否存在
        Habit habit = habitRepository.findById(habitId)
                .orElseThrow(() -> new ResourceNotFoundException("习惯不存在，ID: " + habitId));
        
        // 检查习惯是否属于该用户
        if (!habit.getUserId().equals(userId)) {
            throw new BadRequestException("该习惯不属于当前用户");
        }

        // 获取当前日期
        String currentDate = new SimpleDateFormat("yyyy-MM-dd").format(new Date());

        // 检查今天是否已经打卡
        Optional<CheckIn> existingCheckIn = checkInRepository.findByUserIdAndTargetIdAndTargetTypeAndCheckInDate(userId, habitId, "habit", currentDate);
        if (!existingCheckIn.isPresent()) {
            throw new BadRequestException("今天尚未打卡，无法取消");
        }

        // 删除打卡记录
        checkInRepository.delete(existingCheckIn.get());

        // 更新习惯的连续天数和总天数
        if (habit.getStreakDays() > 0) {
            habit.setStreakDays(habit.getStreakDays() - 1);
        }
        if (habit.getTotalDays() > 0) {
            habit.setTotalDays(habit.getTotalDays() - 1);
        }
        habitRepository.save(habit);

        return true;
    }
    


    public Habit getHabitById(Long id) {
        return habitRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("习惯不存在，ID: " + id));
    }

    public Habit deleteHabit(Long id) {
        Habit habit = habitRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("习惯不存在，ID: " + id));
        
        // 软删除，将isActive设置为false
        habit.setIsActive(false);
        return habitRepository.save(habit);
    }

    private void validateHabit(Habit habit) {
        if (habit.getHabitName() == null || habit.getHabitName().trim().isEmpty()) {
            throw new BadRequestException("习惯名称不能为空");
        }
        if (habit.getCategory() == null || habit.getCategory().trim().isEmpty()) {
            throw new BadRequestException("习惯分类不能为空");
        }
        
        // 处理可能的编码问题，只对预设分类进行转换，允许自定义分类
        String category = habit.getCategory().trim();
        // 如果是乱码表示，将其转换为正确的中文
        if (category.equals("鍋ュ悍")) {
            habit.setCategory("健康");
        } else if (category.equals("瀛︿範")) {
            habit.setCategory("学习");
        } else if (category.equals("宸ヤ綔")) {
            habit.setCategory("工作");
        } else if (category.equals("鐢熸椿")) {
            habit.setCategory("生活");
        }
        if (habit.getUserId() == null || habit.getUserId().trim().isEmpty()) {
            throw new BadRequestException("用户ID不能为空");
        }
        // 为必填字段设置默认值
        if (habit.getTargetDays() == null) {
            habit.setTargetDays(0);
        }
        if (habit.getStreakDays() == null) {
            habit.setStreakDays(0);
        }
        if (habit.getTotalDays() == null) {
            habit.setTotalDays(0);
        }
        if (habit.getCompletionRate() == null) {
            habit.setCompletionRate(0.0);
        }
        if (habit.getIsActive() == null) {
            habit.setIsActive(true);
        }
    }
}