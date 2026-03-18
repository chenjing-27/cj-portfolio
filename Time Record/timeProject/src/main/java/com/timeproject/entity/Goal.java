package com.timeproject.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import javax.persistence.*;
import java.util.Date;

@Data
@Entity
@Table(name = "goal", indexes = {
        @Index(name = "idx_goal_user_id", columnList = "user_id"),
        @Index(name = "idx_goal_is_active", columnList = "is_active")
})
public class Goal {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false, length = 20)
    private String userId;

    @Column(name = "goal_name", nullable = false, length = 100)
    private String goalName;

    @Column(name = "description", length = 255)
    private String description;

    @Column(name = "target_hours", nullable = false)
    private Double targetHours; // 目标总时长（小时）

    @Column(name = "total_days", nullable = false)
    private Integer totalDays; // 目标总天数

    @Column(name = "completed_days", nullable = false, columnDefinition = "int default 0")
    private Integer completedDays = 0;

    @Column(name = "total_hours", nullable = false, columnDefinition = "double default 0")
    private Double totalHours = 0.0; // 已完成总时长（小时）

    @JsonFormat(pattern = "yyyy-MM-dd")
    @Column(name = "start_date", nullable = false)
    private Date startDate; // 开始日期

    @JsonFormat(pattern = "yyyy-MM-dd")
    @Column(name = "end_date", nullable = false)
    private Date endDate; // 结束日期

    @Column(name = "progress", nullable = false, columnDefinition = "double default 0")
    private Double progress = 0.0; // 进度百分比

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
        // 自动计算进度（取天数进度和时长进度的最小值）
        double daysProgress = totalDays > 0 ? Math.min(100.0, (double) completedDays / totalDays * 100) : 0;
        double hoursProgress = targetHours > 0 ? Math.min(100.0, totalHours / targetHours * 100) : 0;
        // 保留两位小数
        this.progress = Math.round(Math.min(daysProgress, hoursProgress) * 100.0) / 100.0;
    }
}