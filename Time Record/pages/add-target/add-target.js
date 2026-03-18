// pages/add-target/add-target.js
Page({
  data: {
    goalName: '',
    targetDays: '',
    dailyAvgTime: '',
    // 基础URL配置
    baseUrl: 'http://localhost:8080/api'
  },

  // 用户ID，从本地存储获取（登录后设置）
  get userId() {
    return wx.getStorageSync('userId') || 'fixed_user';
  },

  // 目标名称输入
  onGoalNameInput(e) {
    this.setData({ goalName: e.detail.value });
  },

  // 返回上一页
  onBackTap() {
    wx.navigateBack();
  },

  // 目标天数输入
  onTargetDaysInput(e) {
    const targetDays = e.detail.value;
    
    this.setData({
      targetDays: targetDays ? parseInt(targetDays) : ''
    });
  },

  // 每日平均完成小时数输入
  onDailyAvgTimeInput(e) {
    const dailyAvgTime = e.detail.value;
    
    this.setData({
      dailyAvgTime: dailyAvgTime ? parseFloat(dailyAvgTime) : ''
    });
  },

  // 添加目标
  addGoal() {
    const { goalName, targetDays, dailyAvgTime, baseUrl } = this.data;
    
    // 验证输入
    if (!goalName.trim()) {
      wx.showToast({
        title: '请输入目标名称',
        icon: 'none'
      });
      return;
    }
    
    if (!targetDays || targetDays <= 0) {
      wx.showToast({
        title: '请输入有效的目标完成天数',
        icon: 'none'
      });
      return;
    }
    
    if (!dailyAvgTime || dailyAvgTime <= 0) {
      wx.showToast({
        title: '请输入有效的每日平均完成小时数',
        icon: 'none'
      });
      return;
    }
    
    wx.showLoading({ title: '添加目标中' });
    
    // 计算总目标时间（小时）
    const totalTargetHours = targetDays * dailyAvgTime;
    
    // 获取当前日期
    const now = new Date();
    const startDate = now.toISOString().split('T')[0]; // 今天作为开始日期
    
    // 计算结束日期
    const endDate = new Date(now);
    endDate.setDate(now.getDate() + targetDays - 1); // 结束日期 = 开始日期 + 目标天数 - 1
    const endDateStr = endDate.toISOString().split('T')[0];
    
    // 调用后端API添加目标
    wx.request({
      url: 'http://localhost:8080/api/goal',
      method: 'POST',
      data: {
        userId: this.userId,
        goalName: goalName.trim(),
        targetHours: totalTargetHours,
        totalDays: targetDays,
        startDate: startDate,
        endDate: endDateStr
      },
      success: (res) => {
        if (res.data && res.data.success) {
          wx.showToast({
            title: '目标添加成功',
            icon: 'success',
            duration: 1500,
            complete: () => {
              // 返回目标列表页面
              wx.navigateBack();
            }
          });
        } else {
          wx.showToast({
            title: '添加失败：' + (res.data.msg || '未知错误'),
            icon: 'none'
          });
        }
      },
      fail: (error) => {
        wx.showToast({
          title: '网络错误，请稍后重试',
          icon: 'none'
        });
        console.error('添加目标失败:', error);
      },
      complete: () => {
        wx.hideLoading();
      }
    });
  }
});