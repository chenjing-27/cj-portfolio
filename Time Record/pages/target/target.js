Page({
  data: {
    targets: [],
    longTermTargets: [],
    currentDate: '',
    averageProgress: 0,
    totalHoursSpent: 0,
    totalCompletedDays: 0
  },
  
  onLoad() {
    this.loadTargets()
    this.setCurrentDateTime()
  },
  
  // 用户ID，从本地存储获取（登录后设置）
  get userId() {
    return wx.getStorageSync('userId') || 'fixed_user';
  },

  loadTargets() {
    // 加载目标数据
    
    wx.request({
      url: 'http://localhost:8080/api/goal/user/' + this.userId,
      method: 'GET',
      success: (res) => {
        if (res.data && res.data.data) {
          // 数据加载成功
        }
        
        if (res.data && res.data.success) {
          let targets = res.data.data || [];
          // 过滤掉ID无效的目标
          targets = targets.filter(target => {
            if (!target.id || isNaN(Number(target.id))) {
              console.error('发现无效的目标ID:', target.id);
              return false;
            }
            return true;
          });
    
          // 为每个目标添加统计信息并按类型分类
          const longTermTargets = [];
          let totalTimeSpent = 0;
          let totalCompletedDays = 0;
          let totalProgress = 0;
          
          // 创建一个新的targets数组，确保每个目标都有正确的默认值
          const processedTargets = targets.map(target => {
            // 确保有默认值（适配后端数据结构）
            const totalTimeSpentVal = target.totalHours ? target.totalHours * 60 : 0; // 后端返回小时，转换为分钟
            const completedDaysVal = target.completedDays || 0;
            const targetDaysVal = target.totalDays || 30; // 后端字段名是totalDays
            
            // 基于完成时间计算进度，与数据分析界面保持一致
            const totalHoursVal = target.totalHours || 0; // 后端字段名是totalHours
            const targetHoursVal = target.targetHours || 1; // 与数据分析界面一致，如果为空用1作为默认值
            const calculatedProgress = this.calculateProgressByTimeHours(totalHoursVal, targetHoursVal); // 强制重新计算进度，不使用后端返回的progress
            
            // 预格式化时间
            const formattedTime = this.formatDuration(totalTimeSpentVal);
            
            const targetWithStats = {
              id: Number(target.id), // 统一使用数字类型的id
              name: target.goalName, // 后端字段名是goalName
              type: 'long', // 后端没有type字段，默认设为long
              createdDate: target.startDate, // 后端字段名是startDate
              targetDays: targetDaysVal,
              targetHours: targetHoursVal, // 目标总时长（小时）
              endDate: target.endDate,
              totalTimeSpent: totalTimeSpentVal,
              completedHours: totalHoursVal, // 已完成小时数
              totalHours: totalHoursVal, // 已完成小时数（别名）
              completedDays: completedDaysVal,
              lastCheckInDate: target.updateTime || '无',
              progress: calculatedProgress,
              formattedTime: formattedTime,
              原始ID: target.id, // 添加原始ID用于调试
              completed: false, // 初始化为false，后续将通过API获取实际状态
              // 计算剩余天数
              daysLeft: this.calculateDaysLeft(target.endDate)
            };
            
            // 累加统计数据
            totalTimeSpent += targetWithStats.totalTimeSpent;
            totalCompletedDays += targetWithStats.completedDays;
            totalProgress += targetWithStats.progress;
            
            // 按目标类型分类
            longTermTargets.push(targetWithStats);
            
            return targetWithStats;
          });
          
          // 使用处理后的目标数组
          targets = processedTargets;
          
          // 计算平均进度
          const averageProgress = longTermTargets.length > 0 ? Number((totalProgress / longTermTargets.length).toFixed(1)) : 0;
          // 使用formatDuration方法格式化总用时，与单个目标显示保持一致
          const totalHoursSpent = this.formatDuration(totalTimeSpent);
          
          this.setData({
            targets,
            longTermTargets,
            averageProgress,
            totalHoursSpent,
            totalCompletedDays
          });
          
          // 为每个目标获取打卡状态
          longTermTargets.forEach(target => {
            this.getCheckInStatus(target.id);
          });
        } else {
          console.error('API响应错误:', res.data);
        }
      },
      fail: (error) => {
        console.error('=== 请求后端API失败 ===');
        console.error('错误信息:', error);
        console.error('错误类型:', typeof error);
        console.error('错误内容:', JSON.stringify(error));
        
        wx.showToast({
          title: '加载目标失败',
          icon: 'none',
          duration: 1500
        });
        
        // 失败时使用本地存储数据作为备用
        let localTargets = wx.getStorageSync('targets') || [];
        console.log('=== 尝试使用本地数据 ===');
        console.log('本地存储的目标数量:', localTargets.length);
        
        if (localTargets.length > 0) {
          // 使用本地数据处理逻辑
          this.processLocalTargets(localTargets);
        }
      },
      complete: () => {

      }
    });
},

// 处理本地存储的目标数据（备用）
processLocalTargets(targets) {
  const longTermTargets = [];
  let totalTimeSpent = 0;
  let totalCompletedDays = 0;
  let totalProgress = 0;
  
  const processedTargets = targets.map(target => {
    const totalTimeSpentVal = target.totalTimeSpent || 0;
    const completedDaysVal = target.completedDays || 0;
    const targetDaysVal = target.targetDays || 30;
    
    // 获取完成小时数和目标小时数，用于进度计算
    const totalHoursVal = target.totalHours || 0;
    const targetHoursVal = target.targetHours || 1; // 如果为空用1作为默认值
    const calculatedProgress = this.calculateProgressByTimeHours(totalHoursVal, targetHoursVal); // 使用完成时间计算进度，与数据分析界面保持一致
    const formattedTime = this.formatDuration(totalTimeSpentVal);
    
    const targetWithStats = {
      ...target,
      totalTimeSpent: totalTimeSpentVal,
      completedDays: completedDaysVal,
      targetDays: targetDaysVal,
      lastCheckInDate: target.lastCheckInDate || '无',
      progress: calculatedProgress,
      formattedTime: formattedTime,
      daysLeft: this.calculateDaysLeft(target.endDate)
    };
    
    totalTimeSpent += targetWithStats.totalTimeSpent;
    totalCompletedDays += targetWithStats.completedDays;
    totalProgress += targetWithStats.progress;
    
    longTermTargets.push(targetWithStats);
    
    return targetWithStats;
  });
  
  const averageProgress = longTermTargets.length > 0 ? Number((totalProgress / longTermTargets.length).toFixed(1)) : 0;
  const totalHoursSpent = this.formatDuration(totalTimeSpent);
  
  this.setData({
    targets: processedTargets,
    longTermTargets,
    averageProgress,
    totalHoursSpent,
    totalCompletedDays
  });
},
  
  // 计算平均进度
  calculateAverageProgress() {
    const targets = this.data.longTermTargets;
    if (targets.length === 0) {
      this.setData({
        averageProgress: 0,
        totalHoursSpent: this.formatDuration(0),
        totalCompletedDays: 0
      });
      return;
    }
    
    // 计算平均进度
    const totalProgress = targets.reduce((sum, target) => sum + (target.progress || 0), 0);
    const averageProgress = Math.round(totalProgress / targets.length);
    
    // 计算总体统计
    const totalTimeSpent = targets.reduce((sum, target) => sum + (target.totalTimeSpent || 0), 0);
    const totalCompletedDays = targets.reduce((sum, target) => sum + (target.completedDays || 0), 0);
    
    this.setData({
      averageProgress: averageProgress,
      totalHoursSpent: this.formatDuration(totalTimeSpent),
      totalCompletedDays: totalCompletedDays
    })
    console.log('单个目标累计时间更新检查:', targets.map(t => ({ name: t.name, totalTimeSpent: t.totalTimeSpent || 0 })))
    
    // 更新长期目标的详细数据
    this.updateLongTermTargetsDetails()
  },
  
  // 更新长期目标的详细数据
  updateLongTermTargetsDetails() {
    const targets = this.data.longTermTargets;
    const updatedTargets = targets.map(target => {
      // 重新计算基于完成时间的进度，与数据分析界面保持一致
      const totalHoursVal = target.completedHours || target.totalHours || 0;
      const targetHoursVal = target.targetHours || 1; // 与数据分析界面一致
      target.progress = this.calculateProgressByTimeHours(totalHoursVal, targetHoursVal);
      
      // 更新剩余天数
      target.daysLeft = this.calculateDaysLeft(target.endDate);
      
      // 确保每个目标都有formattedTime字段
      if (!target.formattedTime) {
        target.formattedTime = this.formatDuration(target.totalTimeSpent || 0);
      }
      
      return target;
    });
    
    this.setData({
      longTermTargets: updatedTargets
    });
  },
  
  // 跳转到添加时间记录页面并选择特定目标
  navigateToAddTimeWithTarget(e) {
    const { id } = e.currentTarget.dataset;
    // 直接使用数字类型的id进行比较
    const targetId = Number(id);
    
    console.log('点击打卡按钮 - 调试信息:', {
      原始ID: id,
      转换后ID: targetId,
      longTermTargets: this.data.longTermTargets.map(t => ({ 
        id: t.id, 
        name: t.name,
        原始ID: t.原始ID,
        id类型: typeof t.id,
        targetId类型: typeof targetId,
        是否相等: t.id === targetId,
        Number比较: t.id == targetId,
        String比较: t.id + '' === id + ''
      }))
    });
    
    // 获取当前的longTermTargets数据
    let { longTermTargets } = this.data;
    
    // 查找目标 - 尝试多种匹配方式
    let target = longTermTargets.find(t => t.id === targetId);
    
    // 如果严格匹配失败，尝试宽松匹配
    if (!target) {
      console.log('严格匹配失败，尝试宽松匹配...');
      target = longTermTargets.find(t => t.id == targetId);
    }
    
    // 如果宽松匹配也失败，尝试字符串匹配
    if (!target) {
      console.log('宽松匹配失败，尝试字符串匹配...');
      target = longTermTargets.find(t => t.id + '' === id + '');
    }
    
    // 如果找不到目标，尝试重新加载数据后再次查找
    if (!target) {
      wx.showLoading({
        title: '加载中...',
        mask: true
      });
      
      // 重新加载目标数据
      return this.loadTargetsWithCallback(() => {
        // 加载完成后再次查找目标
        longTermTargets = this.data.longTermTargets;
        target = longTermTargets.find(t => t.id === targetId);
        
        wx.hideLoading();
        
        if (!target) {
          wx.showToast({
            title: '目标不存在或已删除',
            icon: 'none'
          });
          console.error('找不到目标的原因:', {
            targetId: targetId,
            longTermTargets: longTermTargets.map(t => ({ id: t.id, name: t.name }))
          });
          return;
        }
        
        // 跳转到添加时间记录页面
        this.navigateToAddTimeRecordPage(target);
      });
    }
    
    // 如果找到目标，直接跳转
    this.navigateToAddTimeRecordPage(target);
  },
  
  // 加载目标数据并执行回调
  loadTargetsWithCallback(callback) {
    console.log('=== loadTargetsWithCallback 开始 ===');
    console.log('用户ID:', this.userId);
    console.log('回调函数:', callback ? '已提供' : '未提供');
    
    wx.request({
      url: 'http://localhost:8080/api/goal/user/' + this.userId,
      method: 'GET',
      success: (res) => {
        console.log('=== loadTargetsWithCallback API响应 ===');
        console.log('响应状态:', res.statusCode);
        console.log('API响应:', res.data);
        
        if (res.data && res.data.success) {
          let targets = res.data.data || [];
          console.log('=== loadTargetsWithCallback 数据处理 ===');
          console.log('后端返回的目标数量:', targets.length);
          console.log('后端返回的目标:', targets.map(t => ({ id: t.id, name: t.goalName, totalHours: t.totalHours, completedDays: t.completedDays })));
          
          // 宽松过滤条件，允许字符串类型的数字ID
          const originalCount = targets.length;
          targets = targets.filter(target => {
            // 检查ID是否存在且不为空
            if (!target.id && target.id !== 0) {
              console.error('发现无效的目标ID:', target.id);
              return false;
            }
            // 允许字符串类型的数字ID
            const idNum = Number(target.id);
            if (isNaN(idNum)) {
              console.error('发现非数字的目标ID:', target.id);
              return false;
            }
            return true;
          });
          console.log('=== loadTargetsWithCallback ID过滤后 ===');
          console.log('过滤前目标数量:', originalCount);
          console.log('过滤后目标数量:', targets.length);
          console.log('被过滤的目标:', originalCount - targets.length, '个');
          
          // 添加后端原始数据的详细检查
          console.log('=== 后端原始数据检查 ===');
          res.data.data.forEach((target, index) => {
            console.log(`目标${index + 1}:`, {
              id: target.id,
              id类型: typeof target.id,
              goalName: target.goalName,
              totalHours: target.totalHours,
              completedDays: target.completedDays,
              转换为数字: Number(target.id),
              是否为NaN: isNaN(Number(target.id))
            });
          });
    
          // 为每个目标添加统计信息并按类型分类
          const longTermTargets = [];
          let totalTimeSpent = 0;
          let totalCompletedDays = 0;
          let totalProgress = 0;
          
          // 创建一个新的targets数组，确保每个目标都有正确的默认值
          const processedTargets = targets.map(target => {
            // 确保有默认值（适配后端数据结构）
            const totalTimeSpentVal = target.totalHours ? target.totalHours * 60 : 0; // 后端返回小时，转换为分钟
            const completedDaysVal = target.completedDays || 0;
            const targetDaysVal = target.totalDays || 30; // 后端字段名是totalDays
            
            // 基于完成时间计算进度，与数据分析界面保持一致
            const totalHoursVal = target.totalHours || 0; // 后端字段名是totalHours
            const targetHoursVal = target.targetHours || 1; // 与数据分析界面一致，如果为空用1作为默认值
            const calculatedProgress = this.calculateProgressByTimeHours(totalHoursVal, targetHoursVal); // 强制重新计算进度，不使用后端返回的progress
            
            // 预格式化时间
            const formattedTime = this.formatDuration(totalTimeSpentVal);
            
            const targetWithStats = {
              id: Number(target.id), // 统一使用数字类型的id
              name: target.goalName, // 后端字段名是goalName
              type: 'long', // 后端没有type字段，默认设为long
              createdDate: target.startDate, // 后端字段名是startDate
              targetDays: targetDaysVal,
              targetHours: targetHoursVal, // 目标总时长（小时）
              endDate: target.endDate,
              totalTimeSpent: totalTimeSpentVal,
              completedHours: totalHoursVal, // 已完成小时数
              totalHours: totalHoursVal, // 已完成小时数（别名）
              completedDays: completedDaysVal,
              lastCheckInDate: target.updateTime || '无',
              progress: calculatedProgress,
              formattedTime: formattedTime,
              completed: false, // 初始化为false，后续将通过API获取实际状态
              // 计算剩余天数
              daysLeft: this.calculateDaysLeft(target.endDate)
            };
            
            // 累加统计数据
            totalTimeSpent += targetWithStats.totalTimeSpent;
            totalCompletedDays += targetWithStats.completedDays;
            totalProgress += targetWithStats.progress;
            
            // 按目标类型分类
            console.log('=== loadTargetsWithCallback 正在处理目标 ===');
            console.log('目标ID:', target.id, '名称:', target.goalName);
            console.log('处理后的目标数据:', {
              id: Number(target.id),
              name: target.goalName,
              totalTimeSpent: totalTimeSpentVal,
              completedDays: completedDaysVal
            });
            longTermTargets.push(targetWithStats);
            console.log('当前longTermTargets数组长度:', longTermTargets.length);
            
            return targetWithStats;
          });
          
          console.log('=== loadTargetsWithCallback 数据处理完成 ===');
          console.log('处理后的目标数组长度:', processedTargets.length);
          console.log('longTermTargets数组长度:', longTermTargets.length);
          console.log('longTermTargets内容:', longTermTargets.map(t => ({ id: t.id, name: t.name, totalTimeSpent: t.totalTimeSpent })));
          
          // 使用处理后的目标数组
          targets = processedTargets;
          
          // 计算平均进度
          const averageProgress = longTermTargets.length > 0 ? Number((totalProgress / longTermTargets.length).toFixed(1)) : 0;
          // 使用formatDuration方法格式化总用时，与单个目标显示保持一致
          const totalHoursSpent = this.formatDuration(totalTimeSpent);
          
          console.log('=== loadTargetsWithCallback 准备设置数据 ===');
          console.log('即将设置的数据:', {
            targets: targets.length,
            longTermTargets: longTermTargets.length,
            averageProgress,
            totalHoursSpent,
            totalCompletedDays,
            longTermTargetsDetails: longTermTargets.map(t => ({ id: t.id, name: t.name, totalTimeSpent: t.totalTimeSpent }))
          });
          
          this.setData({
            targets,
            longTermTargets,
            averageProgress,
            totalHoursSpent,
            totalCompletedDays
          });
          
          console.log('=== loadTargetsWithCallback 数据设置完成 ===');
          console.log('设置后的data.longTermTargets:', this.data.longTermTargets.length);
          console.log('设置后的data.longTermTargets内容:', this.data.longTermTargets.map(t => ({ id: t.id, name: t.name })));
          
          // 为每个目标获取打卡状态
          console.log('=== loadTargetsWithCallback 开始获取打卡状态 ===');
          console.log('需要获取打卡状态的目标数量:', longTermTargets.length);
          longTermTargets.forEach(target => {
            console.log('正在获取目标', target.id, '的打卡状态');
            this.getCheckInStatus(target.id);
          });
          
          console.log('目标加载完成 - 累计时间检查:', {
            totalTimeSpent,
            formattedTotalHoursSpent: totalHoursSpent,
            longTermTargetsData: longTermTargets.map(t => ({ 
              name: t.name, 
              totalTimeSpent: t.totalTimeSpent || 0,
              formattedTime: this.formatDuration(t.totalTimeSpent || 0)
            }))
          });
          
          // 执行回调
          console.log('=== loadTargetsWithCallback 执行回调 ===');
          if (callback) {
            console.log('开始执行回调函数');
            callback();
          } else {
            console.log('没有提供回调函数');
          }
        }
      },
      fail: (error) => {
        console.error('请求后端API失败:', error);
        wx.showToast({
          title: '加载目标失败',
          icon: 'none',
          duration: 1500
        });
        
        // 失败时使用本地存储数据作为备用
        let localTargets = wx.getStorageSync('targets') || [];
        if (localTargets.length > 0) {
          // 使用本地数据处理逻辑
          this.processLocalTargets(localTargets);
          // 执行回调
          if (callback) {
            callback();
          }
        } else {
          wx.hideLoading();
          wx.showToast({
            title: '无法加载目标数据',
            icon: 'none'
          });
        }
      },
      complete: () => {
        console.log('目标加载请求完成');
      }
    });
  },
  
  // 跳转到添加时间记录页面的通用方法
  navigateToAddTimeRecordPage(target) {
    wx.navigateTo({
      url: `/pages/add-time-record/add-time-record?targetId=${target.id}&name=${encodeURIComponent(target.name)}&type=${target.type || 'goal'}`
    });
  },
  
  // 格式化日期
  formatDate(date) {
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');
    return `${year}-${month}-${day}`;
  },
  
  // 页面显示时自动刷新数据
  onShow() {
    // 每次页面显示时重新加载目标数据，确保从时间记录页面返回时能看到最新的累计时间
    this.loadTargets();
    this.setCurrentDateTime();
  },

  // 记录打卡日志
  recordCheckIn(targetId, targetName, duration) {
    let checkInLogs = wx.getStorageSync('checkInLogs') || []
    
    checkInLogs.push({
      id: Date.now().toString(),
      targetId,
      targetName,
      duration,
      timestamp: new Date().toISOString(),
      date: new Date().toLocaleDateString(),
      time: new Date().toLocaleTimeString()
    })
    
    wx.setStorageSync('checkInLogs', checkInLogs)
  },
  

  
  // 更新目标进度（在时间记录后调用）
  updateTargetProgressAfterRecord(targetId, addedMinutes) {
    // 将分钟转换为小时（后端使用小时单位）
    const addedHours = addedMinutes / 60;
    
    // 调用后端API进行打卡和进度更新，使用请求体传递参数
      wx.request({
        url: `http://localhost:8080/api/goal/check-in`,
        method: 'POST',
        header: {
          'content-type': 'application/json'
        },
        data: {
          userId: this.userId,
          goalId: parseInt(targetId),
          durationHours: addedHours
        },
      success: (res) => {
        if (res.data && res.data.success) {
          // 重新加载所有目标数据以获取最新进度
          this.loadTargets();
          
          // 显示进度更新提示
          wx.showToast({
            title: '进度已更新！',
            icon: 'success',
            duration: 1500
          });
        } else {
          wx.showToast({
            title: '进度更新失败',
            icon: 'none'
          });
        }
      },
      fail: (error) => {
        console.error('更新进度API请求失败:', error);
        wx.showToast({
          title: '网络请求失败',
          icon: 'none'
        });
      }
    });
  },
  
  getTargetTimeStats(targetId) {
    const records = wx.getStorageSync('timeRecords') || []
    const targetRecords = records.filter(record => record.targetId === targetId)
    
    const totalDuration = targetRecords.reduce((sum, record) => sum + record.duration, 0)
    const recordCount = targetRecords.length
    let lastRecordDate = '无'
    
    if (recordCount > 0) {
      const sortedRecords = [...targetRecords].sort((a, b) => 
        new Date(b.date) - new Date(a.date)
      )
      lastRecordDate = new Date(sortedRecords[0].date).toLocaleDateString()
    }
    
    return { totalDuration, recordCount, lastRecordDate }
  },
  
  setCurrentDateTime() {
    const date = new Date()
    const year = date.getFullYear()
    const month = String(date.getMonth() + 1).padStart(2, '0')
    const day = String(date.getDate()).padStart(2, '0')
    const weekDay = ['周日', '周一', '周二', '周三', '周四', '周五', '周六'][date.getDay()]
    const hours = String(date.getHours()).padStart(2, '0')
    const minutes = String(date.getMinutes()).padStart(2, '0')
    
    this.setData({
      currentDate: `${year}.${month}.${day} ${weekDay}`,
      currentTime: `${hours}:${minutes}`
    })
  },
  
  // 计算基于完成天数的进度，保留两位小数
  calculateProgressByTime(completedDays, targetTotalDays) {
    if (targetTotalDays <= 0) return 0;
    const progress = (completedDays / targetTotalDays) * 100;
    return Math.min(100, Math.round(progress * 100) / 100); // 保留两位小数
  },
  
  // 计算基于完成时间的进度，与数据分析界面保持一致
  calculateProgressByTimeHours(completedHours, targetTotalHours) {
    // 强制转换为数字类型，防止字符串干扰计算
    const completed = Number(completedHours) || 0;
    const target = Number(targetTotalHours) || 1;
    
    // 简单的进度计算
    const progress = (completed / target) * 100;
    const finalProgress = Math.min(100, Math.round(progress * 100) / 100); // 保留两位小数
    
    return finalProgress;
  },
  
  // 计算剩余天数
  calculateDaysLeft(endDate) {
    if (!endDate) return null
    
    const now = new Date()
    const end = new Date(endDate)
    const diffTime = end - now
    const diffDays = Math.ceil(diffTime / (1000 * 60 * 60 * 24))
    
    return Math.max(0, diffDays)
  },
  
  // 获取图标类名
  getIconClass(type) {
    const iconMap = {
      'sport': 'icon-sport',
      'study': 'icon-study',
      'work': 'icon-work',
      'food': 'icon-food',
      'rest': 'icon-rest'
    }
    return iconMap[type] || 'icon-default'
  },

  // 长按目标项事件处理
  onLongPressTarget(e) {
    const { id } = e.currentTarget.dataset;
    const that = this;
    
    wx.showActionSheet({
      itemList: ['取消打卡', '删除目标'],
      success(res) {
        if (res.tapIndex === 0) {
          // 用户选择了取消打卡
          that.showCancelCheckInConfirm(id);
        } else if (res.tapIndex === 1) {
          // 用户选择了删除目标
          wx.showModal({
            title: '确认删除',
            content: '确定要删除这个目标吗？删除后不可恢复。',
            success(modalRes) {
              if (modalRes.confirm) {
                that.deleteTarget(id);
              }
            }
          });
        }
      },
      fail(res) {
        console.log('操作失败', res.errMsg);
      }
    });
  },

  // 显示取消打卡确认对话框
  showCancelCheckInConfirm(param) {
    // 处理两种调用方式：1. 直接传入id 2. 传入event对象
    const goalId = typeof param === 'string' || typeof param === 'number' ? param : param.currentTarget.dataset.id;
    wx.showModal({
      title: '确认取消打卡',
      content: '确定要取消今天的目标打卡吗？这将影响您的目标完成进度。',
      cancelText: '取消',
      confirmText: '确定',
      success: (res) => {
        if (res.confirm) {
          this.cancelCheckInGoal(goalId);
        }
      }
    });
  },

  // 执行目标取消打卡操作
  cancelCheckInGoal(goalId) {
    const goalIdNum = Number(goalId);
    
    wx.showLoading({ title: '取消打卡中' });
    
    // 调用后端取消打卡API
    wx.request({
      url: `http://localhost:8080/api/goal/check-in`,
      method: 'DELETE',
      header: {
        'content-type': 'application/json'
      },
      data: {
        userId: this.userId,
        goalId: goalIdNum
      },
      success: (res) => {
        if (res.data && res.data.success) {
          // 重新加载目标数据以更新状态
          this.loadTargets();
          
          // 显示成功提示
          wx.showToast({
            title: '取消打卡成功',
            icon: 'success',
            duration: 1500
          });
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

  // 删除目标 - 使用后端API
  deleteTarget(targetId) {
    // 调用后端API删除目标
    wx.request({
      url: 'http://localhost:8080/api/goal/' + targetId,
      method: 'DELETE',
      success: (res) => {
        if (res.data && res.data.success) {
          // 重新加载目标数据
          this.loadTargets();
          
          wx.showToast({
            title: '删除成功',
            icon: 'success',
            duration: 1500
          });
        } else {
          wx.showToast({
            title: '删除目标失败',
            icon: 'none'
          });
        }
      },
      fail: (error) => {
        console.error('删除目标API请求失败:', error);
        wx.showToast({
          title: '网络请求失败',
          icon: 'none'
        });
      }
    });
  },
  
  // 新增目标 - 使用后端API
  addNewTarget: function() {
    wx.navigateTo({
      url: '/pages/add-target/add-target'
    });
  },
  
  // 格式化时间显示
  formatDuration(minutes) {
    // 添加防御性编程，确保minutes是数字
    const mins = typeof minutes === 'number' ? minutes : 0;
    
    if (mins < 60) {
      return `${mins}分钟`
    } else {
      const hours = Math.floor(mins / 60)
      const remainingMins = mins % 60
      return remainingMins > 0 ? `${hours}小时${remainingMins}分钟` : `${hours}小时`
    }
  },
  
  // 获取目标打卡状态
  getCheckInStatus(goalId) {
    const goalIdNum = Number(goalId);
    
    wx.request({
      url: `http://localhost:8080/api/goal/check-in/status?userId=${this.userId}&goalId=${goalIdNum}`,
      method: 'GET',
      success: (res) => {
        if (res.data && res.data.success) {
          const isCheckedIn = res.data.data;
          
          // 更新目标的完成状态
          let longTermTargets = [...this.data.longTermTargets];
          const index = longTermTargets.findIndex(t => t.id === goalIdNum);
          
          if (index !== -1) {
            longTermTargets[index].completed = isCheckedIn;
            this.setData({ longTermTargets });
          }
        }
      },
      fail: (error) => {
        console.error('获取目标打卡状态失败:', error);
      }
    });
  },
  
  // 调试函数 - 手动刷新所有目标数据和统计信息
  refreshAllData() {
    console.log('手动刷新数据开始');
    // 直接从后端重新加载目标数据
    this.loadTargets();
    console.log('手动刷新数据完成');
  },
  
  // 下拉刷新事件处理函数
  onPullDownRefresh: function() {
    // 重新加载目标数据
    this.loadTargets();
    // 停止下拉刷新动画
    wx.stopPullDownRefresh();
  },
  
  // 跳转到数据分析页面
  navigateToAnalysis: function() {
    wx.navigateTo({
      url: '/pages/analysis/analysis'
    });
  },

  // 简单调试函数 - 检查进度计算问题
  simpleDebug() {
    console.log('=== 简单调试：检查进度计算问题 ===');
    
    const targets = this.data.longTermTargets || [];
    console.log('当前目标数量:', targets.length);
    
    if (targets.length > 0) {
      console.log('=== 每个目标的详细数据 ===');
      targets.forEach((target, index) => {
        console.log(`目标 ${index + 1}:`);
        console.log('  名称:', target.name);
        console.log('  totalHours (已完成小时):', target.totalHours, typeof target.totalHours);
        console.log('  targetHours (目标小时):', target.targetHours, typeof target.targetHours);
        console.log('  当前进度:', target.progress);
        
        // 重新计算进度进行对比
        if (target.totalHours !== undefined && target.targetHours !== undefined) {
          const recalculatedProgress = this.calculateProgressByTimeHours(target.totalHours, target.targetHours);
          console.log('  重新计算的进度:', recalculatedProgress);
          
          if (target.progress !== recalculatedProgress) {
            console.log('  ❌ 进度不一致！当前显示 vs 重新计算:', target.progress, 'vs', recalculatedProgress);
          } else {
            console.log('  ✅ 进度一致');
          }
        }
        
        // 检查是否有异常值
        if (target.totalHours === 0 && target.progress === 100) {
          console.log('  ❌ 异常：已完成小时为0但进度为100%');
        }
        if (target.targetHours === 1 && target.totalHours > 0 && target.progress === 100) {
          console.log('  ❌ 疑似问题：targetHours为默认值1，但进度为100%');
        }
      });
      
      console.log('=== 总结 ===');
      const all100Percent = targets.every(t => t.progress === 100);
      console.log('所有目标都是100%?', all100Percent);
      
      if (all100Percent) {
        console.log('🔍 可能的原因：');
        console.log('1. targetHours字段为空，使用默认值1');
        console.log('2. totalHours字段为空或为0');
        console.log('3. 字段名映射错误');
      }
    } else {
      console.log('❌ 没有找到目标数据');
    }
    
    console.log('=== 调试完成 ===');
  }
});