const app = getApp();

Page({
  data: {
    taskList: [],
    showAddModal: false,
    groupCode: "",
    startDate: "",
    endDate: "",
    taskTitle: ""
  },

  onLoad(options) {
    this.setData({
      startDate: this.getToday(),
      endDate: this.getToday()
    });
    this.refreshList();
  },

  onShow() {
    this.refreshList();
  },

  refreshList() {
    let user = app.globalData.userInfo;
    if (!user || !user.id) {
      wx.showToast({ title: '请先登录', icon: 'none' })
      return;
    }

    wx.request({
      url: 'http://192.168.43.10:8080/api/task/group/list?userId=' + user.id,
      method: 'GET',
      success: (res) => {
        if (res.data.code === 200) {
          let list = res.data.data || [];
          list = list.map(item => {
            item.showDelete = false;
            item.completed = Number(item.completed);
            return item;
          });
          this.setData({ taskList: list });
        }
      }
    })
  },

  toggleDelete(e) {
    const id = Number(e.currentTarget.dataset.id);
    const list = this.data.taskList.map(item => ({
      ...item,
      showDelete: item.groupTaskId === id ? !item.showDelete : false
    }));
    this.setData({ taskList: list });
  },

  toggleTask(e) {
    let user = app.globalData.userInfo;
    if (!user || !user.id) return;

    const taskId = Number(e.currentTarget.dataset.id);
    const list = this.data.taskList.map(item => {
      if (item.groupTaskId === taskId) {
        return { 
          ...item, 
          completed: item.completed === 1 ? 0 : 1,
          showDelete: false
        };
      }
      return { ...item, showDelete: false };
    });
    this.setData({ taskList: list });

    wx.request({
      url: 'http://192.168.43.10:8080/api/task/group/toggle',
      method: 'POST',
      header: { "Content-Type": "application/json" },
      data: { taskId: taskId, userId: user.id },
      fail: () => {
        this.refreshList();
      }
    });
  },

  // 删除功能（最终版）
  deleteGroupTask(e) {
    const taskId = Number(e.currentTarget.dataset.id);
    const creatorId = e.currentTarget.dataset.creator;
    const userId = app.globalData.userInfo.id;

    if (userId != creatorId) {
      wx.showToast({ title: "集体任务仅创建者可删除", icon: "none" });
    } else {
      wx.request({
        url: 'http://192.168.43.10:8080/api/task/group/delete',
        method: 'POST',
        header: { "Content-Type": "application/json" },
        data: { taskId, userId },
        success: (res) => {
          if (res.data.code === 200) {
            wx.showToast({ title: "删除成功" });
            this.refreshList();
          } else {
            wx.showToast({ title: res.data.msg || "删除失败", icon: "none" });
          }
        }
      });
    }

    const list = this.data.taskList.map(item => ({
      ...item,
      showDelete: false
    }));
    this.setData({ taskList: list });
  },

  joinGroup() {
    let user = app.globalData.userInfo;
    if (!user || !user.id) return;

    let groupCode = this.data.groupCode.trim();
    if (!groupCode) {
      wx.showToast({ title: '请输入小组号', icon: 'none' });
      return;
    }

    wx.request({
      url: 'http://192.168.43.10:8080/api/task/group/join',
      method: 'POST',
      header: { "Content-Type": "application/json" },
      data: { userId: user.id, groupCode },
      success: (res) => {
        if (res.data.code === 200) {
          wx.showToast({ title: '加入成功' });
          this.refreshList();
          this.setData({ groupCode: "" });
        } else {
          wx.showToast({ title: res.data.msg || '失败', icon: 'none' });
        }
      }
    });
  },

  openAddModal() { this.setData({ showAddModal: true }) },
  closeAddModal() { this.setData({ showAddModal: false }) },

  onGroupCodeInput(e) { this.setData({ groupCode: e.detail.value }) },
  onTaskInput(e) { this.setData({ taskTitle: e.detail.value }) },
  changeStartDate(e) { this.setData({ startDate: e.detail.value }) },
  changeEndDate(e) { this.setData({ endDate: e.detail.value }) },

  getToday() {
    let date = new Date();
    let y = date.getFullYear();
    let m = (date.getMonth() + 1).toString().padStart(2, '0');
    let d = date.getDate().toString().padStart(2, '0');
    return `${y}-${m}-${d}`;
  },

  confirmAddTask() {
    let user = app.globalData.userInfo;
    if (!user || !user.id) return;

    let { groupCode, startDate, endDate, taskTitle } = this.data;
    if (!groupCode || !startDate || !endDate || !taskTitle) {
      wx.showToast({ title: '请填写完整', icon: 'none' });
      return;
    }

    wx.request({
      url: 'http://192.168.43.10:8080/api/task/group/add',
      method: 'POST',
      header: { "Content-Type": "application/json" },
      data: {
        userId: user.id,
        groupCode: groupCode,
        title: taskTitle,
        startDate: startDate,
        endDate: endDate
      },
      success: (res) => {
        if (res.data.code === 200) {
          wx.showToast({ title: '发布成功' });
          this.closeAddModal();
          this.refreshList();
        } else {
          wx.showToast({ title: res.data.msg || '发布失败', icon: 'none' })
        }
      }
    });
  }
});