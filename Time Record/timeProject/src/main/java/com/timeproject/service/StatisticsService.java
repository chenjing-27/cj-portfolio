package com.timeproject.service;

import com.timeproject.entity.CheckIn;
import com.timeproject.entity.Habit;
import com.timeproject.entity.Goal;
import com.timeproject.repository.CheckInRepository;
import com.timeproject.repository.HabitRepository;
import com.timeproject.repository.GoalRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.*;

@Service
public class StatisticsService {
    @Autowired
    private HabitRepository habitRepository;

    @Autowired
    private GoalRepository goalRepository;

    @Autowired
    private CheckInRepository checkInRepository;

    public Map<String, Object> getHabitStatistics(String userId) {
        Map<String, Object> statistics = new HashMap<>();

        // 获取用户所有活跃习惯
        List<Habit> habits = habitRepository.findByUserIdAndIsActiveTrue(userId);
        statistics.put("totalHabits", habits.size());

        // 按分类统计习惯数量
        Map<String, Integer> categoryCounts = new HashMap<>();
        categoryCounts.put("健康", 0);
        categoryCounts.put("学习", 0);
        categoryCounts.put("工作", 0);
        categoryCounts.put("生活", 0);

        habits.forEach(habit -> {
            categoryCounts.put(habit.getCategory(), categoryCounts.get(habit.getCategory()) + 1);
        });
        statistics.put("categoryCounts", categoryCounts);

        // 计算总连续天数
        int totalStreak = habits.stream()
                .mapToInt(Habit::getStreakDays)
                .sum();
        statistics.put("totalStreak", totalStreak);

        // 计算总完成天数
        int totalCompletedDays = habits.stream()
                .mapToInt(Habit::getTotalDays)
                .sum();
        statistics.put("totalCompletedDays", totalCompletedDays);

        // 计算今天打卡的习惯数量
        String currentDate = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
        List<CheckIn> todayCheckIns = checkInRepository.findByUserIdAndCheckInDateAndTargetType(userId, currentDate, "habit");
        statistics.put("todayCheckIns", todayCheckIns.size());

        return statistics;
    }

    public Map<String, Object> getGoalStatistics(String userId) {
        Map<String, Object> statistics = new HashMap<>();

        // 获取用户所有活跃目标
        List<Goal> goals = goalRepository.findByUserIdAndIsActiveTrue(userId);
        statistics.put("totalGoals", goals.size());

        // 计算总完成天数
        int totalCompletedDays = goals.stream()
                .mapToInt(Goal::getCompletedDays)
                .sum();
        statistics.put("totalCompletedDays", totalCompletedDays);

        // 计算总目标天数
        int totalGoalDays = goals.stream()
                .mapToInt(Goal::getTotalDays)
                .sum();
        statistics.put("totalGoalDays", totalGoalDays);

        // 计算平均完成度
        if (goals.isEmpty()) {
            statistics.put("averageProgress", 0.0);
        } else {
            double averageProgress = goals.stream()
                    .mapToDouble(Goal::getProgress)
                    .average()
                    .orElse(0.0);
            statistics.put("averageProgress", averageProgress);
        }

        // 计算总时长
        double totalHours = goals.stream()
                .mapToDouble(Goal::getTotalHours)
                .sum();
        statistics.put("totalHours", totalHours);

        // 计算今天打卡的目标数量
        String currentDate = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
        List<CheckIn> todayCheckIns = checkInRepository.findByUserIdAndCheckInDateAndTargetType(userId, currentDate, "goal");
        statistics.put("todayCheckIns", todayCheckIns.size());

        return statistics;
    }

    public Map<String, Object> getOverviewStatistics(String userId) {
        Map<String, Object> statistics = new HashMap<>();

        // 获取习惯统计
        Map<String, Object> habitStats = getHabitStatistics(userId);
        statistics.put("habitStats", habitStats);

        // 获取目标统计
        Map<String, Object> goalStats = getGoalStatistics(userId);
        statistics.put("goalStats", goalStats);

        // 计算总打卡次数
        long totalCheckIns = checkInRepository.countByUserId(userId);
        statistics.put("totalCheckIns", totalCheckIns);

        // 计算今天总打卡次数
        String currentDate = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
        List<CheckIn> todayCheckIns = checkInRepository.findByUserIdAndCheckInDate(userId, currentDate);
        statistics.put("todayCheckIns", todayCheckIns.size());

        // 计算总时长 - 只计算目标的总时长，因为习惯没有时长统计
        double totalHours = (double) goalStats.getOrDefault("totalHours", 0.0);
        statistics.put("totalHours", totalHours);

        return statistics;
    }

    public Map<String, Object> getCheckInStatistics(String userId) {
        Map<String, Object> statistics = new HashMap<>();

        // 获取用户所有打卡记录
        List<CheckIn> checkIns = checkInRepository.findByUserId(userId);
        statistics.put("totalCheckIns", checkIns.size());

        // 按类型统计打卡次数
        Map<String, Integer> typeCounts = new HashMap<>();
        typeCounts.put("habit", 0);
        typeCounts.put("goal", 0);

        checkIns.forEach(checkIn -> {
            typeCounts.put(checkIn.getTargetType(), typeCounts.get(checkIn.getTargetType()) + 1);
        });
        statistics.put("typeCounts", typeCounts);

        // 按日期统计打卡次数（最近7天）
        Map<String, Integer> dailyCounts = new TreeMap<>();
        Calendar calendar = Calendar.getInstance();

        // 初始化最近7天的日期
        for (int i = 6; i >= 0; i--) {
            calendar.setTime(new Date());
            calendar.add(Calendar.DATE, -i);
            String date = new SimpleDateFormat("yyyy-MM-dd").format(calendar.getTime());
            dailyCounts.put(date, 0);
        }

        // 统计每天的打卡次数
        checkIns.forEach(checkIn -> {
            if (dailyCounts.containsKey(checkIn.getCheckInDate())) {
                dailyCounts.put(checkIn.getCheckInDate(), dailyCounts.get(checkIn.getCheckInDate()) + 1);
            }
        });
        statistics.put("dailyCounts", dailyCounts);

        // 计算总时长
        double totalHours = checkIns.stream()
                .mapToDouble(CheckIn::getDurationHours)
                .sum();
        statistics.put("totalHours", totalHours);

        return statistics;
    }
}