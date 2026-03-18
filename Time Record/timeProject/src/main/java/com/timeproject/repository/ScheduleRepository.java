package com.timeproject.repository;

import com.timeproject.entity.Schedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ScheduleRepository extends JpaRepository<Schedule, Long> {
    
    // 根据用户ID查询所有日程
    List<Schedule> findByUserId(String userId);
    
    // 根据用户ID和日期查询单次日程
    List<Schedule> findByUserIdAndDateAndIsRepeatFalse(String userId, String date);
    
    // 根据用户ID查询所有重复日程
    List<Schedule> findByUserIdAndIsRepeatTrue(String userId);
    
    // 根据用户ID和ID删除日程
    void deleteByIdAndUserId(Long id, String userId);
}