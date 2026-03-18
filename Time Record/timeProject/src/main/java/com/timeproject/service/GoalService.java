package com.timeproject.service;

import com.timeproject.entity.CheckIn;
import com.timeproject.entity.Goal;
import com.timeproject.exception.BadRequestException;
import com.timeproject.exception.ResourceNotFoundException;
import com.timeproject.repository.CheckInRepository;
import com.timeproject.repository.GoalRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
public class GoalService {
    private static final Logger logger = LoggerFactory.getLogger(GoalService.class);
    
    @Autowired
    private GoalRepository goalRepository;

    @Autowired
    private CheckInRepository checkInRepository;

    public List<Goal> getGoalsByUserId(String userId) {
        List<Goal> goals = goalRepository.findByUserIdAndIsActiveTrue(userId);
        if (goals == null || goals.isEmpty()) {
            return goals; // 返回空列表而不是抛出异常
        }
        return goals;
    }

    public Goal createGoal(Goal goal) {
        // 验证目标数据
        validateGoal(goal);
        // 设置默认值
        goal.setCompletedDays(0);
        goal.setTotalHours(0.0);
        // 确保targetHours有值
        if (goal.getTargetHours() == null) {
            goal.setTargetHours(0.0);
        }
        goal.setIsActive(true);
        
        // 强制设置日期，无论前端是否提供
        Date now = new Date();
        // 始终设置开始日期为当前日期
        goal.setStartDate(now);
        // 计算并设置结束日期
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(now);
        calendar.add(Calendar.DAY_OF_MONTH, goal.getTotalDays());
        goal.setEndDate(calendar.getTime());
        
        // 计算初始进度
        if (goal.getTotalDays() > 0) {
            double progress = (double) goal.getCompletedDays() / goal.getTotalDays() * 100;
            // 保留两位小数
            goal.setProgress(Math.round(progress * 100.0) / 100.0);
        } else {
            goal.setProgress(0.0);
        }
        return goalRepository.save(goal);
    }

    public Goal updateGoal(Goal goal) {
        // 检查目标是否存在
        Goal existingGoal = goalRepository.findById(goal.getId())
                .orElseThrow(() -> new ResourceNotFoundException("目标不存在，ID: " + goal.getId()));
        
        // 验证目标数据
        validateGoal(goal);
        
        // 更新用户提供的字段，仅当字段不为null时
        if (goal.getUserId() != null) {
            existingGoal.setUserId(goal.getUserId());
        }
        if (goal.getGoalName() != null) {
            existingGoal.setGoalName(goal.getGoalName());
        }
        if (goal.getDescription() != null) {
            existingGoal.setDescription(goal.getDescription());
        }
        if (goal.getTargetHours() != null) {
            existingGoal.setTargetHours(goal.getTargetHours());
        }
        if (goal.getTotalDays() != null) {
            existingGoal.setTotalDays(goal.getTotalDays());
        }
        if (goal.getCompletedDays() != null) {
            existingGoal.setCompletedDays(goal.getCompletedDays());
        }
        if (goal.getTotalHours() != null) {
            existingGoal.setTotalHours(goal.getTotalHours());
        }
        if (goal.getProgress() != null) {
            existingGoal.setProgress(goal.getProgress());
        }
        if (goal.getIsActive() != null) {
            existingGoal.setIsActive(goal.getIsActive());
        }
        
        // update_time会自动更新（@PreUpdate）
        return goalRepository.save(existingGoal);
    }

