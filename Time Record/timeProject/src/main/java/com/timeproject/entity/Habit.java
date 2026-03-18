package com.timeproject.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import javax.persistence.*;
import java.util.Date;

@Data
@Entity
@Table(name = "habit", indexes = {
        @Index(name = "idx_habit_user_id", columnList = "user_id"),
        @Index(name = "idx_habit_is_active", columnList = "is_active")
})
public class Habit {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false, length = 20)
    private String userId;

    @Column(name = "habit_name", nullable = false, length = 100)
    private String habitName;

    @Column(name = "category", nullable = false, length = 20)
    private String category; // 分类：健康、学习、工作、生活

    @Column(name = "description", length = 255)
    private String description;

    @Column(name = "target_days", nullable = false, columnDefinition = "int default 0")
    private Integer targetDays = 0; // 目标天数

    @Column(name = "streak_days", nullable = false, columnDefinition = "int default 0")
    private Integer streakDays = 0;

    @Column(name = "total_days", nullable = false, columnDefinition = "int default 0")
    private Integer totalDays = 0;

    @Column(name = "completion_rate", nullable = false, columnDefinition = "double default 0")
    private Double completionRate = 0.0;

    @Column(name = "is_active", nullable = false, columnDefinition = "tinyint default 1")
    private Boolean isActive = true;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Column(name = "create_time", nullable = false, updatable = false)
    private Date createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Column(name = "update_time", nullable = false)
    private Date updateTime;

    @PrePersist
    protected void onCreate() {
        createTime = new Date();
        updateTime = new Date();
    }

    @PreUpdate
    protected void onUpdate() {
        updateTime = new Date();
        // 自动计算完成率
        if (targetDays > 0) {
            this.completionRate = Math.min(100.0, (double) totalDays / targetDays * 100);
        }
    }
}