Page({
  data: {
    // 切换类型
    currentAnalysisType: 'habit', // 'habit' 或 'target'
    
    // 习惯分析数据
    totalHabits: 0,
    totalCompletions: 0,
    avgCompletionRate: 0,
    longestStreak: 0,
    selectedTimeRange: 'week',

    habitRanking: [],
    habits: [],
    
    // 目标分析数据
    totalTargets: 0,
    targetCompletionRate: 0,
    totalTargetTime: '0分钟',
    avgTargetProgress: 0,
    targetRanking: [],
    targets: [],
    
    hasData: true
  },
  
  onLoad: function() {
    console.log('页面加载，开始获取数据...');
    // 先加载数据，再进行分析
    this.loadHabits();
    this.loadTargets();
  },
  
  onShow: function() {
    console.log('页面显示，刷新数据...');
    // 先加载数据，再进行分析
    this.loadHabits();
    this.loadTargets();
  },
  
  // 切换分析类型
  switchAnalysisType: function(e) {
    const type = e.currentTarget.dataset.type;
    this.setData({ currentAnalysisType: type }, () => {
      // 数据更新完成后，延迟绘制对应类型的图表
      setTimeout(() => {
        const { habits, targets, selectedTimeRange } = this.data;
        if (type === 'habit') {
          this.drawCompletionChart(habits, selectedTimeRange);
        } else {
          this.drawTargetProgressChart(targets, selectedTimeRange);
        }
      }, 300);
    });
  },
  
  // 用户ID，从本地存储获取（登录后设置）
  get userId() {
    const storedUserId = wx.getStorageSync('userId');
    const userId = storedUserId || 'fixed_user'; // 默认使用用户指定的ID 'fixed_user'
    console.log('当前使用的用户ID:', userId);
    return userId;
  },
  
  loadHabits: function() {
    wx.showLoading({ title: '加载习惯数据中' });
    wx.request({
      url: `http://localhost:8080/api/habit/user/${this.userId}`,
      method: 'GET',
      success: (res) => {
        console.log('习惯API响应:', res);
        // 检查API返回的数据结构
        if (res.data) {
          // 处理不同的数据结构
          let habits;
          if (res.data.success) {
            habits = res.data.data || [];
          } else {
            habits = res.data || [];
          }
          console.log('获取到的习惯数据:', habits);
          
          // 确保数据是数组格式
          if (!Array.isArray(habits)) {
            habits = [];
          }
          
          // 数据格式化处理（补充字段、转换类型）
          habits = habits.map(habit => {
            // 处理不同的字段名
            const habitName = habit.habitName || habit.name || '未命名习惯';
            
            // 检查category字段，尝试不同的可能名称
            const categoryFields = ['category', 'habitCategory', 'Category', 'type', 'categoryName', '分类'];
            let category = '生活'; // 默认值
            
            for (const field of categoryFields) {
              if (habit[field] && habit[field] !== '') {
                category = habit[field];
                break;
              }
            }
            
            console.log(`习惯${habitName}的类别: ${category}`);
            
            // 获取目标天数（该习惯总共需要打卡的天数）
            const targetDaysFields = ['targetDays', 'target_days', 'totalDays', 'duration', 'goalDays', 'TargetDays', 'TotalDays', 'Duration'];
            let targetDays = 30; // 默认值30天
            
            for (const field of targetDaysFields) {
              if (habit[field] !== undefined && habit[field] !== null && habit[field] !== '') {
                targetDays = Number(habit[field]);
                console.log(`习惯${habitName}的targetDays: ${targetDays} (字段: ${field})`);
                break;
              }
            }
            
            // 获取已完成天数（累计打卡天数）
            const completedDaysFields = ['completedDays', 'completed', 'totalDays', 'streakDays', 'streak', 'checkInDays'];
            let completedDays = 0;
            
            for (const field of completedDaysFields) {
              if (habit[field] !== undefined && habit[field] !== null && habit[field] !== '') {
                completedDays = Number(habit[field]);
                console.log(`习惯${habitName}的completedDays: ${completedDays} (字段: ${field})`);
                break;
              }
            }
            
            return {
              id: Number(habit.id),
              name: habitName,
              category: category,
              streakDays: habit.streakDays || habit.streak || 0,
              records: habit.records || [],
              streak: habit.streakDays || habit.streak || 0,
              targetDays: targetDays,
              completedDays: completedDays
            };
          });
          this.setData({ habits });
          // 数据加载完成后进行分析
          this.analyzeData();
        } else {
          wx.showToast({ title: '获取习惯数据失败', icon: 'none' });
          console.error('习惯API调用失败:', res);
          // 即使获取失败也尝试分析（可能有本地数据）
          this.analyzeData();
        }
      },
      fail: (err) => {
        wx.showToast({ title: '网络错误，无法加载习惯数据', icon: 'none' });
        console.error('习惯API请求失败:', err);
        // 即使请求失败也尝试分析（可能有本地数据）
        this.analyzeData();
      },
      complete: () => {
        wx.hideLoading();
      }
    });
  },
  
  analyzeData: function() {
    const { habits, selectedTimeRange, targets } = this.data;
    console.log('=== 开始分析数据 ===');
    console.log('习惯数据:', JSON.stringify(habits));
    console.log('时间范围:', selectedTimeRange);
    
    // 获取处理后的习惯数据
    const habitData = this.getHabitData(habits, selectedTimeRange);
    console.log('处理后的习惯数据:', JSON.stringify(habitData));
    
    // 计算习惯总体统计数据
    const totalHabits = habits.length;
    // 从处理后的数据中获取总打卡次数
    const totalCheckIns = habitData.reduce((sum, habit) => sum + (habit.checkInCount || 0), 0);
    console.log('总打卡次数:', totalCheckIns);
    
    // 传入处理后的habitData来计算平均完成率
    const averageCompletionRate = this.calculateAverageCompletionRate(habitData, selectedTimeRange);
    console.log('计算的平均完成率:', averageCompletionRate);
    
    const longestStreak = habits.reduce((max, habit) => Math.max(max, habit.streak || 0), 0);
    
    // 计算习惯排名
    const habitRanking = this.calculateHabitRanking(habits, selectedTimeRange);
    
    const targetStats = this.calculateTargetStats(targets, selectedTimeRange);
    
    this.setData({
      totalHabits,
      totalCheckIns,
      averageCompletionRate,
      longestStreak,
      habitRanking,
      ...targetStats
    }, () => {
      // 数据更新完成后立即绘制图表
      try {
        this.drawCompletionChart(habits, selectedTimeRange);
        this.drawTargetProgressChart(targets, selectedTimeRange);
      } catch (error) {
        console.error('绘制图表时出错:', error);
      }
    });
  },
  
  loadTargets: function() {
    wx.showLoading({ title: '加载目标数据中' });
    wx.request({
      url: `http://localhost:8080/api/goal/user/${this.userId}`,
      method: 'GET',
      success: (res) => {
        console.log('目标API响应:', res);
        // 检查API返回的数据结构
        if (res.data) {
          // 处理不同的数据结构
          let targets;
          if (res.data.success) {
            targets = res.data.data || [];
            console.log('完整的API响应数据:', JSON.stringify(res.data.data, null, 2));
          } else {
            targets = res.data || [];
            console.log('API直接返回数组:', JSON.stringify(res.data, null, 2));
          }
          console.log('解析后的目标数据:', targets);
          
          // 确保数据是数组格式
          if (!Array.isArray(targets)) {
            targets = [];
          }
          
          // 过滤掉名称为'每天运动'的目标
          targets = targets.filter(target => {
            const targetName = target.goalName || target.name || '';
            return targetName !== '每天运动';
          });
          
          // 数据格式化处理（补充字段、转换类型）
          targets = targets.map(target => {
            // 显示原始目标数据，查看实际的字段名
            console.log('原始目标数据:', JSON.stringify(target, null, 2));
            
            // 处理不同的字段名 - 尝试所有可能的字段名（不区分大小写）
            const goalName = target.goalName || target.name || target.GoalName || target.Name || '未命名目标';
            
            // 基于时长计算进度：totalHours / targetHours
            const totalHours = target.totalHours || 0;
            const targetHours = target.targetHours || 1;
            const calculatedProgress = Math.min(100, Math.round((totalHours / targetHours) * 10000) / 100); // 保留两位小数
            
            console.log(`目标${goalName}: totalHours=${totalHours}, targetHours=${targetHours}, progress=${calculatedProgress}%`);
            
            // 尝试所有可能的累计时间字段名
            const totalTimeFields = [
              'totalTimeSpent', 'totalDuration', 'TotalTimeSpent', 'TotalDuration',
              'spentTime', 'accumulatedTime', 'totalMinutes', 'minutes',
              '总时间', '累计时间', '耗时', 'totalTime'
            ];
            
            let totalTimeSpent = 0;
            for (const field of totalTimeFields) {
              if (target[field] !== undefined && target[field] !== null && target[field] !== '') {
                totalTimeSpent = target[field];
                console.log(`找到累计时间字段 '${field}':`, totalTimeSpent);
                break;
              }
            }
            
            // 检查是否有totalHours字段（小时），如果有则转换为分钟
            if (totalTimeSpent === 0 && totalHours > 0) {
              totalTimeSpent = totalHours * 60;
              console.log(`使用totalHours转换为分钟:`, totalTimeSpent);
            }
            
            const processedTarget = {
              id: Number(target.id),
              name: goalName,
              description: target.description || '',
              targetHours: targetHours,
              totalHours: totalHours,
              progress: calculatedProgress,
              totalTimeSpent: totalTimeSpent,
              formattedTime: this.formatDuration(totalTimeSpent),
              createdDate: target.createdAt || target.createdDate || new Date().toISOString(),
              lastCheckInDate: target.updatedAt || target.lastCheckInDate || new Date().toISOString()
            };
            
            console.log('处理后的目标数据:', processedTarget);
            return processedTarget;
          });
          this.setData({ targets });
          // 数据加载完成后进行分析
          this.analyzeData();
        } else {
          wx.showToast({ title: '获取目标数据失败', icon: 'none' });
          console.error('目标API调用失败:', res);
          // 即使获取失败也尝试分析（可能有本地数据）
          this.analyzeData();
        }
      },
      fail: (err) => {
        wx.showToast({ title: '网络错误，无法加载目标数据', icon: 'none' });
        console.error('目标API请求失败:', err);
        // 即使请求失败也尝试分析（可能有本地数据）
        this.analyzeData();
      },
      complete: () => {
        wx.hideLoading();
      }
    });
  },
  
  calculateTargetStats: function(targets, selectedTimeRange) {
    if (!targets || targets.length === 0) {
      return {
        totalTargets: 0,
        targetCompletionRate: 0,
        totalTargetTime: this.formatDuration(0),
        avgTargetProgress: 0,
        targetRanking: []
      };
    }
    
    // 计算目标总体统计
    const totalTargets = targets.length;
    // 直接使用API返回的总累计时间，忽略时间范围过滤
    const totalTargetTime = targets.reduce((sum, target) => sum + (target.totalTimeSpent || 0), 0);
    
    // 计算平均进度，保留一位小数，与target页面保持一致
    const avgTargetProgress = parseFloat((targets.reduce((sum, target) => sum + (target.progress || 0), 0) / totalTargets).toFixed(1));
    // 平均完成率也直接使用avgTargetProgress
    const targetCompletionRate = avgTargetProgress;
    
    // 计算目标排名
    const targetRanking = targets
      .map(target => {
        console.log('排名计算时的目标数据:', target);
        
        // 直接使用API返回的总累计时间，忽略时间范围过滤
        const rankingTimeSpent = target.totalTimeSpent || 0;
        
        return {
          id: target.id,
          name: target.name,
          progress: target.progress || 0,
          formattedTime: this.formatDuration(rankingTimeSpent),
          totalHours: target.totalHours || 0,
          targetHours: target.targetHours || 1
        };
      })
      .sort((a, b) => b.progress - a.progress);
    
    console.log('最终的目标排名数据:', targetRanking);
    
    return {
      totalTargets,
      targetCompletionRate,
      totalTargetTime: this.formatDuration(totalTargetTime),
      avgTargetProgress: avgTargetProgress,
      targetRanking
    };
  },
  
  // 格式化时间，与target页面保持一致的实现
  formatDuration: function(minutes) {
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
  
  getFilteredRecords: function(habits, timeRange) {
    console.log(`=== 过滤记录 ===`);
    console.log(`当前日期(本地时间): ${new Date().toLocaleString()}`);
    console.log(`时间范围: ${timeRange}`);
    
    const now = new Date();
    let startDate;
    
    // 计算时间范围的起始日期（使用本地时间）
    switch (timeRange) {
      case 'week':
        // 本周：从本周一到今天（本地时间）
        const dayOfWeek = now.getDay(); // 0-6，0是周日
        console.log(`今天是星期${dayOfWeek}`);
        const daysSinceMonday = dayOfWeek === 0 ? 6 : dayOfWeek - 1;
        console.log(`距离周一的天数: ${daysSinceMonday}`);
        startDate = new Date(now.getFullYear(), now.getMonth(), now.getDate() - daysSinceMonday, 0, 0, 0, 0);
        console.log(`本周开始日期(本地时间): ${startDate.toLocaleString()}`);
        break;
      case 'month':
        // 本月：从本月1号到今天（本地时间）
        startDate = new Date(now.getFullYear(), now.getMonth(), 1, 0, 0, 0, 0);
        console.log(`本月开始日期(本地时间): ${startDate.toLocaleString()}`);
        break;
      default: // all
        console.log('时间范围为全部，处理所有习惯的记录');
        return habits.map(habit => {
          console.log(`习惯${habit.name}的所有记录数量: ${habit.records ? habit.records.length : 0}`);
          
          // 如果没有记录，直接返回空数组
        if (!habit.records || habit.records.length === 0) {
          console.log(`习惯${habit.name}没有记录`);
          return [];
        }
          
          return habit.records || [];
        });
    }
    
    console.log(`时间范围起始日期(本地): ${startDate.toLocaleString()}`);
    
    return habits.map(habit => {
      console.log(`过滤习惯${habit.name}的记录`);
      
      if (!habit.records || habit.records.length === 0) {
        console.log(`习惯${habit.name}没有记录`);
        return [];
      }
      
      const filtered = habit.records.filter((record, index) => {
        console.log(`处理记录${index}:`, JSON.stringify(record));
        
        // 尝试所有可能的时间戳字段，包括用户提到的'checkinTime'
        const timestampFields = ['timestamp', 'date', 'checkInDate', 'checkinTime', 'CheckInTime', 'CheckinTime', 'createdAt', 'updatedAt', 'recordDate', 'time', 'dateTime'];
        let recordTime = null;
        let foundField = '';
        
        for (const field of timestampFields) {
          if (record[field] !== undefined && record[field] !== null && record[field] !== '') {
            console.log(`尝试字段${field}: ${record[field]}`);
            recordTime = new Date(record[field]);
            if (!isNaN(recordTime.getTime())) {
              foundField = field;
              console.log(`找到有效时间戳: ${recordTime.toLocaleString()} (字段: ${field})`);
              break;
            } else {
              console.log(`字段${field}的时间戳无效: ${record[field]}`);
            }
          }
        }
        
        if (!recordTime || isNaN(recordTime.getTime())) {
          console.log('记录没有有效的时间戳');
          return false;
        }
        
        // 确保使用本地时间比较，避免时区问题
        const isInRange = recordTime >= startDate;
        console.log(`记录时间(本地): ${recordTime.toLocaleString()}, 时间范围起始日期(本地): ${startDate.toLocaleString()}, 是否在范围内: ${isInRange}`);
        return isInRange;
      });
      
      console.log(`习惯${habit.name}过滤后的记录数量: ${filtered.length}`);
      return filtered;
    });
  },
  
  calculateAverageCompletionRate: function(habitData, timeRange) {
    console.log('=== 开始计算平均完成率 ===');
    console.log('传入数据:', JSON.stringify(habitData));
    console.log('时间范围:', timeRange);
    
    if (!habitData || habitData.length === 0) {
      console.log('数据为空，设置平均完成率为0');
      this.setData({ averageCompletionRate: 0 });
      return 0;
    }
    
    // 计算时间范围内的实际天数
    const now = new Date();
    let timeRangeDays = 0;
    
    switch (timeRange) {
      case 'week':
        const dayOfWeek = now.getDay();
        const daysSinceMonday = dayOfWeek === 0 ? 6 : dayOfWeek - 1;
        timeRangeDays = daysSinceMonday + 1;
        console.log(`本周已过天数: ${timeRangeDays}`);
        break;
      case 'month':
        timeRangeDays = now.getDate();
        console.log(`本月已过天数: ${timeRangeDays}`);
        break;
      default:
        timeRangeDays = 30;
        console.log(`全部时间范围估算天数: ${timeRangeDays}`);
    }
    
    // 使用habitData中的checkInCount计算实际打卡总次数
    let totalCheckIns = 0;
    habitData.forEach(habit => {
      const checkIns = habit.checkInCount || 0;
      console.log(`习惯${habit.name}的打卡次数: ${checkIns}`);
      totalCheckIns += checkIns;
    });
    
    // 计算总可能打卡次数 = 习惯数量 × 时间范围内的天数
    const totalPossibleCheckIns = habitData.length * timeRangeDays;
    
    console.log(`实际打卡总次数: ${totalCheckIns}`);
    console.log(`总可能打卡次数: ${totalPossibleCheckIns} = ${habitData.length}个习惯 × ${timeRangeDays}天`);
    
    let completionRate = 0;
    if (totalPossibleCheckIns > 0) {
      completionRate = (totalCheckIns / totalPossibleCheckIns) * 100;
    }
    
    // 保留一位小数
    const rate = Math.round(completionRate * 10) / 10;
    
    console.log(`平均完成率: ${rate}%`);
    
    // 注意：不在这里设置setData，由analyzeData统一设置，避免异步竞争
    return rate;
  },
  

  
  calculateHabitRanking: function(habits, timeRange) {
    console.log('=== 开始计算习惯排名 ===');
    console.log('原始习惯数据:', JSON.stringify(habits));
    
    // 获取时间范围开始日期
    const now = new Date();
    let startDate;
    
    switch (timeRange) {
      case 'week':
        const dayOfWeek = now.getDay();
        const daysSinceMonday = dayOfWeek === 0 ? 6 : dayOfWeek - 1;
        startDate = new Date(now);
        startDate.setDate(now.getDate() - daysSinceMonday);
        startDate.setHours(0, 0, 0, 0);
        break;
      case 'month':
        startDate = new Date(now.getFullYear(), now.getMonth(), 1, 0, 0, 0, 0);
        break;
      default:
        startDate = new Date(0);
    }
    
    console.log('时间范围开始日期:', startDate);
    
    // 遍历每个习惯，计算进度并排序（类似目标进度条形式）
    const habitRanking = habits.map(habit => {
      // 获取总天数（从后端获取的target_days）
      const totalDays = habit.totalDays || habit.targetDays || 30;
      
      // 使用连续打卡天数作为分子
      const streakDays = habit.streak || 0;
      
      // 计算完成率（连续打卡天数/总天数）
      let completionRate = 0;
      if (totalDays > 0) {
        completionRate = (streakDays / totalDays) * 100;
      }
      
      // 限制最大完成率为100%，保留一位小数
      completionRate = Math.min(completionRate, 100);
      completionRate = Math.round(completionRate * 10) / 10;
      
      console.log(`习惯${habit.name}: 连续打卡${streakDays}天, 总天数${totalDays}天, 完成率${completionRate}%`);
      
      return {
        id: habit.id,
        name: habit.name,
        category: habit.category || '未分类',
        streakDays: streakDays,
        totalDays: totalDays,
        completionRate: completionRate
      };
    });
    
    // 按完成率降序排序
    const sortedRanking = habitRanking.sort((a, b) => b.completionRate - a.completionRate);
    
    console.log('最终排名:', JSON.stringify(sortedRanking));
    
    return sortedRanking;
  },
  
  selectTimeRange: function(e) {
    const range = e.currentTarget.dataset.range;
    this.setData({ selectedTimeRange: range });
    this.analyzeData();
  },
  
  drawCompletionChart: function(habits, timeRange) {
    // 仅当当前显示的是习惯分析时才绘制
    if (this.data.currentAnalysisType !== 'habit') {
      return;
    }
    
    // 确保页面已经渲染完成
    setTimeout(() => {
      try {
        const canvas = wx.createSelectorQuery().select('#completionChart');
        
        canvas.fields({ node: true, size: true }).exec((res) => {
          // 全面检查canvas是否存在
          if (!res || res.length === 0 || !res[0] || !res[0].node) {
            console.error('习惯Chart节点不存在或未渲染完成:', res);
            return;
          }
          
          const canvasNode = res[0].node;
          const ctx = canvasNode.getContext('2d');
          // 使用新的API获取设备像素比
          const deviceInfo = wx.getWindowInfo();
          const dpr = deviceInfo.pixelRatio || 1;
          
          // 设置canvas尺寸
          canvasNode.width = res[0].width * dpr;
          canvasNode.height = res[0].height * dpr;
          ctx.scale(dpr, dpr);
          
          const chartWidth = res[0].width;
          const chartHeight = res[0].height;
          
          // 清空画布
          ctx.clearRect(0, 0, chartWidth, chartHeight);
          
          // 获取每个习惯的完成率数据
          const habitData = this.getHabitData(habits, timeRange);
          // 过滤出有数据的项
          const filteredHabitData = habitData.filter(item => item.rate > 0);
          if (filteredHabitData.length === 0) {
            this.drawEmptyChart(ctx, chartWidth, chartHeight, timeRange);
            return;
          }
          
          // 绘制饼图
          this.drawPieChart(ctx, chartWidth, chartHeight, filteredHabitData, 'habit', habits, timeRange);
        });
      } catch (error) {
        console.error('绘制习惯图表时出错:', error);
      }
    }, 500);
  },
  
  getHabitData: function(habits, timeRange) {
    const now = new Date();
    let startDate;
    
    // 根据时间范围确定开始日期
    switch (timeRange) {
      case 'week':
        // 本周：从本周一到今天
        const dayOfWeek = now.getDay(); // 0-6，0是周日
        const daysSinceMonday = dayOfWeek === 0 ? 6 : dayOfWeek - 1;
        startDate = new Date(now);
        startDate.setDate(now.getDate() - daysSinceMonday);
        startDate.setHours(0, 0, 0, 0);
        break;
      case 'month':
        // 本月：从本月1号到今天
        startDate = new Date(now.getFullYear(), now.getMonth(), 1, 0, 0, 0, 0);
        break;
      default: // all
        startDate = new Date(0); // 从1970-01-01开始
    }
    
    const habitData = [];
    
    habits.forEach(habit => {
      // 计算该习惯在时间范围内的打卡次数
      let checkInCount = habit.records.filter(record => {
        // 尝试所有可能的时间戳字段
        let recordDate;
        const timestampFields = ['timestamp', 'date', 'checkInDate', 'createdAt', 'updatedAt', 'recordDate'];
        
        for (const field of timestampFields) {
          if (record[field]) {
            recordDate = new Date(record[field]);
            if (!isNaN(recordDate.getTime())) {
              break;
            }
          }
        }
        
        return recordDate && !isNaN(recordDate.getTime()) && recordDate >= startDate;
      }).length;
      
      // 处理所有习惯的连续打卡记录，包括本周
      if (habit.streak > 0) {
        // 计算时间范围内的实际天数
        const now = new Date();
        let timeRangeDays = 0;
        
        if (timeRange === 'week') {
          // 本周：计算从周一到今天的实际天数
          const dayOfWeek = now.getDay(); // 0-6，0是周日
          const daysSinceMonday = dayOfWeek === 0 ? 6 : dayOfWeek - 1;
          // 今天的日期减去周一的日期，得到本周已过的天数（包括今天）
          timeRangeDays = daysSinceMonday + 1;
          console.log(`本周已过天数: ${timeRangeDays}`);
        } else if (timeRange === 'month') {
          // 本月：计算从1号到今天的实际天数
          timeRangeDays = now.getDate();
        } else {
          // 全部：使用连续打卡天数
          timeRangeDays = habit.streak;
        }
        
        // 计算连续打卡天数中有多少天在当前时间范围内
        // 如果连续打卡天数超过时间范围，则只计算时间范围内的天数
        // 如果今天已经打卡，连续打卡天数可能包括今天，所以不需要减1
        const calculatedCount = Math.min(habit.streak, timeRangeDays);
        
        console.log(`习惯${habit.name}的连续打卡天数: ${habit.streak}, 时间范围内天数: ${timeRangeDays}, 计算出的打卡次数: ${calculatedCount}`);
        
        // 取实际记录数和计算出的连续打卡数中的较大值，确保连续打卡记录被正确显示
        checkInCount = Math.max(checkInCount, calculatedCount);
      }
      
      habitData.push({
        name: habit.name,
        rate: checkInCount, // 使用实际的打卡次数
        checkInCount: checkInCount
      });
    });
    
    return habitData;
  },
  
  formatDate: function(date) {
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');
    return `${year}-${month}-${day}`;
  },
  
  // 绘制坐标轴 - 修改为支持动态Y轴刻度（时间总和）
  drawAxes: function(ctx, width, height, data) {
    const padding = 30;
    const chartWidth = width - 2 * padding;
    const chartHeight = height - 2 * padding;
    
    // 绘制坐标轴
    ctx.strokeStyle = '#e0e0e0';
    ctx.lineWidth = 1;
    
    // X轴
    ctx.beginPath();
    ctx.moveTo(padding, height - padding);
    ctx.lineTo(width - padding, height - padding);
    ctx.stroke();
    
    // Y轴
    ctx.beginPath();
    ctx.moveTo(padding, padding);
    ctx.lineTo(padding, height - padding);
    ctx.stroke();
    
    // 绘制Y轴刻度
    ctx.fillStyle = '#999';
    ctx.font = '12px sans-serif';
    ctx.textAlign = 'right';
    
    // 计算Y轴最大值（取实际最大值的1.1倍，确保有足够空间）
    const maxValue = Math.max(...data.map(point => point.rate), 1); // 至少1小时
    const roundedMax = Math.ceil(maxValue / 0.5) * 0.5; // 向上取整到最接近的0.5小时
    const yStep = roundedMax / 4;
    
    for (let i = 0; i <= 4; i++) {
      const y = padding + (chartHeight / 4) * i;
      const value = roundedMax - (i * yStep);
      
      // 绘制刻度线
      ctx.beginPath();
      ctx.moveTo(padding - 5, y);
      ctx.lineTo(padding, y);
      ctx.stroke();
      
      // 绘制刻度值
      ctx.fillText(`${value}小时`, padding - 8, y + 4);
    }
    
    // 绘制X轴刻度（只显示部分日期，避免拥挤）
    ctx.textAlign = 'center';
    const step = Math.max(1, Math.floor(data.length / 6));
    
    for (let i = 0; i < data.length; i += step) {
      const x = padding + (chartWidth / (data.length - 1)) * i;
      const date = data[i].date.split('-').slice(1).join('-'); // 只显示月-日
      
      // 绘制刻度线
      ctx.beginPath();
      ctx.moveTo(x, height - padding);
      ctx.lineTo(x, height - padding + 5);
      ctx.stroke();
      
      // 绘制日期
      ctx.fillText(date, x, height - padding + 18);
    }
  },
  
  // 绘制饼图
  drawPieChart: function(ctx, width, height, data, type, items, timeRange) {
    // 过滤出有数据的项（rate > 0）
    const dataWithRecords = data.filter(item => item.rate > 0);
    
    // 只有当有数据时才绘制饼图
    if (dataWithRecords.length > 0) {
      // 调整饼图位置到更左侧，留出更多右侧空间给图例
      const centerX = width / 4;
      const centerY = height / 2;
      const radius = Math.min(centerX, centerY) - 10; // 增大饼图半径
      
      // 计算总数值
      const total = dataWithRecords.reduce((sum, item) => sum + item.rate, 0);
      
      // 更鲜艳的颜色数组，与用户提供的样式一致
      const colors = [
        '#FFC4C4', '#C4E0FF', '#C8F0C8', '#FFE6CC', '#E8D1FF', '#FFF1CC',
        '#B3D9FF', '#E8D1FF', '#C4E0FF', '#C8F0C8', '#E8D1FF', '#FFF1CC',
        '#C4E0FF', '#FFF1CC', '#B3D9FF', '#E8D1FF', '#C4E0FF', '#C8F0C8'
      ];
      
      let startAngle = -Math.PI / 2; // 从顶部开始绘制
      
      // 绘制饼图扇区
      dataWithRecords.forEach((item, index) => {
        // 计算当前扇形的角度
        const sliceAngle = (item.rate / total) * 2 * Math.PI;
        
        // 绘制扇形
        ctx.beginPath();
        ctx.moveTo(centerX, centerY);
        ctx.arc(centerX, centerY, radius, startAngle, startAngle + sliceAngle);
        ctx.closePath();
        ctx.fillStyle = colors[data.indexOf(item) % colors.length];
        ctx.fill();
        
        // 绘制扇形边框，使用白色边框使颜色更加突出
        ctx.strokeStyle = '#fff';
        ctx.lineWidth = 1;
        ctx.stroke();
        
        // 计算标签位置
        const labelAngle = startAngle + sliceAngle / 2;
        const labelX = centerX + Math.cos(labelAngle) * (radius * 0.7);
        const labelY = centerY + Math.sin(labelAngle) * (radius * 0.7);
        
        // 绘制标签
        ctx.fillStyle = '#333';
        ctx.font = '14px sans-serif';
        ctx.textAlign = 'center';
        ctx.textBaseline = 'middle';
        
        // 根据数据类型格式化标签文本
        let labelText;
        if (type === 'habit') {
          labelText = `${item.rate}次`;
        } else {
          // 目标进度显示小时数，保留一位小数
          const hours = parseFloat(item.rate.toFixed(1));
          labelText = `${hours}小时`;
        }
        ctx.fillText(labelText, labelX, labelY);
        
        // 更新起始角度
        startAngle += sliceAngle;
      });
       
      // 绘制图例在饼图右侧，保持适当距离
      this.drawLegend(ctx, width, height, data, colors, type, centerX + radius + 20);
    } else {
      // 没有数据时显示提示信息
      this.drawEmptyChart(ctx, width, height, timeRange);
    }
  },
  
  // 绘制图例
  drawLegend: function(ctx, width, height, data, colors, type, legendX) {
    const defaultLegendX = width - 180; // 默认图例起始X坐标
    const finalLegendX = legendX || defaultLegendX; // 使用传入的位置或默认位置
    const legendY = height / 2 - (data.length * 25) / 2; // 图例垂直居中
    const legendItemHeight = 25; // 每个图例项的高度
    
    ctx.fillStyle = '#333';
    ctx.font = '12px sans-serif';
    ctx.textAlign = 'left';
    ctx.textBaseline = 'middle';
    
    // 过滤出有数据的项（rate > 0）
    const dataWithRecords = data.filter(item => item.rate > 0);
    
    // 只有当有数据时才绘制图例
    if (dataWithRecords.length > 0) {
      // 重新计算图例位置，使其垂直居中
      const adjustedLegendY = height / 2 - (dataWithRecords.length * legendItemHeight) / 2;
      
      dataWithRecords.forEach((item, index) => {
        const itemY = adjustedLegendY + index * legendItemHeight;
        
        // 绘制颜色块
        ctx.fillStyle = colors[data.indexOf(item) % colors.length];
        ctx.fillRect(finalLegendX, itemY - 8, 16, 16);
        
        // 绘制边框
        ctx.strokeStyle = '#ddd';
        ctx.lineWidth = 1;
        ctx.strokeRect(finalLegendX, itemY - 8, 16, 16);
        
        // 绘制习惯/目标名称和数值
        const name = item.name || `未命名${index + 1}`;
        
        // 根据数据类型格式化数值文本
        let valueText;
        if (type === 'habit') {
          valueText = `${item.rate}次`;
        } else {
          // 目标进度显示小时数，保留一位小数
          const hours = parseFloat(item.rate.toFixed(1));
          valueText = `${hours}小时`;
        }
        
        // 增加可显示的名称长度，确保文字完整显示
        const maxNameLength = 20;
        const displayName = name.length > maxNameLength ? name.substring(0, maxNameLength) + '...' : name;
        
        ctx.fillStyle = '#333';
        ctx.fillText(`${displayName}: ${valueText}`, finalLegendX + 25, itemY);
      });
    }
  },
  
  // 绘制目标进度饼图
  drawTargetProgressChart: function(targets, timeRange) {
    // 仅当当前显示的是目标分析时才绘制
    if (this.data.currentAnalysisType !== 'target') {
      return;
    }
    
    // 确保页面已经渲染完成
    setTimeout(() => {
      try {
        const canvas = wx.createSelectorQuery().select('#targetProgressChart');
        
        canvas.fields({ node: true, size: true }).exec((res) => {
          // 全面检查canvas是否存在
          if (!res || res.length === 0 || !res[0] || !res[0].node) {
            console.error('目标Chart节点不存在或未渲染完成:', res);
            return;
          }
          
          const canvasNode = res[0].node;
          const ctx = canvasNode.getContext('2d');
          // 使用新的API获取设备像素比
          const deviceInfo = wx.getWindowInfo();
          const dpr = deviceInfo.pixelRatio || 1;
          
          // 设置canvas尺寸
          canvasNode.width = res[0].width * dpr;
          canvasNode.height = res[0].height * dpr;
          ctx.scale(dpr, dpr);
          
          const chartWidth = res[0].width;
          const chartHeight = res[0].height;
          
          // 清空画布
          ctx.clearRect(0, 0, chartWidth, chartHeight);
          
          // 获取目标进度数据
          const targetData = this.getTargetData(targets, timeRange);
          
          // 过滤出有数据的项
          const filteredTargetData = targetData.filter(item => item.rate > 0);
          
          if (filteredTargetData.length === 0) {
            this.drawEmptyChart(ctx, chartWidth, chartHeight, timeRange);
            return;
          }
          
          // 绘制饼图
          this.drawPieChart(ctx, chartWidth, chartHeight, filteredTargetData, 'target', targets, timeRange);
        });
      } catch (error) {
        console.error('绘制目标图表时出错:', error);
      }
    }, 500);
  },
  
  // 获取目标数据 - 显示每个目标的打卡时间总和（小时）
  getTargetData: function(targets, timeRange) {
    // 直接使用API返回的总累计时间，忽略时间范围过滤
    return targets.map(target => {
      // 转换为小时（保留1位小数）
      const totalHours = parseFloat(((target.totalTimeSpent || 0) / 60).toFixed(1));
      
      return {
        name: target.name,
        rate: totalHours, // 总小时数
        hours: totalHours
      };
    });
  },
  

  
  drawEmptyChart: function(ctx, width, height, timeRange) {
    ctx.fillStyle = '#999';
    ctx.font = '14px sans-serif';
    ctx.textAlign = 'center';
    ctx.textBaseline = 'middle';
    
    // 根据时间范围和分析类型显示不同的提示信息
    let message = '暂无数据';
    const analysisType = this.data.currentAnalysisType;
    
    if (analysisType === 'habit') {
      if (timeRange === 'week') {
        message = '本周暂未打卡';
      } else if (timeRange === 'month') {
        message = '本月暂未打卡';
      } else {
        message = '暂无打卡记录';
      }
    } else {
      if (timeRange === 'week') {
        message = '本周暂无目标数据';
      } else if (timeRange === 'month') {
        message = '本月暂无目标数据';
      } else {
        message = '暂无目标数据';
      }
    }
    
    ctx.fillText(message, width / 2, height / 2);
  }
});