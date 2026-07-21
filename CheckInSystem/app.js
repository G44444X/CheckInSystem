App({
  onLaunch() {
    const user = wx.getStorageSync('userInfo')
    if (user) {
      this.globalData.userInfo = user
    }
  },
  globalData: {
    userInfo: null
  }
})