const app = getApp()
Page({
  data: {
    userInfo: {
      nickname: '点击授权登录',
      avatar: 'https://thirdwx.qlogo.cn/mmopen/vi_32/POgEwh4mIHO4nibH0KlMECNjjGxQUq24ZEaGT4poC6icRiccVGKSyXwibcPq4BWmiaIGuG1icwxaQX6grC9VemZoJ8rg/132',
      id: '未登录'
    }
  },

  onShow() {
    if (app.globalData.userInfo && app.globalData.userInfo.id) {
      this.setData({ userInfo: app.globalData.userInfo })
    } else {
      const storedUser = wx.getStorageSync('userInfo')
      if (storedUser && storedUser.id) {
        app.globalData.userInfo = storedUser
        this.setData({ userInfo: storedUser })
      }
    }
  },

  doWxLogin() {
    wx.getUserProfile({
      desc: '获取你的微信头像和昵称',
      success: (info) => {
        const wxInfo = info.userInfo
        wx.login({
          success: (loginRes) => {
            wx.showLoading({ title: '登录中...' })
            wx.request({
              url: "http://192.168.43.10:8080/api/login",
              method: "POST",
              header: { "Content-Type": "application/json" },
              data: {
                code: loginRes.code,
                nickname: wxInfo.nickName,
                avatar: wxInfo.avatarUrl
              },
              success: (r) => {
                wx.hideLoading()
                if (r.data.code === 200) {
                  const userDBInfo = r.data.data.userInfo
                  app.globalData.userInfo = userDBInfo
                  wx.setStorageSync('userInfo', userDBInfo)
                  this.setData({ userInfo: userDBInfo })
                  wx.showToast({ title: '登录成功' })
                } else {
                  wx.showToast({ title: '登录失败', icon: 'none' })
                }
              },
              fail: () => {
                wx.hideLoading()
                wx.showToast({ title: '服务器连接失败', icon: 'none' })
              }
            })
          }
        })
      },
      fail: () => {
        wx.showToast({ title: '授权取消', icon: 'none' })
      }
    })
  },

  goGroupTask() {
    if (!app.globalData.userInfo || !app.globalData.userInfo.id) {
      wx.showToast({ title: '请先登录', icon: 'none' })
      return
    }
    wx.navigateTo({ url: '/pages/group/group' })
  }
})