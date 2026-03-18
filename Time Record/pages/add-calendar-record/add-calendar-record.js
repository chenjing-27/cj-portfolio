Page({
  // ============================== 
  // 1. 添加日程整体页面布局模块 
  // ============================== 
  data: {
    // 日程基本信息
    scheduleName: '',
    startTime: '',
    endTime: '',
    
    // 重复设置
    isRepeat: false,
    repeatType: 'weekly', // weekly, weekdays, custom
    selectedWeekdays: [], // 0-6 周日到周六
    customStartDate: '',
    customEndDate: '',
    
    // 时间选择器相关
    showStartTimePicker: false,
    showEndTimePicker: false,
    showStartDatePicker: false,
    showEndDatePicker: false,
    
    // 滚动时间选择器数据
    timePickerHours: [],
    timePickerMinutes: [],
    startTimeValue: [9, 0], // 默认开始时间 09:00
    endTimeValue: [10, 0], // 默认结束时间 10:00
    
    // 滚动日期选择器数据
    datePickerYears: [],
    datePickerMonths: [],
    datePickerDays: [],
    startDateValue: [0, 0, 0], // 默认开始日期
    endDateValue: [0, 0, 0], // 默认结束日期
    currentDatePicker: '', // 当前操作的日期选择器类型
    
    // 日期参数
    selectedDate: '',
    
    // 自定义时长相关
    showCustomDuration: false,
    customDuration: 60, // 默认60分钟
    durationPreview: '1小时'
  },

  onLoad(options) {
    // 获取从日历页面传递的日期参数
    if (options && options.date) {
      this.setData({ selectedDate: options.date })
    } else {
      // 如果没有传递日期，默认使用今天
      const today = new Date()
      const todayStr = `${today.getFullYear()}-${today.getMonth() + 1}-${today.getDate()}`
      this.setData({ selectedDate: todayStr })
    }
    
    // 初始化时间选择器数据
    this.initTimePickerData()
    
    // 初始化日期选择器数据
    this.initDatePickerData()
    
    // 初始化默认时间（当前时间+1小时）
    this.initDefaultTimes()
    
    // 根据默认重复类型设置星期选择
    this.setDefaultWeekdays()
  },

  // 初始化时间选择器数据
  initTimePickerData() {
    // 生成小时数据 (0-23)
    const hours = []
    for (let i = 0; i < 24; i++) {
      hours.push({
        label: i < 10 ? `0${i}` : `${i}`,
        value: i
      })
    }
    
    // 生成分钟数据 (0-59)
    const minutes = []
    for (let i = 0; i < 60; i++) {
      minutes.push({
        label: i < 10 ? `0${i}` : `${i}`,
        value: i
      })
    }
    
    this.setData({
      timePickerHours: hours,
      timePickerMinutes: minutes
    })
  },

  // 初始化日期选择器数据
  initDatePickerData() {
    const currentYear = new Date().getFullYear()
    
    // 生成年份数据 (当前年份-10 到 当前年份+10)
    const years = []
    for (let i = currentYear - 10; i <= currentYear + 10; i++) {
      years.push({
        label: `${i}年`,
        value: i
      })
    }
    
    // 生成月份数据 (1-12)
    const months = []
    for (let i = 1; i <= 12; i++) {
      months.push({
        label: `${i}月`,
        value: i
      })
    }
    
    // 生成天数数据 (1-31)
    const days = []
    for (let i = 1; i <= 31; i++) {
      days.push({
        label: `${i}日`,
        value: i
      })
    }
    
    this.setData({
      datePickerYears: years,
      datePickerMonths: months,
      datePickerDays: days
    })
  },

  // 初始化默认时间
  initDefaultTimes() {
    const now = new Date()
    const startHour = now.getHours()
    const startMinute = Math.floor(now.getMinutes() / 5) * 5 // 5分钟间隔
    
    // 结束时间比开始时间晚1小时
    let endHour = startHour + 1
    let endMinute = startMinute
    
    if (endHour >= 24) {
      endHour = 23
      endMinute = 59
    }
    
    const startTimeStr = `${startHour.toString().padStart(2, '0')}:${startMinute.toString().padStart(2, '0')}`
    const endTimeStr = `${endHour.toString().padStart(2, '0')}:${endMinute.toString().padStart(2, '0')}`
    
    // 设置默认日期（当前日期和第二天）
    const currentYear = now.getFullYear()
    const currentMonth = now.getMonth() + 1
    const currentDay = now.getDate()
    
    const endDate = new Date(now)
    endDate.setDate(endDate.getDate() + 1) // 改为第二天而不是30天后
    const endYear = endDate.getFullYear()
    const endMonth = endDate.getMonth() + 1
    const endDay = endDate.getDate()
    
    // 找到年份、月份、天数在数组中的索引
    const yearIndex = Math.max(0, this.data.datePickerYears.findIndex(item => item.value === currentYear))
    const monthIndex = Math.max(0, this.data.datePickerMonths.findIndex(item => item.value === currentMonth))
    const dayIndex = Math.max(0, this.data.datePickerDays.findIndex(item => item.value === currentDay))
    
    const endYearIndex = Math.max(0, this.data.datePickerYears.findIndex(item => item.value === endYear))
    const endMonthIndex = Math.max(0, this.data.datePickerMonths.findIndex(item => item.value === endMonth))
    const endDayIndex = Math.max(0, this.data.datePickerDays.findIndex(item => item.value === endDay))
    
    // 设置滚动选择器的默认值
    this.setData({
      startTime: startTimeStr,
      endTime: endTimeStr,
      startTimeValue: [startHour, startMinute],
      endTimeValue: [endHour, startMinute],
      startDateValue: [yearIndex, monthIndex, dayIndex],
      endDateValue: [endYearIndex, endMonthIndex, endDayIndex],
      customStartDate: `${currentYear}-${currentMonth.toString().padStart(2, '0')}-${currentDay.toString().padStart(2, '0')}`,
      customEndDate: `${endYear}-${endMonth.toString().padStart(2, '0')}-${endDay.toString().padStart(2, '0')}`
    })
  },

  // 提交日程
  submitSchedule() {
    // 验证必填项
    if (!this.data.scheduleName.trim()) {
      wx.showToast({
        title: '请输入日程名称',
        icon: 'none'
      })
      return
    }
    
    // 验证时间设置
    if (this.data.startTime && this.data.endTime) {
      const startTime = this.parseTime(this.data.startTime)
      const endTime = this.parseTime(this.data.endTime)
      
      if (startTime >= endTime) {
        wx.showToast({
          title: '结束时间必须晚于开始时间',
          icon: 'none'
        })
        return
      }
    }
    
    // 验证重复设置
    if (this.data.isRepeat) {
      if (this.data.repeatType === 'custom') {
        if (!this.data.customStartDate || !this.data.customEndDate) {
          wx.showToast({
            title: '请选择日期范围',
            icon: 'none'
          })
          return
        }
        
        const startDate = new Date(this.data.customStartDate)
        const endDate = new Date(this.data.customEndDate)
        
        if (startDate >= endDate) {
          wx.showToast({
            title: '结束日期必须晚于开始日期',
            icon: 'none'
          })
          return
        }
      }
    }
    
    // 保存日程数据
    this.saveSchedule()
  },

  // 保存日程数据
  saveSchedule() {
    const schedule = {
      userId: 'fixed_user', // 临时使用固定用户ID，实际应用中应该从登录信息获取
      name: this.data.scheduleName.trim(),
      startTime: this.data.startTime,
      endTime: this.data.endTime,
      date: this.data.selectedDate,
      isRepeat: this.data.isRepeat,
      repeatType: this.data.repeatType,
      selectedWeekdays: this.data.selectedWeekdays,
      customStartDate: this.data.customStartDate,
      customEndDate: this.data.customEndDate
    }
    
    // 调用后端API保存日程
    wx.request({
      url: 'http://localhost:8080/api/schedule',
      method: 'POST',
      data: schedule,
      header: {
        'Content-Type': 'application/json'
      },
      success: (res) => {
        if (res.data && res.data.success) {
          wx.showToast({
            title: '日程添加成功',
            icon: 'success',
            duration: 1500,
            success: () => {
              setTimeout(() => {
                // 返回日历页面
                wx.navigateBack({
                  delta: 1,
                  success: () => {
                    // 通知日历页面强制刷新数据
                    const pages = getCurrentPages()
                    if (pages.length > 1) {
                      const prevPage = pages[pages.length - 2]
                      if (prevPage) {
                        // 强制刷新日历页面的所有数据
                        setTimeout(() => {
                          // 确保数据已保存后再刷新
                          if (prevPage.onShow) {
                            prevPage.onShow()
                          }
                        }, 100)
                      }
                    }
                  }
                })
              }, 1500)
            }
          })
        } else {
          wx.showToast({
            title: '添加失败: ' + (res.data?.message || '未知错误'),
            icon: 'none'
          })
        }
      },
      fail: (err) => {
        console.error('保存日程失败:', err)
        wx.showToast({
          title: '网络错误，请稍后重试',
          icon: 'none'
        })
      }
    })
  },

  navigateBack() {
    wx.navigateBack()
  },

  // ============================== 
  // 2. 日程名称相关设置模块 
  // ============================== 

  // 处理日程名称输入
  onScheduleNameInput(e) {
    this.setData({ scheduleName: e.detail.value })
  },

  // ============================== 
  // 3. 时间设置相关设置模块 
  // ============================== 

  // 显示开始时间选择器
  showStartTimePicker() {
    this.setData({ showStartTimePicker: true })
  },

  // 显示结束时间选择器
  showEndTimePicker() {
    this.setData({ showEndTimePicker: true })
  },

  // 确认开始时间选择
  confirmStartTime() {
    this.setData({
      showStartTimePicker: false
    })
  },

  // 确认结束时间选择
  confirmEndTime() {
    this.setData({
      showEndTimePicker: false
    })
  },

  // 开始时间滚动选择器变化
  onStartTimeChange(e) {
    const value = e.detail.value
    this.setData({
      startTimeValue: value
    })
    
    // 更新显示的时间字符串
    this.updateStartTimeString(value)
  },

  // 结束时间滚动选择器变化
  onEndTimeChange(e) {
    const value = e.detail.value
    this.setData({
      endTimeValue: value
    })
    
    // 更新显示的时间字符串
    this.updateEndTimeString(value)
  },

  // 更新开始时间字符串
  updateStartTimeString(value) {
    const [hourIndex, minuteIndex] = value
    const hour = this.data.timePickerHours[hourIndex].value
    const minute = this.data.timePickerMinutes[minuteIndex].value
    
    const timeStr = `${hour.toString().padStart(2, '0')}:${minute.toString().padStart(2, '0')}`
    this.setData({
      startTime: timeStr
    })
  },

  // 更新结束时间字符串
  updateEndTimeString(value) {
    const [hourIndex, minuteIndex] = value
    const hour = this.data.timePickerHours[hourIndex].value
    const minute = this.data.timePickerMinutes[minuteIndex].value
    
    const timeStr = `${hour.toString().padStart(2, '0')}:${minute.toString().padStart(2, '0')}`
    this.setData({
      endTime: timeStr
    })
  },

  // 取消时间选择
  cancelTimePicker() {
    this.setData({
      showStartTimePicker: false,
      showEndTimePicker: false
    })
  },
  
  // 解析时间字符串为分钟数
  parseTime(timeStr) {
    const [hours, minutes] = timeStr.split(':').map(Number)
    return hours * 60 + minutes
  },

  // ============================== 
  // 4. 重复设置相关设置模块 
  // ============================== 

  // 设置默认星期选择
  setDefaultWeekdays() {
    let selectedWeekdays = []
    if (this.data.repeatType === 'weekdays') {
      // 工作日：周一至周五
      selectedWeekdays = ['1', '2', '3', '4', '5']
    } else if (this.data.repeatType === 'custom') {
      // 自定义日期：清空星期选择
      selectedWeekdays = []
    }
    
    this.setData({ selectedWeekdays })
  },
  
  // 切换重复设置开关
  toggleRepeat(e) {
    this.setData({ isRepeat: e.detail.value })
  },
  
  // 选择重复类型
  selectRepeatType(e) {
    const repeatType = e.currentTarget.dataset.type
    let selectedWeekdays = []
    
    // 根据重复类型设置默认值
    if (repeatType === 'weekdays') {
      // 工作日：周一至周五
      selectedWeekdays = ['1', '2', '3', '4', '5']
    } else if (repeatType === 'custom') {
      // 自定义日期：清空星期选择
      selectedWeekdays = []
    }
    
    this.setData({ 
      repeatType: repeatType,
      selectedWeekdays: selectedWeekdays
    })
  },
  
  // 切换星期选择
  toggleWeekday(e) {
    const day = e.currentTarget.dataset.day
    let selectedWeekdays = [...this.data.selectedWeekdays]
    
    const index = selectedWeekdays.indexOf(day)
    if (index > -1) {
      selectedWeekdays.splice(index, 1)
    } else {
      selectedWeekdays.push(day)
    }
    
    this.setData({ 
      selectedWeekdays: selectedWeekdays
    })
  },
  
  // 显示开始日期选择器
  showStartDatePicker() {
    this.setData({ 
      showStartDatePicker: true,
      currentDatePicker: 'start' // 标记当前操作的是开始日期
    })
  },
  
  // 显示结束日期选择器
  showEndDatePicker() {
    this.setData({ 
      showEndDatePicker: true,
      currentDatePicker: 'end' // 标记当前操作的是结束日期
    })
  },
  
  // 开始日期滚动选择器变化
  onStartDateChange(e) {
    const value = e.detail.value
    this.setData({
      startDateValue: value
    })
    
    // 更新显示的日期字符串
    this.updateStartDateString(value)
  },
  
  // 结束日期滚动选择器变化
  onEndDateChange(e) {
    const value = e.detail.value
    this.setData({
      endDateValue: value
    })
    
    // 更新显示的日期字符串
    this.updateEndDateString(value)
  },
  
  // 更新开始日期字符串
  updateStartDateString(value) {
    const [yearIndex, monthIndex, dayIndex] = value
    const year = this.data.datePickerYears[yearIndex].value
    const month = this.data.datePickerMonths[monthIndex].value
    const day = this.data.datePickerDays[dayIndex].value
    
    const dateStr = `${year}-${month.toString().padStart(2, '0')}-${day.toString().padStart(2, '0')}`
    this.setData({
      customStartDate: dateStr
    })
  },
  
  // 更新结束日期字符串
  updateEndDateString(value) {
    const [yearIndex, monthIndex, dayIndex] = value
    const year = this.data.datePickerYears[yearIndex].value
    const month = this.data.datePickerMonths[monthIndex].value
    const day = this.data.datePickerDays[dayIndex].value
    
    const dateStr = `${year}-${month.toString().padStart(2, '0')}-${day.toString().padStart(2, '0')}`
    this.setData({
      customEndDate: dateStr
    })
  },
  
  // 确认日期选择
  confirmDatePicker() {
    if (this.data.currentDatePicker === 'start') {
      this.setData({ showStartDatePicker: false })
    } else if (this.data.currentDatePicker === 'end') {
      this.setData({ showEndDatePicker: false })
    }
  },
  
  // 取消日期选择器
  cancelDatePicker() {
    this.setData({
      showStartDatePicker: false,
      showEndDatePicker: false
    })
  },
  
  // 处理自定义时长输入
  onCustomDurationInput(e) {
    const customDuration = parseInt(e.detail.value) || 0
    this.setData({
      customDuration: customDuration
    })
    this.updateDurationPreview(customDuration)
  },
  
  // 更新时长预览
  updateDurationPreview(duration) {
    const hours = Math.floor(duration / 60)
    const minutes = duration % 60
    
    let preview = ''
    if (hours > 0) {
      preview += hours + '小时'
    }
    if (minutes > 0) {
      preview += minutes + '分钟'
    }
    if (preview === '') {
      preview = '0分钟'
    }
    
    this.setData({
      durationPreview: preview
    })
  },
  
  // 取消自定义时长输入
  cancelCustomDuration() {
    this.setData({
      showCustomDuration: false
    })
  },
  
  // 确认自定义时长输入
  confirmCustomDuration() {
    this.setData({
      showCustomDuration: false
    })
  }
})