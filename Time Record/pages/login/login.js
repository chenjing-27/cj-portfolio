Page({
  data: {
    username: '',
    password: '',
    isLoading: false
  },

  // 用户名输入
  onUsernameInput(e) {
    this.setData({
      username: e.detail.value
    })
  },

  // 密码输入
  onPasswordInput(e) {
    this.setData({
      password: e.detail.value
    })
  },

  // 登录按钮点击
  onLogin() {
    let { username, password } = this.data
    
    // 处理用户名，移除所有空格并替换为下划线
    username = username.trim().replace(/\s+/g, '_')
    
    // 简单的表单验证
    if (!username) {
      wx.showToast({
        title: '请输入用户名',
        icon: 'none'
      })
      return
    }
    
    if (!password.trim()) {
      wx.showToast({
        title: '请输入密码',
        icon: 'none'
      })
      return
    }
    
    this.setData({ isLoading: true })
    
    // 调用后端登录API
    wx.request({
      url: 'http://localhost:8080/api/user/login',
      method: 'POST',
      header: {
        'content-type': 'application/json',
        'userid': username, // 在请求头中传递用户ID
        'password': password // 在请求头中传递密码
      },
      data: {},
      success: (res) => {
        if (res.data && res.data.success) {
          // 登录成功，保存登录状态和用户信息
          wx.setStorageSync('isLoggedIn', true)
          wx.setStorageSync('userInfo', res.data.data)
          wx.setStorageSync('userId', username) // 保存用户ID，用于后续API调用
          
          wx.showToast({
            title: '登录成功',
            icon: 'success'
          })
          
          // 跳转到首页
          wx.switchTab({
            url: '/pages/index/index'
          })
        } else {
          wx.showToast({
            title: res.data.message || '登录失败',
            icon: 'none'
          })
        }
      },
      fail: (error) => {
        wx.showToast({
          title: '网络错误，登录失败',
          icon: 'none'
        })
        console.error('登录请求失败:', error)
      },
      complete: () => {
        this.setData({ isLoading: false })
      }
    })
  },

  // 注册按钮点击
  onRegister() {
    wx.showToast({
      title: '注册功能开发中',
      icon: 'none'
    })
  },

  // 忘记密码
  onForgotPassword() {
    wx.showToast({
      title: '找回密码功能开发中',
      icon: 'none'
    })
  }
})