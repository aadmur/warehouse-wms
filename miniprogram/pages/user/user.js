const { put } = require('../../utils/request');
const { getRoleText } = require('../../utils/util');
const app = getApp();

Page({
  data: { userInfo: null, roleText: '', isAdmin: false },

  onShow() {
    if (!app.isLoggedIn()) return wx.reLaunch({ url: '/pages/login/login' });
    const userInfo = app.globalData.userInfo;
    this.setData({
      userInfo,
      roleText: getRoleText(userInfo.role),
      isAdmin: userInfo.role === 'ADMIN'
    });
  },

  goPage(e) { wx.navigateTo({ url: e.currentTarget.dataset.url }); },

  goUserManage() {
    // 用户管理页可后续扩展,此处用简单对话框替代
    wx.showToast({ title: '请在Web管理端操作', icon: 'none' });
  },

  changePassword() {
    let oldPwd = '', newPwd = '';
    wx.showModal({
      title: '修改密码',
      editable: true,
      placeholderText: '请输入原密码',
      success: (res) => {
        if (!res.confirm || !res.content) return;
        oldPwd = res.content;
        wx.showModal({
          title: '新密码',
          editable: true,
          placeholderText: '请输入新密码(至少6位)',
          success: async (res2) => {
            if (!res2.confirm || !res2.content) return;
            newPwd = res2.content;
            if (newPwd.length < 6) return wx.showToast({ title: '密码至少6位', icon: 'none' });
            try {
              await put('/auth/password', null, true);
              // 由于PUT需要query参数,直接用request
              const { request } = require('../../utils/request');
              await request({ url: `/auth/password?oldPassword=${encodeURIComponent(oldPwd)}&newPassword=${encodeURIComponent(newPwd)}`, method: 'PUT' });
              wx.showToast({ title: '修改成功', icon: 'success' });
            } catch (err) { console.error(err); }
          }
        });
      }
    });
  },

  handleLogout() {
    wx.showModal({
      title: '确认',
      content: '确定要退出登录吗？',
      success: (res) => {
        if (res.confirm) {
          app.clearLoginInfo();
          wx.reLaunch({ url: '/pages/login/login' });
        }
      }
    });
  }
});