    @Transactional
    public boolean checkInGoal(String userId, Long goalId, Double durationHours) {
        try {
            // 记录输入参数
            logger.info("开始打卡 - 用户ID: {}, 目标ID: {}, 时长: {}", userId, goalId, durationHours);
            
            // 检查目标是否存在
            Goal goal = goalRepository.findById(goalId)
                    .orElseThrow(() -> new ResourceNotFoundException("目标不存在，ID: " + goalId));
            
            logger.info("目标信息 - 名称: {}, 总天数: {}, 已完成天数: {}, 总时长: {}", 
                       goal.getGoalName(), goal.getTotalDays(), goal.getCompletedDays(), goal.getTotalHours());
            
            // 检查目标是否属于该用户
            if (!goal.getUserId().equals(userId)) {
                throw new BadRequestException("该目标不属于当前用户");
            }
            
            // 验证时长
            if (durationHours != null && durationHours < 0) {
                throw new BadRequestException("时长不能为负数");
            }

            // 获取当前日期，使用Java 8的日期API避免SimpleDateFormat的线程安全问题
            String currentDate = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            logger.info("当前日期: {}", currentDate);

            // 检查今天是否已经打卡过
            Optional<CheckIn> existingCheckIn = checkInRepository.findByUserIdAndTargetIdAndTargetTypeAndCheckInDate(
                    userId, goalId, "goal", currentDate);
            logger.info("今天是否已打卡: {}", existingCheckIn.isPresent());

            if (existingCheckIn.isPresent()) {
                // 今天已经打卡过，抛出异常
                throw new BadRequestException("今天已经打卡过，请勿重复打卡");
            }

            // 今天没有打卡过，创建新记录
            CheckIn checkIn = new CheckIn();
            checkIn.setUserId(userId);
            checkIn.setTargetId(goalId);
            checkIn.setTargetType("goal");
            checkIn.setCheckInDate(currentDate);
            checkIn.setDurationHours(durationHours != null ? durationHours : 0.0);
            
            logger.info("创建打卡记录 - 用户ID: {}, 目标ID: {}, 目标类型: {}, 打卡日期: {}, 时长: {}", 
                       checkIn.getUserId(), checkIn.getTargetId(), checkIn.getTargetType(), 
                       checkIn.getCheckInDate(), checkIn.getDurationHours());
            
            checkInRepository.save(checkIn);
            logger.info("打卡记录保存成功，记录ID: {}", checkIn.getId());
            
            // 增加已完成天数和总时长
            goal.setCompletedDays(goal.getCompletedDays() + 1);
            goal.setTotalHours(goal.getTotalHours() + (durationHours != null ? durationHours : 0.0));
            
            logger.info("更新目标信息 - 新的已完成天数: {}, 新的总时长: {}", goal.getCompletedDays(), goal.getTotalHours());
            
            // 重新计算进度
            if (goal.getTotalDays() > 0) {
                double progress = (double) goal.getCompletedDays() / goal.getTotalDays() * 100;
                // 保留两位小数
                goal.setProgress(Math.round(progress * 100.0) / 100.0);
            }
            
            logger.info("计算进度: {}%", goal.getProgress());
            
            goalRepository.save(goal);
            logger.info("目标信息更新成功");

            return true;
        } catch (Exception e) {
            logger.error("打卡过程中发生错误: {} - {}", e.getClass().getSimpleName(), e.getMessage(), e);
            throw e;
        }
    }

    public boolean isCheckedInToday(String userId, Long goalId) {
        // 检查目标是否存在
        Optional<Goal> goalOptional = goalRepository.findById(goalId);
        if (!goalOptional.isPresent()) {
            throw new ResourceNotFoundException("目标不存在，ID: " + goalId);
        }
        
        // 使用Java 8的日期API避免SimpleDateFormat的线程安全问题
        String currentDate = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        Optional<CheckIn> checkIn = checkInRepository.findByUserIdAndTargetIdAndTargetTypeAndCheckInDate(userId, goalId, "goal", currentDate);
        return checkIn.isPresent();
    }

    public double getTotalDuration(String userId, Long goalId) {
        // 检查目标是否存在
        Goal goal = goalRepository.findById(goalId)
                .orElseThrow(() -> new ResourceNotFoundException("目标不存在，ID: " + goalId));
        
        // 检查目标是否属于该用户
        if (!goal.getUserId().equals(userId)) {
            throw new BadRequestException("该目标不属于当前用户");
        }
        
        // 直接返回Goal表中存储的总时长，确保与数据库一致
        return goal.getTotalHours() != null ? goal.getTotalHours() : 0.0;
    }

