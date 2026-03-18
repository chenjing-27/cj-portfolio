App({
  onLaunch() {
    // 检查登录状态
    const isLoggedIn = wx.getStorageSync('isLoggedIn')
    
    // 如果未登录且当前页面不是登录页面，则跳转到登录页面
    if (!isLoggedIn) {
      wx.redirectTo({
        url: '/pages/login/login'
      })
      return
    }
    
    // 初始化云开发环境（如果需要）
    // wx.cloud.init()
    
    // 加载本地存储数据
    if (!wx.getStorageSync('habits')) {
      wx.setStorageSync('habits', [
        {
          id: '1',
          name: '清晨喝水',
          icon: 'water',
          streak: 23,
          category: 'health',
          completed: false
        },
        {
          id: '2',
          name: '阅读30分钟',
          icon: 'book',
          streak: 15,
          category: 'study',
          completed: false
        },
        {
          id: '3',
          name: '运动',
          icon: 'sport',
          streak: 10,
          category: 'health',
          completed: false
        }
      ])
    }
    
    // 初始化示例目标数据
    this.initSampleTargets()
    
    if (!wx.getStorageSync('timeRecords')) {
      wx.setStorageSync('timeRecords', [])
    }
  },
  
  initSampleTargets: function() {
    const existingTargets = wx.getStorageSync('targets')
    // 只有在没有现有目标数据时才初始化示例数据
    if (!existingTargets || existingTargets.length === 0) {
      const sampleTargets = [
        {
          id: '1',
          name: '学习React',
          description: '掌握React基础知识和组件开发',
          progress: 30,
          daysLeft: 20
        },
        {
          id: '2',
          name: '每天运动',
          description: '保持健康的生活方式，每天至少运动30分钟',
          progress: 60,
          daysLeft: 15
        },
        {
          id: '3',
          name: '阅读技术书籍',
          description: '每周阅读至少2小时的技术书籍，提升专业技能',
          progress: 40,
          daysLeft: 25
        }
      ]
      wx.setStorageSync('targets', sampleTargets)
    }
  },
  
  globalData: {
    userInfo: null
  }
})