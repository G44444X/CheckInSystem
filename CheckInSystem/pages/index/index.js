const app = getApp()

Page({
  data: {
    userId: null,
    activeFilter: 'day',
    selectedDate: '',
    allTaskList: [],
    personalTasks: [],
    groupTasks: [],
    showAddModal: false,
    taskContent: '',
    taskType: 'day',
    taskDate: ''
  },

  onLoad() {
    const today = this.getTodayStr()
    this.setData({
      selectedDate: today,
      taskDate: today
    })
    this.loadUserAndTasks()
  },

  onShow() {
    this.loadUserAndTasks()
  },

  loadUserAndTasks() {
    const user = app.globalData.userInfo
    if (user && user.id) {
      this.setData({ userId: Number(user.id) })
      this.loadTasks()
      this.loadGroupTodo()
    } else {
      this.setData({ allTaskList: [] })
    }
  },

  // 加载个人任务
  loadTasks() {
    const userId = this.data.userId
    if (!userId) return

    let url = this.data.activeFilter === 'day'
      ? 'http://192.168.43.10:8080/api/task/daily/list'
      : 'http://192.168.43.10:8080/api/task/cycle/list'

    let params = this.data.activeFilter === 'day'
      ? { userId, date: this.data.selectedDate }
      : { userId, taskType: this.data.activeFilter }

    wx.request({
      url,
      data: params,
      success: (res) => {
        if (res.data.code === 200 && res.data.data) {
          const personalTasks = res.data.data.map(item => ({
            ...item,
            showDelete: false,
            isGroupTask: false
          }))
          this.setData({ personalTasks })
          this.mergeAllTasks()
        } else {
          this.setData({ personalTasks: [] })
          this.mergeAllTasks()
        }
      }
    })
  },

  // 加载集体任务
  loadGroupTodo() {
    const userId = this.data.userId
    if (!userId) return

    wx.request({
      url: 'http://192.168.43.10:8080/api/task/group/todo',
      data: { userId },
      success: (res) => {
        if (res.data.code === 200) {
          const groupTasks = res.data.data.map(item => ({
            ...item,
            showDelete: false,
            isGroupTask: true,
            taskType: 'group',
            title: item.title,
            completed: item.completed,
            id: item.groupTaskId
          }))
          this.setData({ groupTasks })
          this.mergeAllTasks()
        }
      }
    })
  },

  // 合并个人+集体任务：只在 activeFilter 为 day 时才加入集体任务
  mergeAllTasks() {
    const personal = this.data.personalTasks || []
    const group = this.data.groupTasks || []
    let all = []

    if (this.data.activeFilter === 'day') {
      // 今日页：集体任务 + 个人任务
      all = [...group, ...personal]
    } else {
      // 周/月计划页：只显示个人任务，不显示集体任务
      all = [...personal]
    }
    this.setData({ allTaskList: all })
  },

  switchFilter(e) {
    this.setData({ activeFilter: e.currentTarget.dataset.type })
    this.loadTasks()
    // 切换到今日页时，重新加载集体任务；周/月页不用加载
    if (e.currentTarget.dataset.type === 'day') {
      this.loadGroupTodo()
    }
  },

  changeDate(e) {
    this.setData({ selectedDate: e.detail.value })
    this.loadTasks()
  },

  openAddModal() {
    this.setData({
      showAddModal: true,
      taskType: this.data.activeFilter,
      taskDate: this.getTodayStr()
    })
  },

  closeAddModal() {
    this.setData({ showAddModal: false, taskContent: '' })
  },

  onTaskInput(e) {
    this.setData({ taskContent: e.detail.value })
  },

  selectTaskType(e) {
    this.setData({ taskType: e.currentTarget.dataset.type })
  },

  changeTaskDate(e) {
    this.setData({ taskDate: e.detail.value })
  },

  confirmAddTask() {
    const user = app.globalData.userInfo
    if (!user) {
      wx.showToast({ title: '请先登录', icon: 'none' })
      return
    }

    const today = this.getTodayStr()
    let startDate, endDate, planDate;

    if (this.data.taskType === 'week') {
      startDate = today
      endDate = this.getDateAddDays(6)
      planDate = today
    } 
    else if (this.data.taskType === 'month') {
      startDate = today
      endDate = this.getDateAddDays(29)
      planDate = today
    } 
    else {
      startDate = this.data.taskDate
      endDate = this.data.taskDate
      planDate = this.data.taskDate
    }

    wx.request({
      url: "http://192.168.43.10:8080/api/task/add",
      method: "POST",
      header: { "Content-Type": "application/json" },
      data: {
        userId: user.id,
        title: this.data.taskContent,
        taskType: this.data.taskType,
        planDate: planDate,
        startDate: startDate,
        endDate: endDate
      },
      success: (res) => {
        if (res.data.code === 200) {
          wx.showToast({ title: '添加成功' })
          this.loadTasks()
          this.closeAddModal()
        }
      }
    })
  },

  toggleTask(e) {
    let id = e.currentTarget.dataset.id
    wx.request({
      url: "http://192.168.43.10:8080/api/task/daily/toggle",
      method: "POST",
      header: { "Content-Type": "application/json" },
      data: { taskId: id, userId: this.data.userId },
      success: () => this.loadTasks()
    })
  },

  toggleGroupTask(e) {
    const user = app.globalData.userInfo
    if (!user || !user.id) {
      wx.showToast({ title: '请先登录', icon: 'none' })
      return
    }
    const id = e.currentTarget.dataset.id
    wx.request({
      url: "http://192.168.43.10:8080/api/task/group/toggle",
      method: "POST",
      header: { "Content-Type": "application/json" },
      data: {
        taskId: id,
        userId: user.id
      },
      success: () => {
        this.loadGroupTodo()
        wx.showToast({ title: "状态已更新" })
      }
    })
  },

  deleteTask(e) {
    let id = e.currentTarget.dataset.id
    wx.request({
      url: "http://192.168.43.10:8080/api/task/delete",
      method: "POST",
      header: { "Content-Type": "application/json" },
      data: { taskId: id, userId: this.data.userId },
      success: () => {
        wx.showToast({ title: '删除成功' })
        this.loadTasks()
      }
    })
  },

  // 修复：只修改当前点击的任务，不重置所有任务的状态，避免页面闪烁
  toggleDelete(e) {
    const id = e.currentTarget.dataset.id;
    const allTaskList = this.data.allTaskList.map(item => {
      if (!item.isGroupTask) {
        return {
          ...item,
          showDelete: item.id === id ? !item.showDelete : false
        };
      }
      return item;
    });
    this.setData({ allTaskList });
  },

  getTodayStr() {
    let now = new Date()
    return this.formatDate(now)
  },

  getDateAddDays(days) {
    let now = new Date()
    let target = new Date(now.getTime() + days * 24 * 60 * 60 * 1000)
    return this.formatDate(target)
  },

  formatDate(date) {
    let y = date.getFullYear()
    let m = String(date.getMonth() + 1).padStart(2, '0')
    let d = String(date.getDate()).padStart(2, '0')
    return `${y}-${m}-${d}`
  }
})