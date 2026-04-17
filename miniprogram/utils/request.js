// ============================================================
// 封装网络请求 - 自动携带Token / 自动刷新 / 错误处理
// ============================================================
const app = getApp();

const request = (options) => {
  return new Promise((resolve, reject) => {
    const { url, method = 'GET', data = {}, showLoading = true } = options;

    if (showLoading) {
      wx.showLoading({ title: '加载中...', mask: true });
    }

    wx.request({
      url: `${app.globalData.baseUrl}${url}`,
      method,
      data,
      header: {
        'Content-Type': 'application/json',
        'Authorization': app.globalData.token ? `Bearer ${app.globalData.token}` : ''
      },
      success(res) {
        if (showLoading) wx.hideLoading();

        if (res.statusCode === 200) {
          const body = res.data;
          if (body.code === 200) {
            resolve(body.data);
          } else {
            wx.showToast({ title: body.message || '请求失败', icon: 'none' });
            reject(body);
          }
        } else if (res.statusCode === 401) {
          // Token过期,尝试刷新
          const refreshToken = wx.getStorageSync('refreshToken');
          if (refreshToken) {
            refreshAndRetry(refreshToken, options).then(resolve).catch(() => {
              goToLogin();
              reject(res);
            });
          } else {
            goToLogin();
            reject(res);
          }
        } else if (res.statusCode === 403) {
          wx.showToast({ title: '没有操作权限', icon: 'none' });
          reject(res);
        } else {
          wx.showToast({ title: '服务器错误', icon: 'none' });
          reject(res);
        }
      },
      fail(err) {
        if (showLoading) wx.hideLoading();
        wx.showToast({ title: '网络连接失败', icon: 'none' });
        reject(err);
      }
    });
  });
};

// 刷新Token并重试原请求
const refreshAndRetry = (refreshToken, originalOptions) => {
  return new Promise((resolve, reject) => {
    wx.request({
      url: `${app.globalData.baseUrl}/auth/refresh`,
      method: 'POST',
      data: refreshToken,
      header: { 'Content-Type': 'application/json' },
      success(res) {
        if (res.statusCode === 200 && res.data.code === 200) {
          app.setLoginInfo(res.data.data);
          // 重试原请求
          request(originalOptions).then(resolve).catch(reject);
        } else {
          reject(res);
        }
      },
      fail: reject
    });
  });
};

const goToLogin = () => {
  app.clearLoginInfo();
  wx.reLaunch({ url: '/pages/login/login' });
};

// 便捷方法
const get = (url, data, showLoading) => request({ url, method: 'GET', data, showLoading });
const post = (url, data, showLoading) => request({ url, method: 'POST', data, showLoading });
const put = (url, data, showLoading) => request({ url, method: 'PUT', data, showLoading });
const del = (url, data, showLoading) => request({ url, method: 'DELETE', data, showLoading });

// 文件下载(导出)
const download = (url, fileName) => {
  return new Promise((resolve, reject) => {
    wx.showLoading({ title: '导出中...', mask: true });
    wx.downloadFile({
      url: `${app.globalData.baseUrl}${url}`,
      header: {
        'Authorization': `Bearer ${app.globalData.token}`
      },
      success(res) {
        wx.hideLoading();
        if (res.statusCode === 200) {
          // 保存并打开文件
          const filePath = res.tempFilePath;
          wx.openDocument({
            filePath,
            showMenu: true,
            success() { resolve(filePath); },
            fail(err) {
              wx.showToast({ title: '打开文件失败', icon: 'none' });
              reject(err);
            }
          });
        } else {
          wx.showToast({ title: '导出失败', icon: 'none' });
          reject(res);
        }
      },
      fail(err) {
        wx.hideLoading();
        wx.showToast({ title: '下载失败', icon: 'none' });
        reject(err);
      }
    });
  });
};

// 文件上传(导入)
const upload = (url, filePath) => {
  return new Promise((resolve, reject) => {
    wx.showLoading({ title: '导入中...', mask: true });
    wx.uploadFile({
      url: `${app.globalData.baseUrl}${url}`,
      filePath,
      name: 'file',
      header: {
        'Authorization': `Bearer ${app.globalData.token}`
      },
      success(res) {
        wx.hideLoading();
        const data = JSON.parse(res.data);
        if (data.code === 200) {
          wx.showToast({ title: data.message || '导入成功', icon: 'success' });
          resolve(data);
        } else {
          wx.showToast({ title: data.message || '导入失败', icon: 'none' });
          reject(data);
        }
      },
      fail(err) {
        wx.hideLoading();
        wx.showToast({ title: '上传失败', icon: 'none' });
        reject(err);
      }
    });
  });
};

module.exports = { request, get, post, put, del, download, upload };
