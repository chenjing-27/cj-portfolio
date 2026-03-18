Page({
  data: {
    // ==============================    
    // 1. 日程页面布局模块    
    // ==============================
    
    // 用户信息
    userId: 'fixed_user', // 固定用户ID，实际项目中应该从登录状态获取
    
    // 1.1 主页面组件
    viewType: 'month',
    selectedDate: null,
    
    // 1.2 头部布局
    currentYear: new Date().getFullYear(),
    currentMonth: new Date().getMonth() + 1,
    
    // 1.3 视图切换逻辑
    currentWeekStart: null,
    weekDays: [],
    weekStartDate: '',
    weekEndDate: '',
    
    // 1.4 底部导航
    completedHabits: [],
    unfinishedHabits: [],
    pendingHabits: [],
    
    // ==============================
    // 2. 月视图相关设置模块
    // ==============================
    
    // 2.1 月视图组件
    calendarDays: [],
    
    // 2.2 日历网格渲染
    isPastDate: false,
    isToday: false,
    
    // ==============================
    // 3. 周视图相关设置模块
    // ==============================
    
    // 3.1 周视图组件
    schedule: [],
    sortedSchedules: [],
    
    // 3.2 周视图布局
    showDatePicker: false,
    pickerYears: [],
    pickerMonths: [],
    pickerDays: [],
    pickerValue: [0, 0, 0],
    
    // 3.3 时间轴数据
    timeSlots: [],
    
    // 3.4 任务分组和排序
    selectedYear: new Date().getFullYear(),
    selectedMonth: new Date().getMonth() + 1,
    selectedDay: new Date().getDate(),
    
    // 3.5 状态区分逻辑
    showDateDetails: true
  },
  
  // ==============================
  // 1. 日程页面布局模块
  // ==============================
  
  // 页面生命周期方法
  onLoad() {
    // 初始化月视图
    this.generateCalendarDays()
    
    // 初始化周视图
    this.initWeekView()
    
    // 设置当前日期为选中状态
    const today = new Date()
    const todayStr = `${today.getFullYear()}-${today.getMonth() + 1}-${today.getDate()}`
    const todayDay = today.getDate()
    this.selectDate({ currentTarget: { dataset: { date: todayStr, day: todayDay } } })
  },
  
  onShow() {
    // 页面显示时强制刷新数据，无论是否有选中日期
    this.setData({
      showDateDetails: true // 始终显示详情框
    })
    
    // 如果有选中日期，重新加载该日期的数据
    if (this.data.selectedDate) {
      // 重新加载当前选中日期的数据
      this.loadDateHabits(this.data.selectedDate, this.data.isPastDate, this.data.isToday)
      
      // 更新月视图和周视图的选中状态
      this.updateMonthSelection(this.data.selectedDate)
      if (this.data.viewType === 'week') {
        this.updateWeekSelection(this.data.selectedDate)
      }
    }
    
    // 重新生成日历数据，确保新添加的日程能够显示
    this.generateCalendarDays()
    if (this.data.viewType === 'week') {
      this.generateWeekDays()
    }
  },
  
  // 视图切换方法
  switchView(e) {
    const { type } = e.currentTarget.dataset
    this.setData({ viewType: type })
  },
  
  // ==============================
  // 2. 月视图相关设置模块
  // ==============================
  
  // 2.1 月视图组件
  async generateCalendarDays() {
    const { currentYear, currentMonth } = this.data
    const days = []
    
    // 获取当月第一天是星期几（0-6，周日到周六）
    const firstDay = new Date(currentYear, currentMonth - 1, 1).getDay()
    
    // 获取当月天数
    const daysInMonth = new Date(currentYear, currentMonth, 0).getDate()
    
    // 获取上个月的天数
    const prevMonthDays = new Date(currentYear, currentMonth - 1, 0).getDate()
    
    // 填充上个月的空格
    for (let i = firstDay - 1; i >= 0; i--) {
      days.push({
        day: '',
        fullDate: '',
        isToday: false,
        isSelected: false,
        habits: 0
      })
    }
    
    // 填充当月日期
    const today = new Date()
    const todayStr = `${today.getFullYear()}-${String(today.getMonth() + 1).padStart(2, '0')}-${String(today.getDate()).padStart(2, '0')}`
    
    for (let i = 1; i <= daysInMonth; i++) {
      const fullDate = `${currentYear}-${String(currentMonth).padStart(2, '0')}-${String(i).padStart(2, '0')}`
      const isToday = fullDate === todayStr
      
      // 获取该日期的习惯数据
      const habits = await this.getHabitsForDate(fullDate)
      
      days.push({
        day: i,
        fullDate,
        isToday,
        isSelected: false,
        habits: habits.length
      })
    }
    
    // 填充下个月的空格（补齐42个单元格）
    const remainingCells = 42 - days.length
    for (let i = 0; i < remainingCells; i++) {
      days.push({
        day: '',
        fullDate: '',
        isToday: false,
        isSelected: false,
        habits: 0
      })
    }
    
    this.setData({ calendarDays: days })
  },
  
  // 2.2 日历网格渲染
  prevMonth() {
    let { currentYear, currentMonth } = this.data
    
    if (currentMonth === 1) {
      currentMonth = 12
      currentYear--
    } else {
      currentMonth--
    }
    
    this.setData({
      currentYear,
      currentMonth
    })
    
    this.generateCalendarDays()
  },
  
  nextMonth() {
    let { currentYear, currentMonth } = this.data
    
    if (currentMonth === 12) {
      currentMonth = 1
      currentYear++
    } else {
      currentMonth++
    }
    
    this.setData({
      currentYear,
      currentMonth
    })
    
    this.generateCalendarDays()
  },
  
  // 2.3 日期标注逻辑
  selectDate(e) {
    const { date, day } = e.currentTarget.dataset
    if (!date || !day) return
    
    // 判断日期类型
    const selectedDateObj = new Date(date)
    const today = new Date()
    today.setHours(0, 0, 0, 0)
    selectedDateObj.setHours(0, 0, 0, 0)
    
    const isToday = selectedDateObj.getTime() === today.getTime()
    const isPastDate = selectedDateObj < today
    
    // 检查是否是重复点击同一个日期
    const isSameDate = this.data.selectedDate === date
    
    this.setData({
      selectedDate: isSameDate ? null : date, // 点击相同日期时关闭详情框
      isPastDate,
      isToday,
      showDateDetails: true // 始终显示详情框，不再切换
    })
    
    // 获取该日期的习惯数据
    if (!isSameDate) {
      this.loadDateHabits(date, isPastDate, isToday)
    }
    
    // 更新月视图选中状态
    this.updateMonthSelection(date)
  },
  
  // 2.4 月视图交互
  jumpToToday() {
    const today = new Date()
    const todayStr = `${today.getFullYear()}-${today.getMonth() + 1}-${today.getDate()}`
    
    this.setData({
      currentYear: today.getFullYear(),
      currentMonth: today.getMonth() + 1
    })
    
    this.generateCalendarDays()
    
    // 直接设置选中状态，而不是调用selectDate
    const selectedDateObj = new Date(todayStr)
    const todayObj = new Date()
    todayObj.setHours(0, 0, 0, 0)
    selectedDateObj.setHours(0, 0, 0, 0)
    
    const isToday = selectedDateObj.getTime() === todayObj.getTime()
    const isPastDate = selectedDateObj < todayObj
    
    this.setData({
      selectedDate: todayStr,
      isPastDate,
      isToday,
      showDateDetails: true // 始终显示详情框
    })
    
    // 获取该日期的习惯数据
    this.loadDateHabits(todayStr, isPastDate, isToday)
    
    // 更新月视图选中状态
    this.updateMonthSelection(todayStr)
    
    // 如果当前是周视图，也要更新周视图数据
    if (this.data.viewType === 'week') {
      const currentWeekStart = this.getWeekStartDate(selectedDateObj)
      this.setData({ currentWeekStart })
      this.generateWeekDays()
      
      // 更新周视图选中状态
      this.updateWeekSelection(todayStr)
    }
  },
  
  // ==============================
  // 3. 周视图相关设置模块
  // ==============================
  
  // 3.1 周视图组件
  initWeekView() {
    const today = new Date()
    const currentWeekStart = this.getWeekStartDate(today)
    this.setData({ currentWeekStart })
    this.generateWeekDays()
  },
  
  // 3.2 周视图布局（按新要求）
  async generateWeekDays() {
    const { currentWeekStart } = this.data
    if (!currentWeekStart) return
    
    const weekDays = []
    const today = new Date()
    const todayStr = `${today.getFullYear()}-${today.getMonth() + 1}-${today.getDate()}`
    
    // 计算周结束日期（周日）
    const weekEndDate = new Date(currentWeekStart)
    weekEndDate.setDate(currentWeekStart.getDate() + 6)
    
    // 设置周范围显示
    const weekStartStr = `${currentWeekStart.getMonth() + 1}月${currentWeekStart.getDate()}日`
    const weekEndStr = `${weekEndDate.getMonth() + 1}月${weekEndDate.getDate()}日`
    
    // 生成一周的日期（周一至周日）
    for (let i = 0; i < 7; i++) {
      const date = new Date(currentWeekStart)
      date.setDate(currentWeekStart.getDate() + i)
      
      const year = date.getFullYear()
      const month = date.getMonth() + 1
      const day = date.getDate()
      const fullDate = `${year}-${String(month).padStart(2, '0')}-${String(day).padStart(2, '0')}`
      const isToday = fullDate === todayStr
      
      // 直接获取日程数据（不通过getHabitsForDate混合获取）
      const schedules = await this.getSchedulesForDate(fullDate)
      // 为每个日程添加type字段
      const scheduleItems = schedules.map(item => ({
        ...item,
        type: 'schedule'
      }))
      // 按时间排序
      const sortedSchedules = this.sortHabitsByTime(scheduleItems)
      
      weekDays.push({
        day: day,
        date: day,
        fullDate: fullDate,
        dayName: this.getDayName(i),
        isToday: isToday,
        isSelected: false,
        habits: sortedSchedules
      })
    }
    
    this.setData({ 
      weekDays,
      weekStartDate: weekStartStr,
      weekEndDate: weekEndStr
    })
  },
  
  // 3.3 任务分组和排序
  getDayName(dayIndex) {
    const dayNames = ['一', '二', '三', '四', '五', '六', '日']
    return dayNames[dayIndex]
  },
  
  // 按时间排序日程
  sortHabitsByTime(habits) {
    return habits.sort((a, b) => {
      // 获取时间进行比较
      const timeA = this.getTimeValue(a.time || a.startTime || '00:00')
      const timeB = this.getTimeValue(b.time || b.startTime || '00:00')
      return timeA - timeB
    })
  },
  
  // 仅获取指定日期的日程数据（用于周视图）
  getSchedulesForDate(date) {
    const { userId } = this.data;
    
    // 格式化日期为 yyyy-MM-dd 格式（确保月份和日期有前导零）
    const dateObj = new Date(date);
    const formattedDate = `${dateObj.getFullYear()}-${String(dateObj.getMonth() + 1).padStart(2, '0')}-${String(dateObj.getDate()).padStart(2, '0')}`;
    
    return new Promise((resolve, reject) => {
      wx.request({
        url: `http://localhost:8080/api/schedule/date?userId=${userId}&date=${formattedDate}`,
        method: 'GET',
        success: (res) => {
          if (res.data && res.data.success) {
            resolve(res.data.data || []);
          } else {
            console.error('获取日程失败:', res.data.message);
            resolve([]);
          }
        },
        fail: (err) => {
          console.error('获取日程请求失败:', err);
          resolve([]);
        }
      });
    });
  },
  
  getHabitsWithCheckInStatus(date) {
    const { userId } = this.data;
    return new Promise((resolve, reject) => {
      wx.request({
        url: `http://localhost:8080/api/habit/user/${userId}/date/${date}/check-in`,
        method: 'GET',
        success: (res) => {
          if (res.data && res.data.success) {
            resolve(res.data.data || []);
          } else {
            console.error('获取习惯打卡状态失败:', res.data.message);
            resolve([]);
          }
        },
        fail: (err) => {
          console.error('获取习惯打卡状态请求失败:', err);
          resolve([]);
        }
      });
    });
  },
  
  // 将时间字符串转换为可比较的数值
  getTimeValue(timeStr) {
    if (!timeStr) return 0
    
    // 处理全天日程
    if (timeStr === '全天') return 0
    
    // 处理时间格式如 "08:30"
    const timeParts = timeStr.split(':')
    if (timeParts.length === 2) {
      const hours = parseInt(timeParts[0])
      const minutes = parseInt(timeParts[1])
      return hours * 60 + minutes
    }
    
    return 0
  },
  
  async getHabitsForDate(date) {
    // 从API获取该日期的习惯打卡状态数据
    const habitsWithStatus = await this.getHabitsWithCheckInStatus(date);
    
    // 从API获取该日期的日程
    const dateSchedules = await this.getSchedulesForDate(date);
    
    // 返回习惯和日程的总数
    return [...habitsWithStatus, ...dateSchedules]
  },
  
  // 3.4 状态区分逻辑
  prevWeek() {
    const { currentWeekStart } = this.data
    const prevWeekStart = new Date(currentWeekStart)
    prevWeekStart.setDate(currentWeekStart.getDate() - 7)
    
    this.setData({ currentWeekStart: prevWeekStart })
    this.generateWeekDays()
  },
  
  nextWeek() {
    const { currentWeekStart } = this.data
    const nextWeekStart = new Date(currentWeekStart)
    nextWeekStart.setDate(currentWeekStart.getDate() + 7)
    
    this.setData({ currentWeekStart: nextWeekStart })
    this.generateWeekDays()
  },
  
  selectWeekDate(e) {
    const { date } = e.currentTarget.dataset
    if (!date) return
    
    // 判断日期类型
    const selectedDateObj = new Date(date);
    const today = new Date();
    today.setHours(0, 0, 0, 0);
    selectedDateObj.setHours(0, 0, 0, 0);
    
    const isToday = selectedDateObj.getTime() === today.getTime();
    const isPastDate = selectedDateObj < today;
    
    // 检查是否是重复点击同一个日期
    const isSameDate = this.data.selectedDate === date
    
    this.setData({ 
      selectedDate: isSameDate ? null : date,
      isPastDate,
      isToday,
      showDateDetails: true // 始终显示详情框，不再切换
    })
    
    // 获取该日期的习惯数据
    if (!isSameDate) {
      this.loadDateHabits(date, isPastDate, isToday);
    }
    
    // 更新周视图选中状态
    this.updateWeekSelection(date)
  },
  
  updateWeekSelection(selectedDate) {
    const { weekDays } = this.data
    const updatedWeekDays = weekDays.map(day => ({
      ...day,
      isSelected: day.fullDate === selectedDate
    }))
    
    this.setData({ weekDays: updatedWeekDays })
  },
  
  // ==============================
  // 4. 添加日程相关设置模块
  // ==============================
  
  // 加载指定日期的习惯和日程数据
  async loadDateHabits(date, isPastDate, isToday) {
    // 从后端API获取日程数据
    const dateSchedules = await this.getSchedulesForDate(date);
    
    // 从后端API获取习惯打卡状态数据
    const habitsWithStatus = await this.getHabitsWithCheckInStatus(date);
    
    // 获取当前日期对象
    const currentDate = new Date(date);
    const currentDayOfWeek = currentDate.getDay().toString(); // 0-6 周日到周六
    
    // 处理习惯数据
    if (isPastDate || isToday) {
      // 过去日期或今天 - 显示已完成和未完成（只包含习惯）
      const completedHabits = habitsWithStatus.filter(habit => habit.completed).map(habit => ({
        id: habit.id,
        name: habit.name,
        time: habit.checkInTime || '08:00', // 使用实际的打卡时间或默认时间
        duration: habit.durationHours ? `${habit.durationHours}小时` : '',
        type: 'habit'
      }));
      
      // 未完成的习惯：除了已完成习惯之外的所有习惯
      const unfinishedHabits = habitsWithStatus.filter(habit => !habit.completed).map(habit => ({
        id: habit.id,
        name: habit.name,
        type: 'habit'
      }));
      
      // 日程单独显示在日程分区
      let scheduleItems = dateSchedules.map(schedule => ({
        id: schedule.id,
        name: schedule.name,
        time: schedule.startTime || '',
        duration: schedule.endTime ? `${schedule.startTime}-${schedule.endTime}` : '',
        type: 'schedule',
        checkIns: schedule.checkIns || [] // 添加打卡记录
      }));
      
      // 按时间顺序排序日程项目
      scheduleItems.sort((a, b) => {
        // 如果没有开始时间，排在最后
        if (!a.time && !b.time) return 0;
        if (!a.time) return 1;
        if (!b.time) return -1;
        
        // 按开始时间排序
        return a.time.localeCompare(b.time);
      });
      
      this.setData({
        completedHabits: completedHabits, // 只包含习惯，不包含日程
        unfinishedHabits,
        pendingHabits: [], // 清空待完成列表
        schedule: scheduleItems, // 设置独立的日程数组
        hasCompletedHabits: completedHabits.length > 0
      });
    } else {
      // 未来日期 - 显示待完成（仅显示习惯，不显示日程）
      const pendingHabits = habitsWithStatus.map(habit => ({
        id: habit.id,
        name: habit.name,
        reminderTime: '08:00', // 这里可以替换为实际的提醒时间数据
        type: 'habit'
      }));
      
      // 日程单独显示在日程分区
      let scheduleItems = dateSchedules.map(schedule => ({
        id: schedule.id,
        name: schedule.name,
        reminderTime: schedule.startTime || '全天',
        duration: schedule.endTime ? `${schedule.startTime}-${schedule.endTime}` : '',
        type: 'schedule',
        checkIns: schedule.checkIns || [] // 添加打卡记录
      }));
      
      // 按时间顺序排序日程项目
      scheduleItems.sort((a, b) => {
        // 如果没有开始时间，排在最后
        if (!a.reminderTime && !b.reminderTime) return 0;
        if (!a.reminderTime) return 1;
        if (!b.reminderTime) return -1;
        
        // 按开始时间排序
        return a.reminderTime.localeCompare(b.reminderTime);
      });
      
      this.setData({
        pendingHabits: pendingHabits, // 只包含习惯，不包含日程
        completedHabits: [], // 清空已完成列表
        unfinishedHabits: [], // 清空未完成列表
        schedule: scheduleItems, // 设置独立的日程数组
        hasCompletedHabits: false
      });
    }
  },
  
  // 日期选择器相关方法
  showDatePicker() {
    const today = new Date()
    const currentYear = today.getFullYear()
    const currentMonth = today.getMonth() + 1
    const currentDay = today.getDate()
    
    // 生成年份列表（当前年份前后5年）
    const pickerYears = []
    for (let i = currentYear - 5; i <= currentYear + 5; i++) {
      pickerYears.push(`${i}年`)
    }
    
    // 生成月份列表
    const pickerMonths = []
    for (let i = 1; i <= 12; i++) {
      pickerMonths.push(`${i}月`)
    }
    
    // 生成日期列表（默认31天）
    const pickerDays = []
    for (let i = 1; i <= 31; i++) {
      pickerDays.push(`${i}日`)
    }
    
    this.setData({
      showDatePicker: true,
      selectedYear: currentYear,
      selectedMonth: currentMonth,
      selectedDay: currentDay,
      selectedWeekday: this.getWeekday(currentYear, currentMonth, currentDay),
      pickerYears,
      pickerMonths,
      pickerDays,
      pickerValue: [pickerYears.indexOf(`${currentYear}年`), currentMonth - 1, currentDay - 1]
    })
  },
  
  cancelDatePicker() {
    this.setData({
      showDatePicker: false
    })
  },
  
  confirmDatePicker() {
    const { selectedYear, selectedMonth, selectedDay } = this.data
    const selectedDate = `${selectedYear}-${selectedMonth}-${selectedDay}`
    
    // 判断日期类型
    const selectedDateObj = new Date(selectedDate)
    const today = new Date()
    today.setHours(0, 0, 0, 0)
    selectedDateObj.setHours(0, 0, 0, 0)
    
    const isToday = selectedDateObj.getTime() === today.getTime()
    const isPastDate = selectedDateObj < today
    
    this.setData({
      selectedDate,
      isPastDate,
      isToday,
      showDatePicker: false,
      showDateDetails: true // 始终显示详情框
    })
    
    // 获取该日期的习惯数据
    this.loadDateHabits(selectedDate, isPastDate, isToday)
    
    // 更新月视图数据
    this.setData({
      currentYear: selectedYear,
      currentMonth: selectedMonth
    })
    this.generateCalendarDays()
    
    // 更新月视图选中状态
    this.updateMonthSelection(selectedDate)
    
    // 如果当前是周视图，也要更新周视图数据
    if (this.data.viewType === 'week') {
      const currentWeekStart = this.getWeekStartDate(selectedDateObj)
      this.setData({ currentWeekStart })
      this.generateWeekDays()
      
      // 更新周视图选中状态
      this.updateWeekSelection(selectedDate)
    }
  },
  
  onPickerChange(e) {
    const value = e.detail.value
    const { pickerYears, pickerMonths, pickerDays } = this.data
    
    const selectedYear = parseInt(pickerYears[value[0]])
    const selectedMonth = parseInt(pickerMonths[value[1]])
    const selectedDay = parseInt(pickerDays[value[2]])
    
    // 检查日期是否有效
    const daysInMonth = new Date(selectedYear, selectedMonth, 0).getDate()
    if (selectedDay > daysInMonth) {
      // 如果选择的日期大于该月的天数，则使用该月的最后一天
      this.setData({
        selectedDay: daysInMonth,
        pickerValue: [value[0], value[1], daysInMonth - 1],
        selectedWeekday: this.getWeekday(selectedYear, selectedMonth, daysInMonth)
      })
    } else {
      this.setData({
        selectedYear,
        selectedMonth,
        selectedDay,
        pickerValue: value,
        selectedWeekday: this.getWeekday(selectedYear, selectedMonth, selectedDay)
      })
    }
  },
  
  getWeekday(year, month, day) {
    const date = new Date(year, month - 1, day)
    const weekdays = ['日', '一', '二', '三', '四', '五', '六']
    return `星期${weekdays[date.getDay()]}`
  },
  
  // 获取周开始日期（周一）
  getWeekStartDate(date) {
    const day = date.getDay()
    const monday = new Date(date)
    const dayOfWeek = day === 0 ? 7 : day // 周日为7，周一为1
    monday.setDate(date.getDate() - (dayOfWeek - 1))
    return monday
  },
  
  // 更新月视图选中状态
  updateMonthSelection(selectedDate) {
    const { calendarDays } = this.data
    const updatedCalendarDays = calendarDays.map(day => ({
      ...day,
      isSelected: day.fullDate === selectedDate
    }))
    
    this.setData({ calendarDays: updatedCalendarDays })
  },

  // 长按日程事件处理
  onScheduleLongPress(e) {
    const schedule = e.currentTarget.dataset.schedule;
    const date = e.currentTarget.dataset.date;
    
    wx.showModal({
      title: '删除确认',
      content: `确定要删除日程"${schedule.name}"吗？`,
      success: (res) => {
        if (res.confirm) {
          this.deleteSchedule(schedule.id);
        }
      }
    });
  },

  // 删除日程
  deleteSchedule(scheduleId) {
    const { userId } = this.data;
    
    wx.request({
      url: `http://localhost:8080/api/schedule/${scheduleId}?userId=${userId}`,
      method: 'DELETE',
      success: (res) => {
        if (res.data && res.data.success) {
          wx.showToast({
            title: '删除成功',
            icon: 'success'
          });
          // 刷新当前视图数据
          if (this.data.viewType === 'week') {
            this.generateWeekDays();
          } else {
            this.generateCalendarDays();
          }
        } else {
          wx.showToast({
            title: '删除失败',
            icon: 'error'
          });
        }
      },
      fail: (err) => {
        console.error('删除日程请求失败:', err);
        wx.showToast({
          title: '删除失败',
          icon: 'error'
        });
      }
    });
  },

  // 添加日程
  addEvent() {
    wx.navigateTo({
      url: '/pages/add-calendar-record/add-calendar-record?date=' + (this.data.selectedDate || '')
    })
  }
});