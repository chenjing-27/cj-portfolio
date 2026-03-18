Page({
  data: {
    habits: [],
    currentDate: '',
    completedCount: 0,
    totalCount: 0,
    completionRate: 0,
    maxStreak: 0,
    swipeLeft: {},
    selectedCategory: '全部', // 添加选中分类状态
    categories: ['全部', '健康', '学习', '工作', '生活'], // 默认分类
    baseUrl: 'http://localhost:8080/api'
  },
  
  // 初始化触摸起始位置（避免未定义报错）
  startX: 0,
  startY: 0,
  
  onLoad: function() {
    // 设置当前日期为ISO格式（YYYY-MM-DD）以匹配后端
    const currentDate = new Date().toISOString().split('T')[0];
    // 显式设置baseUrl，确保使用正确的端口
    this.setData({ 
      currentDate, 
      baseUrl: 'http://localhost:8080/api' 
    });
    
    // 加载习惯数据
    this.loadHabits();
  },
  
  onShow: function() {
    // 页面显示时刷新数据
    this.loadHabits();
  },
  
  // 用户ID，从本地存储获取（登录后设置）
  get userId() {
    return wx.getStorageSync('userId') || 'fixed_user';
  },
  
  // 从后端加载习惯数据
  loadHabits: function() {
    wx.showLoading({ title: '加载习惯中' });
    
    wx.request({
      url: `http://localhost:8080/api/habit/user/${this.userId}`,
      header: {
        'content-type': 'application/json'
      },
      method: 'GET',
      success: (res) => {
        if (res.data && res.data.success) {
          let habits = res.data.data || [];
          const currentDate = this.data.currentDate;
          
          // 根据分类获取对应图标
      const getIconByCategory = (category) => {
        const categoryIconMap = {
          '健康': 'heart',
          '学习': 'book',
          '工作': 'briefcase',
          '生活': 'house'
        };
        return categoryIconMap[category] || 'default';
      };
      
      // 为每个习惯添加本地所需的属性，将id转换为数字类型
          habits = habits.map(habit => {
            console.log('原始习惯数据:', habit);
            const category = habit.category || '生活';
            // 如果图标是默认值或者不存在，则根据分类重新设置
            let icon = habit.icon || 'default';
            if (icon === 'default') {
              icon = getIconByCategory(category);
            }
            return {
              id: Number(habit.id),
              name: habit.habitName,
              category: category,
              completed: false, // 初始化为未完成，后续通过API获取实际状态
              streakDays: habit.streakDays || 0,
            lastCompletedDate: habit.lastCheckInDate || '',
            records: habit.records || [],
            icon: icon
            };
          });
          
          console.log('处理后的习惯数据:', habits);
          
          // 提取所有习惯的分类，包括自定义分类
          const defaultCategories = ['全部', '健康', '学习', '工作', '生活'];
          const customCategories = habits
            .map(habit => habit.category)
            .filter((category, index, self) => 
              category && !defaultCategories.includes(category) && self.indexOf(category) === index
            );
          
          // 合并默认分类和自定义分类
          const categories = [...defaultCategories, ...customCategories];
          
          this.setData({ habits, categories });
          this.updateStatistics();
          
          // 获取每个习惯的当天打卡状态
          this.checkAllHabitsStatus();
        } else {
          wx.showToast({
            title: '加载习惯失败',
            icon: 'none'
          });
        }
      },
      fail: (error) => {
        wx.showToast({
          title: '网络错误',
          icon: 'none'
        });
        console.error('加载习惯失败:', error);
      },
      complete: () => {
        wx.hideLoading();
      }
    });
  },
  
  // 获取所有习惯的当天打卡状态
  checkAllHabitsStatus: function() {
    const habits = this.data.habits;
    habits.forEach(habit => {
      this.checkHabitStatus(habit.id);
    });
  },
  
  // 获取单个习惯的当天打卡状态
  checkHabitStatus: function(habitId) {
    // 确保habitId是数字类型
    const habitIdNum = Number(habitId);
    
    // 使用GET请求和URL参数，匹配后端接口
    const url = `http://localhost:8080/api/habit/check-in/status?userId=${this.userId}&habitId=${habitIdNum}`;
    wx.request({
      url: url,
      header: {
        'content-type': 'application/json'
      },
      method: 'GET',
      data: {},
      success: (res) => {
        if (res.data && res.data.success) {
          const isCheckedIn = res.data.data;
          
          // 更新习惯的完成状态，使用数字类型比较id
          let habits = [...this.data.habits];
          const index = habits.findIndex(h => h.id === habitIdNum);
          
          if (index !== -1) {
            habits[index].completed = isCheckedIn;
            this.setData({ habits });
            this.updateStatistics();
          }
        }
      },
      fail: (error) => {
        console.error('获取打卡状态失败:', error);
      }
    });
  },
  
  // 点击打卡按钮事件
  toggleHabit: function(e) {
    const id = Number(e.currentTarget.dataset.id);
    const habit = this.data.habits.find(h => h.id === id);
    
    if (!habit) return;
    
    if (habit.completed) {
      // 如果已经完成，显示取消打卡确认对话框
      wx.showModal({
        title: '确认取消打卡',
        content: '确定要取消今天的打卡吗？这将影响您的连续打卡记录。',
        cancelText: '取消',
        confirmText: '确定',
        success: (res) => {
          if (res.confirm) {
            this.cancelCheckIn(id);
          }
        }
      });
    } else {
      // 如果未完成，执行打卡操作
      wx.showLoading({ title: '打卡中' });
      
      // 调用后端打卡API，确保habitId是数字类型
      wx.request({
        url: `http://localhost:8080/api/habit/check-in?userId=${this.userId}&habitId=${Number(id)}&durationHours=0`,
        header: {
          'content-type': 'application/json'
        },
        method: 'POST',
        data: {},
        success: (res) => {
          // 后端返回Response对象，布尔值在data字段中
          if (res.data && res.data.success) {
            const isCheckedIn = res.data.data;
            
            // 更新本地习惯状态
            let habits = [...this.data.habits];
            const index = habits.findIndex(h => h.id === id);
            
            if (index !== -1) {
              habits[index].completed = isCheckedIn;
              habits[index].streakDays = isCheckedIn ? habits[index].streakDays + 1 : Math.max(0, habits[index].streakDays - 1);
              this.setData({ habits });
              this.updateStatistics();
              
              // 显示提示信息
              wx.showToast({
                title: '打卡成功',
                icon: 'success',
                duration: 1000
              });
            }
          } else {
            wx.showToast({
              title: res.data.message || '操作失败',
              icon: 'none'
            });
          }
        },
        fail: (error) => {
          wx.showToast({
            title: '网络错误',
            icon: 'none'
          });
          console.error('打卡请求失败:', error);
        },
        complete: () => {
          wx.hideLoading();
        }
      });
    }
  },
  
  // 长按习惯卡片触发取消打卡确认
  longPressHabit: function(e) {
    const id = e.currentTarget.dataset.id;
    const habit = this.data.habits.find(h => h.id === id);
    
    if (!habit || !habit.completed) return;
    
    // 显示取消打卡确认对话框
    wx.showModal({
      title: '确认取消打卡',
      content: '确定要取消今天的打卡吗？这将影响您的连续打卡记录。',
      cancelText: '取消',
      confirmText: '确定',
      success: (res) => {
        if (res.confirm) {
          this.cancelCheckIn(id);
        }
      }
    });
  },
  
  // 执行取消打卡操作
  cancelCheckIn: function(habitId) {
    const habitIdNum = Number(habitId);
    
    wx.showLoading({ title: '取消打卡中' });
    
    // 调用后端取消打卡API
    wx.request({
      url: `http://localhost:8080/api/habit/check-in?userId=${this.userId}&habitId=${habitIdNum}`,
      header: {
        'content-type': 'application/json'
      },
      method: 'DELETE',
      data: {},
      success: (res) => {
        if (res.data && res.data.success) {
          // 更新本地习惯状态
          let habits = [...this.data.habits];
          const index = habits.findIndex(h => h.id === habitIdNum);
          
          if (index !== -1) {
            habits[index].completed = false;
            // 更新连续天数（减1，但不小于0）
            habits[index].streakDays = Math.max(0, habits[index].streakDays - 1);
            this.setData({ habits });
            this.updateStatistics();
            
            // 显示成功提示
            wx.showToast({
              title: '取消打卡成功',
              icon: 'success',
              duration: 1000
            });
          }
        } else {
          wx.showToast({
            title: res.data.message || '取消打卡失败',
            icon: 'none'
          });
        }
      },
      fail: (error) => {
        wx.showToast({
          title: '网络错误',
          icon: 'none'
        });
        console.error('取消打卡请求失败:', error);
      },
      complete: () => {
        wx.hideLoading();
      }
    });
  },
  
  // 分类筛选方法
  filterByCategory: function(e) {
    const category = e.currentTarget.dataset.category;
    this.setData({ selectedCategory: category });
    this.updateStatistics();
  },

  updateStatistics: function() {
    // 获取筛选后的习惯列表
    const filteredHabits = this.data.selectedCategory === '全部' 
      ? this.data.habits 
      : this.data.habits.filter(h => h.category === this.data.selectedCategory);
    
    const totalCount = filteredHabits.length;
    const completedCount = filteredHabits.filter(h => h.completed).length;
    const completionRate = totalCount > 0 ? Math.round((completedCount / totalCount) * 100) : 0;
    const maxStreak = filteredHabits.reduce((max, h) => Math.max(max, h.streakDays || 0), 0);
    
    this.setData({
      totalCount,
      completedCount,
      completionRate,
      maxStreak
    });
  },
  
  // 修复：通过 wxs 暴露给模板（原方法无法直接在 wxml 中调用）
  // 需在页面 wxml 头部添加对应的 wxs 引用（见下方说明）
  getIconClass: function(icon) {
    const iconMap = {
      water: 'water-icon',
      book: 'book-icon',
      sport: 'sport-icon',
      run: 'sport-icon',
      heart: 'heart-icon',
      study: 'study-icon',
      sleep: 'sleep-icon',
      briefcase: 'briefcase-icon',
      house: 'house-icon',
      default: 'default-icon'
    };
    return iconMap[icon] || '';
  },
  
  navigateToAddHabit: function() {
    wx.navigateTo({
      url: '/pages/add-habit/add-habit'
    });
  },
  
  // 跳转到数据分析页面
  navigateToAnalysis: function() {
    wx.navigateTo({
      url: '/pages/analysis/analysis'
    });
  },
  
  deleteHabit: function(e) {
    const id = e.currentTarget.dataset.id;
    const habit = this.data.habits.find(h => h.id === id);
    if (!habit) return;
    
    wx.showModal({
      title: '删除习惯',
      content: `确定要删除习惯「${habit.name}」吗？删除后数据将无法恢复。`,
      success: (res) => {
        if (res.confirm) {
          wx.showLoading({ title: '删除中' });
          
          // 调用后端删除API
          wx.request({
            url: `http://localhost:8080/api/habit/${id}`,
            header: {
              'content-type': 'application/json'
            },
            method: 'DELETE',
            success: (res) => {
              if (res.data && res.data.success) {
                // 更新本地习惯列表
                const habits = this.data.habits.filter(h => h.id !== id);
                const swipeLeft = { ...this.data.swipeLeft };
                delete swipeLeft[id];
                
                this.setData({ habits, swipeLeft });
                this.updateStatistics();
                
                wx.showToast({
                  title: '习惯已删除',
                  icon: 'success',
                  duration: 1500
                });
              } else {
                wx.showToast({
                  title: '删除失败',
                  icon: 'none'
                });
              }
            },
            fail: (error) => {
              wx.showToast({
                title: '网络错误',
                icon: 'none'
              });
              console.error('删除习惯失败:', error);
            },
            complete: () => {
              wx.hideLoading();
            }
          });
        }
      }
    });
  },
  
  onTouchStart: function(e) {
    const currentId = e.currentTarget.dataset.id;
    this.closeOtherSwipeItems(currentId);
    
    // 记录触摸起始位置
    this.startX = e.touches[0].clientX;
    this.startY = e.touches[0].clientY;
  },
  
  onTouchMove: function(e) {
    const currentX = e.touches[0].clientX;
    const currentY = e.touches[0].clientY;
    const id = e.currentTarget.dataset.id;
    
    const moveX = this.startX - currentX;
    const moveY = Math.abs(this.startY - currentY);
    
    // 水平滑动判断
    if (Math.abs(moveX) > Math.abs(moveY) * 3) {
      const offsetX = -Math.min(moveX, 140); // 限制最大左滑距离
      const swipeLeft = { ...this.data.swipeLeft, [id]: offsetX };
      this.setData({ swipeLeft });
    }
  },
  
  onTouchEnd: function(e) {
    const id = e.currentTarget.dataset.id;
    const currentOffset = this.data.swipeLeft[id] || 0;
    const finalOffset = currentOffset < -70 ? -140 : 0; // 过半则展开，否则收回
    
    const swipeLeft = { ...this.data.swipeLeft, [id]: finalOffset };
    this.setData({ swipeLeft });
  },
  
  closeOtherSwipeItems: function(currentId) {
    const swipeLeft = {};
    // 只保留当前项的滑动状态，其余重置为0
    for (const id in this.data.swipeLeft) {
      swipeLeft[id] = id === String(currentId) ? this.data.swipeLeft[id] : 0;
    }
    this.setData({ swipeLeft });
  }
});