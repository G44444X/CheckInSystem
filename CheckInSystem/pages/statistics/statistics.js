const app = getApp()

Page({
  data: {
    year: 0,
    month: 0,
    pickerValue: '',
    calendar: [],
    selectedDate: '',
    todayTasks: []
  },

  onLoad() {
    const now = new Date()
    const year = now.getFullYear()
    const month = now.getMonth() + 1
    const pickerValue = year + '-' + (month < 10 ? '0' + month : month)
    this.setData({
      year: year,
      month: month,
      pickerValue: pickerValue
    })
    this.initCalendar(year, month)

    if (app.globalData.userInfo) {
      this.loadMonthData()
    } else {
      app.loginCallback = () => {
        this.loadMonthData()
      }
    }
  },

  // 年月选择器事件：去掉解构，兼容旧版小程序
  onPickerChange(e) {
    const value = e.detail.value
    const arr = value.split('-')
    const year = parseInt(arr[0])
    const month = parseInt(arr[1])

    this.setData({
      year: year,
      month: month,
      pickerValue: value,
      selectedDate: '',
      todayTasks: []
    })

    this.initCalendar(year, month)
    this.loadMonthData()
  },

  initCalendar(year, month) {
    const firstDay = new Date(year, month - 1, 1).getDay()
    const firstDayIndex = firstDay === 0 ? 6 : firstDay - 1
    const days = new Date(year, month, 0).getDate()
    const calendar = []

    for (let i = 0; i < firstDayIndex; i++) {
      calendar.push({ empty: true })
    }

    for (let d = 1; d <= days; d++) {
      const dayStr = d < 10 ? '0' + d : d
      const monthStr = month < 10 ? '0' + month : month
      const date = year + '-' + monthStr + '-' + dayStr
      calendar.push({
        date: date,
        day: d,
        status: 'pink',
        percent: 0,
        selected: false
      })
    }

    this.setData({ calendar: calendar })
  },

  loadMonthData() {
    const user = app.globalData.userInfo
    if (!user) return
    const calendar = this.data.calendar

    const promises = calendar.map(item => {
      if (!item.date) return Promise.resolve()
      return new Promise(resolve => {
        wx.request({
          url: 'http://192.168.43.10:8080/api/task/daily/list',
          data: { userId: user.id, date: item.date },
          success: res => {
            const tasks = res.data.data || []
            const total = tasks.length
            const done = tasks.filter(t => t.completed === 1).length
            item.percent = total > 0 ? Math.round((done / total) * 100) : 0

            if (total === 0) {
              item.status = 'pink'
            } else if (item.percent === 100) {
              item.status = 'green'
            } else {
              item.status = 'red'
            }
            resolve()
          }
        })
      })
    })

    Promise.all(promises).then(() => {
      this.setData({ calendar: calendar })
    })
  },

  selectDay(e) {
    const date = e.currentTarget.dataset.date
    const calendar = this.data.calendar

    calendar.forEach(item => {
      item.selected = false
    })
    const target = calendar.find(item => item.date === date)
    if (target) target.selected = true

    this.setData({ calendar: calendar, selectedDate: date })
    this.loadTasks(date)
  },

  loadTasks(date) {
    const user = app.globalData.userInfo
    if (!user) return

    wx.request({
      url: 'http://192.168.43.10:8080/api/task/daily/list',
      data: { userId: user.id, date: date },
      success: res => {
        this.setData({ todayTasks: res.data.data || [] })
      }
    })
  }
})