package com.timeproject.model;

public class CancelCheckInRequest {
    private String userId;
    private Long goalId;

    // 默认构造函数
    public CancelCheckInRequest() {
    }

    // 带参构造函数
    public CancelCheckInRequest(String userId, Long goalId) {
        this.userId = userId;
        this.goalId = goalId;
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

    @Override
    public String toString() {
        return "CancelCheckInRequest{" +
                "userId='" + userId + '\'' +
                ", goalId=" + goalId +
                '}';
    }
}