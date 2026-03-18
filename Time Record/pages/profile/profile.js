Page({
  data: {
    userId: '',
    username: '',
    completedTargets: 0,  // 已完成的目标数量
    completedHabits: 0   // 已完成的习惯数量
  },

  onLoad() {
    // 获取当前登录用户信息
    const userId = wx.getStorageSync('userId') || '';
    const userInfo = wx.getStorageSync('userInfo') || {};
    
    this.setData({
      userId: userId,
      username: userInfo.username || '时光记录官'
    });
    
    // 获取用户目标数据并计算已完成目标数量
    this.loadTargetStats(userId);
    
    // 获取用户习惯数据并计算已完成习惯数量
    this.loadHabitStats(userId);
  },

  // 获取并计算目标统计信息
  loadTargetStats(userId) {
    if (!userId) {
      console.log('用户ID不存在，跳过目标数据加载');
      return;
    }

    wx.request({
      url: `http://localhost:8080/api/goal/user/${userId}`,
      method: 'GET',
      success: (res) => {
        console.log('目标数据响应:', res.data);
        
        let targets = [];
        if (res.data && res.data.data && Array.isArray(res.data.data)) {
          targets = res.data.data;
        } else if (res.data && Array.isArray(res.data)) {
          targets = res.data;
        } else if (res.data && res.data.targets && Array.isArray(res.data.targets)) {
          targets = res.data.targets;
        }

        console.log('解析后的目标数据:', targets);

        // 计算已完成的目标数量
        const completedCount = targets.filter(target => {
          // 多种方式判断目标是否完成
          const progress = target.progress || 
                          (target.completedDays && target.targetDays ? 
                           Math.round((target.completedDays / target.targetDays) * 100) : 0);
          
          console.log(`目标 ${target.name || target.goalName}: progress=${progress}, completedDays=${target.completedDays}, targetDays=${target.targetDays}`);
          
          return progress >= 100 || target.isCompleted === true;
        }).length;

        console.log(`已完成目标数量: ${completedCount}/${targets.length}`);

        this.setData({
          completedTargets: completedCount
        });
      },
      fail: (err) => {
        console.error('获取目标数据失败:', err);
        // 如果请求失败，设置为0
        this.setData({
          completedTargets: 0
        });
      }
    });
  },

  // 获取并计算习惯统计信息
  loadHabitStats(userId) {
    if (!userId) {
      console.log('用户ID不存在，跳过习惯数据加载');
      return;
    }

    wx.request({
      url: `http://localhost:8080/api/habit/user/${userId}`,
      method: 'GET',
      success: (res) => {
        console.log('习惯数据响应:', res.data);
        
        let habits = [];
        if (res.data && res.data.data && Array.isArray(res.data.data)) {
          habits = res.data.data;
        } else if (res.data && Array.isArray(res.data)) {
          habits = res.data;
        } else if (res.data && res.data.habits && Array.isArray(res.data.habits)) {
          habits = res.data.habits;
        }

        console.log('解析后的习惯数据:', habits);

        // 计算已完成的习惯数量
        const completedCount = habits.filter(habit => {
          // 多种方式判断习惯是否完成
          const completedDays = Number(habit.completedDays || habit.checkInDays || habit.finishedDays || 0);
          const targetDays = Number(habit.targetDays || habit.totalDays || habit.duration || 30);
          
          const progress = targetDays > 0 ? Math.round((completedDays / targetDays) * 100) : 0;
          
          console.log(`习惯 ${habit.habitName || habit.name}: completedDays=${completedDays}, targetDays=${targetDays}, progress=${progress}%`);
          
          // 习惯完成：进度 >= 100% 或者连续打卡天数达到目标天数
          return progress >= 100 || 
                 (habit.streakDays && targetDays && habit.streakDays >= targetDays) ||
                 habit.isCompleted === true;
        }).length;

        console.log(`已完成习惯数量: ${completedCount}/${habits.length}`);

        this.setData({
          completedHabits: completedCount
        });
      },
      fail: (err) => {
        console.error('获取习惯数据失败:', err);
        // 如果请求失败，设置为0
        this.setData({
          completedHabits: 0
        });
      }
    });
  },

  goToSettings() {
    wx.showToast({
      title: '设置功能开发中',
      icon: 'none'
    })
  },
  
  goToAnalytics() {
    wx.navigateTo({
      url: '/pages/analysis/analysis'
    })
  },
  
  goToBackup() {
    wx.showToast({
      title: '数据备份功能开发中',
      icon: 'none'
    })
  },
  
  goToReminders() {
    wx.showToast({
      title: '提醒设置功能开发中',
      icon: 'none'
    })
  },
  
  goToTheme() {
    wx.showToast({
      title: '主题切换功能开发中',
      icon: 'none'
    })
  },
  
  // 下拉刷新事件处理函数
  onPullDownRefresh: function() {
    // 重新加载数据
    const userId = this.data.userId;
    this.loadTargetStats(userId);
    this.loadHabitStats(userId);
    
    // 停止下拉刷新动画
    wx.stopPullDownRefresh();
  }
});