    public Goal getGoalById(Long id) {
        return goalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("目标不存在，ID: " + id));
    }

    public Goal deleteGoal(Long id) {
        Goal goal = goalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("目标不存在，ID: " + id));
        
        // 软删除，将isActive设置为false
        goal.setIsActive(false);
        return goalRepository.save(goal);
    }

    @Transactional
    public boolean cancelCheckInGoal(String userId, Long goalId) {
        // 记录输入参数
        logger.info("开始取消打卡 - 用户ID: {}, 目标ID: {}", userId, goalId);
        
        // 检查目标是否存在
        Goal goal = goalRepository.findById(goalId)
                .orElseThrow(() -> new ResourceNotFoundException("目标不存在，ID: " + goalId));
        
        logger.info("目标信息 - 名称: {}, 总时长: {}, 已完成天数: {}", 
                   goal.getGoalName(), goal.getTotalHours(), goal.getCompletedDays());
        
        // 检查目标是否属于该用户
        if (!goal.getUserId().equals(userId)) {
            throw new BadRequestException("该目标不属于当前用户");
        }

        // 获取当前日期
        String currentDate = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        logger.info("当前日期: {}", currentDate);

        // 查找今天是否有点打卡记录
        Optional<CheckIn> todayCheckIn = checkInRepository.findByUserIdAndTargetIdAndTargetTypeAndCheckInDate(
                userId, goalId, "goal", currentDate);
        
        if (!todayCheckIn.isPresent()) {
            throw new BadRequestException("今天没有打卡记录，无法取消");
        }
        
        // 只能取消当天的打卡记录
        CheckIn checkInToCancel = todayCheckIn.get();
        logger.info("找到当天的打卡记录 - ID: {}, 时长: {}, 打卡日期: {}", 
                   checkInToCancel.getId(), checkInToCancel.getDurationHours(), checkInToCancel.getCheckInDate());
        
        // 删除当天的打卡记录
        checkInRepository.delete(checkInToCancel);
        logger.info("当天的打卡记录删除成功，记录ID: {}", checkInToCancel.getId());

        // 更新目标的总时长和已完成天数
        double newTotalHours = goal.getTotalHours() - checkInToCancel.getDurationHours();
        int newCompletedDays = goal.getCompletedDays() - 1;
        
        goal.setTotalHours(newTotalHours < 0 ? 0.0 : newTotalHours); // 确保不为负数
        goal.setCompletedDays(newCompletedDays < 0 ? 0 : newCompletedDays); // 确保不为负数
        
        logger.info("更新目标信息 - 新的总时长: {}, 新的已完成天数: {}", 
                   goal.getTotalHours(), goal.getCompletedDays());
        
        // 重新计算进度
        if (goal.getTotalDays() > 0) {
            double progress = (double) goal.getCompletedDays() / goal.getTotalDays() * 100;
            // 保留两位小数
            goal.setProgress(Math.round(progress * 100.0) / 100.0);
        } else {
            goal.setProgress(0.0);
        }
        
        logger.info("计算进度: {}%", goal.getProgress());
        
        goalRepository.save(goal);
        logger.info("目标信息更新成功");

        return true;
    }

    private void validateGoal(Goal goal) {
        // 创建目标时的必填字段验证
        if (goal.getGoalName() == null || goal.getGoalName().trim().isEmpty()) {
            throw new BadRequestException("目标名称不能为空");
        }
        if (goal.getTotalDays() == null || goal.getTotalDays() <= 0) {
            throw new BadRequestException("总天数必须大于0");
        }
        if (goal.getUserId() == null || goal.getUserId().trim().isEmpty()) {
            throw new BadRequestException("用户ID不能为空");
        }
    }
}
