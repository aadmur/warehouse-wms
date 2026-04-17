const { post } = require('../../utils/request');

Page({
  data: {
    username: '', realName: '', phone: '', email: '',
    password: '', confirmPassword: '', loading: false
  },

  onInput(e) {
    const field = e.currentTarget.dataset.field;
    this.setData({ [field]: e.detail.value });
  },

  async handleRegister() {
    const { username, realName, phone, email, password, confirmPassword } = this.data;
    if (!username.trim()) return wx.showToast({ title: '请输入用户名', icon: 'none' });
    if (!realName.trim()) return wx.showToast({ title: '请输入真实姓名', icon: 'none' });
    if (!password) return wx.showToast({ title: '请输入密码', icon: 'none' });
    if (password.length < 6) return wx.showToast({ title: '密码至少6个字符', icon: 'none' });
    if (password !== confirmPassword) return wx.showToast({ title: '两次密码不一致', icon: 'none' });

    this.setData({ loading: true });
    try {
      await post('/auth/register', { username, realName, phone, email, password, confirmPassword });
      wx.showToast({ title: '注册成功', icon: 'success' });
      setTimeout(() => wx.navigateBack(), 1500);
    } catch (err) {
      console.error('注册失败', err);
    } finally {
      this.setData({ loading: false });
    }
  },

  goLogin() { wx.navigateBack(); }
});
