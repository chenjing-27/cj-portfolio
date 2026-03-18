Page({
  data: {
    habitName: '',
    category: '生活',
    categories: ['生活', '学习', '健康', '工作', '其他'],
    categoryIndex: 0,
    customCategory: '',
    targetDays: 21, // 目标天数，默认21天
    // 基础URL配置
    baseUrl: 'http://localhost:8080/api'
  },

  // 用户ID，从本地存储获取（登录后设置）
  get userId() {
    return wx.getStorageSync('userId') || 'fixed_user';
  },

  // 输入习惯名称
  onHabitNameInput(e) {
    this.setData({ habitName: e.detail.value });
  },

  // 返回上一页
  onBackTap() {
    wx.navigateBack();
  },

  // 选择分类
  onCategoryChange(e) {
    const index = e.detail.value;
    const selectedCategory = this.data.categories[index];
    
    this.setData({
      categoryIndex: index,
      category: selectedCategory
    });
    
    // 如果选择了'其他'，清空自定义分类输入
    if (selectedCategory !== '其他') {
      this.setData({
        customCategory: ''
      });
    }
  },
  
  // 自定义分类输入
  onCustomCategoryInput(e) {
    const customCategory = e.detail.value;
    
    this.setData({
      customCategory: customCategory,
      category: customCategory
    });
  },

  // 目标天数输入
  onTargetDaysInput(e) {
    const targetDays = e.detail.value;
    
    this.setData({
      targetDays: targetDays ? parseInt(targetDays) : ''
    });
  },

  // 添加习惯
  addHabit() {
    const { habitName, category, targetDays } = this.data;
    
    // 验证输入
    if (!habitName.trim()) {
      wx.showToast({
        title: '请输入习惯名称',
        icon: 'none'
      });
      return;
    }
    
    wx.showLoading({ title: '添加习惯中' });
    
    // 设置目标天数的默认值
    const finalTargetDays = targetDays || 21;
    
    // 调用后端API添加习惯
    wx.request({
      url: `${this.data.baseUrl}/habit`,
      method: 'POST',
      data: {
        userId: this.userId,
        habitName: habitName.trim(),
        category: category,
        targetDays: finalTargetDays
      },
      success: (res) => {
        if (res.data && res.data.success) {
          wx.showToast({
            title: '习惯添加成功',
            icon: 'success',
            duration: 1500,
            complete: () => {
              // 返回习惯列表页面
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
        console.error('添加习惯失败:', error);
      },
      complete: () => {
        wx.hideLoading();
      }
    });
  }
});