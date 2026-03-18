package com.timeproject.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import javax.persistence.*;
import java.util.Date;

@Data
@Entity
@Table(name = "check_in", indexes = {
        @Index(name = "idx_check_in_user_id", columnList = "user_id"),
        @Index(name = "idx_check_in_target", columnList = "target_id, target_type"),
        @Index(name = "idx_check_in_date", columnList = "check_in_date"),
        @Index(name = "idx_check_in_target_date", columnList = "target_id, target_type, check_in_date")
})
public class CheckIn {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false, length = 20)
    private String userId;

    @Column(name = "target_id", nullable = false)
    private Long targetId;

    @Column(name = "target_type", nullable = false, length = 20)
    private String targetType; // 类型：habit（习惯）或 goal（目标）

    @Column(name = "check_in_date", nullable = false, length = 10)
    private String checkInDate; // 格式：yyyy-MM-dd

    @Column(name = "duration_hours", nullable = false, columnDefinition = "double default 0")
    private Double durationHours = 0.0; // 完成时长（小时）

    @Column(name = "notes", length = 255)
    private String notes; // 打卡备注

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Column(name = "check_in_time", nullable = false)
    private Date checkInTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Column(name = "create_time", nullable = false, updatable = false)
    private Date createTime;

    @PrePersist
    protected void onCreate() {
        createTime = new Date();
        checkInTime = new Date();
    }
}