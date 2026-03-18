Page({
  data: {
    selectedDuration: 30,
    targets: [],
    selectedTargetId: null, // 当前选择的目标ID
    showCustomDuration: false,
    customDuration: '',
    customButtonText: '自定义时长'
  },
  
  baseUrl: 'http://localhost:8080/api',
  
  // 用户ID，从本地存储获取（登录后设置），确保不包含空格
  get userId() {
    const userId = wx.getStorageSync('userId') || 'fixed_user';
    // 移除所有空格并确保使用下划线连接
    return userId.replace(/\s+/g, '_');
  },
  
  onLoad(options) {
    // 保存URL参数
    this.options = options;
    
    // 先加载目标
    wx.showLoading({ title: '加载目标中' })
    
    // 根据是否有targetId参数决定加载方式
    if (options && options.targetId) {
      // 清理targetId，移除任何非数字字符
      const cleanTargetId = options.targetId.toString().replace(/[^0-9]/g, '');
      
      // 验证cleanTargetId是否为有效的数字字符串
      if (!cleanTargetId || isNaN(Number(cleanTargetId))) {
        wx.showToast({
          title: '无效的目标ID参数',
          icon: 'none'
        });
        this.setData({ targets: [] });
        wx.hideLoading();
        return;
      }
      
      // 如果有targetId，只加载该目标的详细信息
      wx.request({
        url: `http://localhost:8080/api/goal/${cleanTargetId}`, // 明确使用8080端口和清理后的targetId
        method: 'GET',
        success: (res) => {
          console.log('加载单个目标成功:', res.data);
          if (res.data && res.data.success) {
            let target = res.data.data;
            
            // 验证后端返回的目标ID是否有效
            if (!target.id || isNaN(Number(target.id))) {
              wx.showToast({
                title: '获取到无效的目标ID',
                icon: 'none'
              });
              this.setData({ targets: [] });
              return;
            }
            
            // 处理目标数据，适配前端需要的格式
            // 确保有默认值（适配后端数据结构）
            const completedDaysVal = target.completedDays || 0;
            const targetDaysVal = target.totalDays || 30; // 后端字段名是totalDays
            
            // 基于天数计算进度（使用后端计算的progress或前端重新计算）
            const calculatedProgress = target.progress || this.calculateProgressByDays(completedDaysVal, targetDaysVal);
            
            const processedTarget = {
              id: target.id.toString(), // 后端id是Long类型，转换为字符串
              name: target.goalName, // 后端字段名是goalName
              progress: calculatedProgress,
              type: target.type || 'goal' // 后端返回的目标类型，默认为'goal'
            };
            
            this.setData({ 
              targets: [processedTarget],
              selectedTargetId: processedTarget.id // 自动选择该目标
            });
          } else {
            wx.showToast({
              title: '加载目标失败',
              icon: 'none'
            });
            this.setData({ targets: [] });
          }
        },
        fail: (err) => {
          wx.showToast({
            title: '加载目标失败',
            icon: 'none'
          });
          console.error('加载目标失败:', err);
          console.error('请求URL:', `http://localhost:8080/api/goal/${cleanTargetId}`);
          this.setData({ targets: [] });
        },
        complete: () => {
          wx.hideLoading();
        }
      });
    } else {
      // 没有targetId，加载用户所有目标
      wx.request({
        url: `http://localhost:8080/api/goal/user/${this.userId}`, // 明确使用8080端口
        method: 'GET',
        success: (res) => {
          console.log('加载所有目标成功:', res.data);
          if (res.data && res.data.success) {
            let targets = res.data.data || [];
            
            // 处理目标数据，适配前端需要的格式
            const processedTargets = targets.map(target => {
              // 验证目标ID是否有效
              const validId = target.id && !isNaN(Number(target.id)) ? target.id.toString() : null;
              
              // 确保有默认值（适配后端数据结构）
              const completedDaysVal = target.completedDays || 0;
              const targetDaysVal = target.totalDays || 30; // 后端字段名是totalDays
              
              // 基于天数计算进度（使用后端计算的progress或前端重新计算）
              const calculatedProgress = target.progress || this.calculateProgressByDays(completedDaysVal, targetDaysVal);
              
              return {
                id: validId, // 只使用有效的目标ID
                name: target.goalName, // 后端字段名是goalName
                progress: calculatedProgress,
                type: target.type || 'goal' // 后端返回的目标类型，默认为'goal'
              };
            }).filter(target => target.id !== null); // 过滤掉无效的目标
            
            this.setData({ targets: processedTargets });
          } else {
            wx.showToast({
              title: '加载目标失败',
              icon: 'none'
            });
            this.setData({ targets: [] });
          }
        },
        fail: (err) => {
          wx.showToast({
            title: '加载目标失败',
            icon: 'none'
          });
          console.error('加载目标失败:', err);
          console.error('请求URL:', `http://localhost:8080/api/goal/user/${this.userId}`);
          console.error('用户ID:', this.userId);
          this.setData({ targets: [] });
        },
        complete: () => {
          wx.hideLoading();
        }
      });
    }
  },
  

  
  // 计算进度的辅助方法
  calculateProgressByDays(completedDays, targetDays) {
    return Math.min(100, Math.round((completedDays / targetDays) * 100));
  },
  
  selectDuration(e) {
    const duration = e.currentTarget.dataset.duration
    if (duration === 'custom') {
      // 显示自定义时间输入，不设置默认值
      this.setData({ showCustomDuration: true, customDuration: '' })
    } else {
      this.setData({ 
        selectedDuration: Number(duration),
        customButtonText: '自定义' // 选择预设时长时恢复自定义按钮文本
      })
    }
  },
  
  // 处理自定义时间输入
  onCustomDurationInput(e) {
    let value = Number(e.detail.value)
    // 确保输入值为正整数，且在合理范围内（1-1440分钟=24小时）
    if (isNaN(value) || value <= 0) value = 1
    if (value > 1440) value = 1440
    this.setData({ customDuration: value })
  },
  
  // 确认自定义时间
  confirmCustomDuration() {
    // 如果用户没有输入任何内容，保持原有选择
    if (this.data.customDuration === '') {
      this.setData({ showCustomDuration: false })
      return
    }
    
    const duration = Number(this.data.customDuration)
    let buttonText = ''
    
    if (duration < 60) {
      buttonText = `${duration}分钟`
    } else {
      const hours = Math.floor(duration / 60)
      const mins = duration % 60
      if (mins === 0) {
        buttonText = `${hours}小时`
      } else {
        buttonText = `${hours}小时${mins}分钟`
      }
    }
    
    this.setData({
      selectedDuration: duration,
      customButtonText: buttonText,
      showCustomDuration: false
    })
  },
  
  // 取消自定义时间
  cancelCustomDuration() {
    this.setData({ showCustomDuration: false })
  },
  
  // 选择目标（仅选择，不提交）
  selectAndSubmitTarget(e) {
    let targetId
    
    // 检查e是否为事件对象或URL参数对象
    if (e.currentTarget) {
      // 从页面元素点击调用
      targetId = e.currentTarget.dataset.id
    } else {
      // 从其他地方调用
      targetId = e.targetId
    }
    
    // 验证targetId是否为有效的数字字符串
    if (!targetId || isNaN(Number(targetId))) {
      wx.showToast({
        title: '无效的目标ID',
        icon: 'none'
      })
      return
    }
    
    // 验证目标是否存在
    const target = this.data.targets.find(t => t.id === targetId)
    if (!target) {
      wx.showToast({
        title: '选择的目标不存在',
        icon: 'none'
      })
      return
    }
    
    // 保存选择的目标ID
    this.setData({ selectedTargetId: targetId })
    
    wx.showToast({
      title: `已选择目标：${target.name}`,
      icon: 'none'
    })
  },
  
  // 提交打卡记录
  submitCheckIn() {
    // 验证是否选择了目标
    if (!this.data.selectedTargetId) {
      wx.showToast({
        title: '请先选择目标',
        icon: 'none'
      })
      return
    }
    
    // 验证是否选择了时长
    if (!this.data.selectedDuration || this.data.selectedDuration <= 0) {
      wx.showToast({
        title: '请选择有效时长',
        icon: 'none'
      })
      return
    }
    
    // 添加调试日志
    console.log('提交打卡时的selectedTargetId:', this.data.selectedTargetId);
    console.log('提交打卡时的targets数组:', this.data.targets);
    
    const target = this.data.targets.find(t => t.id === this.data.selectedTargetId)
    if (!target) {
      wx.showToast({
        title: '选择的目标不存在',
        icon: 'none'
      })
      // 添加更详细的调试信息
      console.error('找不到目标的原因:', {
        selectedTargetId: this.data.selectedTargetId,
        targets: this.data.targets,
        targetsLength: this.data.targets.length,
        matchingTarget: this.data.targets.find(t => t.id === this.data.selectedTargetId)
      });
      return
    }
    
    // 验证target.id是否为有效的数字字符串
    if (isNaN(Number(target.id))) {
      wx.showToast({
        title: '无效的目标ID',
        icon: 'none'
      })
      return
    }
    
    wx.showLoading({ title: '记录中' })
    
    // 将分钟转换为小时，后端使用小时为单位
    const durationHours = this.data.selectedDuration / 60
    
    // 使用JSON请求体格式
    const requestData = {
      userId: this.userId,
      goalId: Number(target.id),
      durationHours: durationHours
    };
    
    wx.request({
      url: 'http://localhost:8080/api/goal/check-in',
      method: 'POST',
      header: {
        'Content-Type': 'application/json'
      },
      data: requestData,
      success: (res) => {
        console.log('打卡请求成功:', res);
        if (res.data && res.data.success) {
          wx.showToast({
            title: '记录成功',
            icon: 'success',
            duration: 1500,
            success: () => {
              setTimeout(() => {
                // 返回上一页并刷新数据
                wx.navigateBack({
                  delta: 1,
                  success: () => {
                    // 刷新上一页数据
                    const pages = getCurrentPages()
                    if (pages.length > 1) {
                      const prevPage = pages[pages.length - 2]
                      prevPage.onLoad() // 重新加载上一页数据
                    }
                  }
                })
              }, 1500)
            }
          })
        } else {
          wx.showToast({
            title: res.data ? res.data.message || '记录失败' : '记录失败',
            icon: 'none'
          })
        }
      },
      fail: (err) => {
        console.error('打卡请求失败:', err);
        console.error('请求数据:', requestData);
        wx.showToast({
          title: '网络错误',
          icon: 'none'
        })
      },
      complete: () => {
        wx.hideLoading()
      }
    })
  },
  
  navigateBack() {
    wx.navigateBack()
  },
  
  // 下拉刷新事件处理函数
  onPullDownRefresh: function() {
    // 重新加载目标数据
    wx.request({
      url: `${this.baseUrl}/goal/user/${this.userId}`,
      method: 'GET',
      success: (res) => {
        if (res.data && res.data.success) {
          let targets = res.data.data || [];
          
          // 处理目标数据，适配前端需要的格式
          const processedTargets = targets.map(target => {
            // 确保有默认值（适配后端数据结构）
            const totalTimeSpentVal = target.totalHours ? target.totalHours * 60 : 0; // 后端返回小时，转换为分钟
            const completedDaysVal = target.completedDays || 0;
            const targetDaysVal = target.totalDays || 30; // 后端字段名是totalDays
            
            // 基于天数计算进度（使用后端计算的progress或前端重新计算）
            const calculatedProgress = target.progress || this.calculateProgressByDays(completedDaysVal, targetDaysVal);
            
            return {
              id: target.id.toString(), // 后端id是Long类型，转换为字符串
              name: target.goalName, // 后端字段名是goalName
              progress: calculatedProgress,
              type: target.type || 'goal' // 后端返回的目标类型，默认为'goal'
            };
          });
          
          this.setData({ targets: processedTargets })
        } else {
          wx.showToast({
            title: '加载目标失败',
            icon: 'none'
          })
        }
      },
      fail: (err) => {
        wx.showToast({
          title: '加载目标失败',
          icon: 'none'
        })
        console.error('加载目标失败:', err)
      },
      complete: () => {
        // 停止下拉刷新动画
        wx.stopPullDownRefresh();
      }
    })
  }
  
})