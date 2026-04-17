// ============================================================
// 小程序全局配置
// ============================================================
const BASE_URL = 'https://bare-thats-flavor-slides.trycloudflare.com/api'; // Cloudflare隧道地址

App({
  globalData: {
    baseUrl: BASE_URL,
    userInfo: null,
    token: '',
    role: ''
  },

  onLaunch() {
    // 读取本地缓存的登录信息
    const token = wx.getStorageSync('token');
    const userInfo = wx.getStorageSync('userInfo');
    if (token) {
      this.globalData.token = token;
      this.globalData.userInfo = userInfo;
      this.globalData.role = userInfo ? userInfo.role : '';
    }
  },

  // 保存登录信息
  setLoginInfo(data) {
    this.globalData.token = data.token;
    this.globalData.userInfo = {
      userId: data.userId,
      username: data.username,
      realName: data.realName,
      role: data.role
    };
    this.globalData.role = data.role;
    wx.setStorageSync('token', data.token);
    wx.setStorageSync('refreshToken', data.refreshToken);
    wx.setStorageSync('userInfo', this.globalData.userInfo);
  },

  // 清除登录信息
  clearLoginInfo() {
    this.globalData.token = '';
    this.globalData.userInfo = null;
    this.globalData.role = '';
    wx.removeStorageSync('token');
    wx.removeStorageSync('refreshToken');
    wx.removeStorageSync('userInfo');
  },

  // 检查是否已登录
  isLoggedIn() {
    return !!this.globalData.token;
  },

  // 检查权限
  hasPermission(requiredRoles) {
    return requiredRoles.includes(this.globalData.role);
  }
});
