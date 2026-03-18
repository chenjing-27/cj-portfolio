package com.timeproject.entity;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;
import com.timeproject.entity.CheckIn;

@Entity
@Table(name = "schedule")
public class Schedule {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "用户ID不能为空")
    @Column(name = "user_id", nullable = false)
    private String userId;
    
    @NotBlank(message = "日程名称不能为空")
    @Size(max = 100, message = "日程名称不能超过100个字符")
    @Column(name = "name", nullable = false, length = 100)
    private String name;
    
    @Column(name = "start_time")
    private String startTime;
    
    @Column(name = "end_time")
    private String endTime;
    
    @NotBlank(message = "日期不能为空")
    @Column(name = "date", nullable = false)
    private String date; // 格式: YYYY-MM-DD
    
    @NotNull(message = "重复状态不能为空")
    @Column(name = "is_repeat", nullable = false)
    private Boolean isRepeat = false;
    
    @Column(name = "repeat_type", length = 20)
    private String repeatType; // weekly, weekdays, custom
    
    @ElementCollection
    @CollectionTable(name = "schedule_weekdays", joinColumns = @JoinColumn(name = "schedule_id"))
    @Column(name = "weekday")
    private List<String> selectedWeekdays; // 0-6 周日到周六
    
    @Column(name = "custom_start_date")
    private String customStartDate; // 格式: YYYY-MM-DD
    
    @Column(name = "custom_end_date")
    private String customEndDate; // 格式: YYYY-MM-DD
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    // 关联的打卡记录（不持久化到数据库，通过业务逻辑填充）
    @Transient
    private List<CheckIn> checkIns;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getUserId() {
        return userId;
    }
    
    public void setUserId(String userId) {
        this.userId = userId;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getStartTime() {
        return startTime;
    }
    
    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }
    
    public String getEndTime() {
        return endTime;
    }
    
    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }
    
    public String getDate() {
        return date;
    }
    
    public void setDate(String date) {
        this.date = date;
    }
    
    public Boolean getIsRepeat() {
        return isRepeat;
    }
    
    public void setIsRepeat(Boolean isRepeat) {
        this.isRepeat = isRepeat;
    }
    
    public String getRepeatType() {
        return repeatType;
    }
    
    public void setRepeatType(String repeatType) {
        this.repeatType = repeatType;
    }
    
    public List<String> getSelectedWeekdays() {
        return selectedWeekdays;
    }
    
    public void setSelectedWeekdays(List<String> selectedWeekdays) {
        this.selectedWeekdays = selectedWeekdays;
    }
    
    public String getCustomStartDate() {
        return customStartDate;
    }
    
    public void setCustomStartDate(String customStartDate) {
        this.customStartDate = customStartDate;
    }
    
    public String getCustomEndDate() {
        return customEndDate;
    }
    
    public void setCustomEndDate(String customEndDate) {
        this.customEndDate = customEndDate;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    public List<CheckIn> getCheckIns() {
        return checkIns;
    }
    
    public void setCheckIns(List<CheckIn> checkIns) {
        this.checkIns = checkIns;
    }
}