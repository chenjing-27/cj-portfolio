package com.timeproject.repository;

import com.timeproject.entity.CheckIn;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CheckInRepository extends JpaRepository<CheckIn, Long> {
    Optional<CheckIn> findByUserIdAndTargetIdAndTargetTypeAndCheckInDate(String userId, Long targetId, String targetType, String checkInDate);
    List<CheckIn> findByUserIdAndCheckInDate(String userId, String checkInDate);
    List<CheckIn> findByUserIdAndTargetIdAndTargetType(String userId, Long targetId, String targetType);
    List<CheckIn> findByUserIdAndCheckInDateAndTargetType(String userId, String checkInDate, String targetType);
    List<CheckIn> findByUserIdAndTargetType(String userId, String targetType);
    List<CheckIn> findByUserId(String userId);
    
    @Query("SELECT SUM(c.durationHours) FROM CheckIn c WHERE c.userId = ?1 AND c.targetId = ?2 AND c.targetType = ?3")
    Double sumDurationHoursByUserIdAndTargetIdAndTargetType(String userId, Long targetId, String targetType);
    
    @Query("SELECT SUM(c.durationHours) FROM CheckIn c WHERE c.userId = ?1")
    Double sumDurationHoursByUserId(String userId);
    
    Long countByUserIdAndTargetIdAndTargetType(String userId, Long targetId, String targetType);
    Long countByUserId(String userId);
    
    // 获取用户对某个目标的所有打卡记录并按时间倒序排列
    List<CheckIn> findByUserIdAndTargetIdAndTargetTypeOrderByCheckInDateDesc(String userId, Long targetId, String targetType);
    
    // 根据目标ID和类型删除打卡记录
    void deleteByTargetIdAndTargetType(Long targetId, String targetType);
}