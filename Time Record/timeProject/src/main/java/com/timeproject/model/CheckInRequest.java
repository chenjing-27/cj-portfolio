package com.timeproject.model;

public class CheckInRequest {
    private String userId;
    private Long goalId;
    private Double durationHours;

    // 默认构造函数
    public CheckInRequest() {
    }

    // 带参构造函数
    public CheckInRequest(String userId, Long goalId, Double durationHours) {
        this.userId = userId;
        this.goalId = goalId;
        this.durationHours = durationHours;
    }

    // Getter和Setter方法
    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public Long getGoalId() {
        return goalId;
    }

    public void setGoalId(Long goalId) {
        this.goalId = goalId;
    }

    public Double getDurationHours() {
        return durationHours;
    }

    public void setDurationHours(Double durationHours) {
        this.durationHours = durationHours;
    }

    @Override
    public String toString() {
        return "CheckInRequest{" +
                "userId='" + userId + '\'' +
                ", goalId=" + goalId +
                ", durationHours=" + durationHours +
                '}';
    }
}