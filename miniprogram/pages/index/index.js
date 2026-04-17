const { get } = require('../../utils/request');
const { getRoleText } = require('../../utils/util');
const app = getApp();

Page({
  data: {
    userInfo: null,
    roleText: '',
    today: '',
    summary: {},
    canOperate: false
  },

  onShow() {
    if (!app.isLoggedIn()) {
      return wx.reLaunch({ url: '/pages/login/login' });
    }
    const userInfo = app.globalData.userInfo;
    const now = new Date();
    const today = `${now.getFullYear()}年${now.getMonth()+1}月${now.getDate()}日`;
    this.setData({
      userInfo,
      roleText: getRoleText(userInfo.role),
      today,
      canOperate: app.hasPermission(['ADMIN', 'KEEPER'])
    });
    this.loadSummary();
  },

  async loadSummary() {
    try {
      const data = await get('/dashboard/summary', {}, false);
      this.setData({ summary: data });
    } catch (err) {
      console.error('加载统计失败', err);
    }
  },

  goPage(e) {
    wx.navigateTo({ url: e.currentTarget.dataset.url });
  },

  goTabPage(e) {
    wx.switchTab({ url: e.currentTarget.dataset.url });
  }
});
