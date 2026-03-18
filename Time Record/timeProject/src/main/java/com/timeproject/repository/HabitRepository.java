package com.timeproject.repository;

import com.timeproject.entity.Habit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HabitRepository extends JpaRepository<Habit, Long> {
    List<Habit> findByUserIdAndIsActiveTrue(String userId);
    List<Habit> findByUserIdAndCategoryAndIsActiveTrue(String userId, String category);
}
