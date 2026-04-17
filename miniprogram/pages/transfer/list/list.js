const { get, put } = require('../../../utils/request');
const app = getApp();

Page({
  data: { list: [], loading: false, page: 1, hasMore: true, canOperate: false },
  onShow() {
    this.setData({ canOperate: app.hasPermission(['ADMIN', 'KEEPER']) });
    this.resetAndLoad();
  },
  resetAndLoad() { this.setData({ list: [], page: 1, hasMore: true }); this.loadData(); },
  async loadData() {
    if (this.data.loading || !this.data.hasMore) return;
    this.setData({ loading: true });
    try {
      const res = await get('/transfer/list', { page: this.data.page, size: 20 });
      const newList = this.data.list.concat(res.records || []);
      this.setData({ list: newList, hasMore: newList.length < res.total, page: this.data.page + 1 });
    } catch (err) { console.error(err); }
    finally { this.setData({ loading: false }); }
  },
  onReachBottom() { this.loadData(); },
  onPullDownRefresh() { this.resetAndLoad(); wx.stopPullDownRefresh(); },
  goAdd() { wx.navigateTo({ url: '/pages/transfer/add/add' }); },
  async confirmOrder(e) {
    const r = await wx.showModal({ title: '确认', content: '确认调拨完成？将更新两个仓库的库存' });
    if (r.confirm) { await put(`/transfer/${e.currentTarget.dataset.id}/confirm`); wx.showToast({ title: '调拨完成', icon: 'success' }); this.resetAndLoad(); }
  },
  async cancelOrder(e) {
    const r = await wx.showModal({ title: '确认', content: '确定取消？' });
    if (r.confirm) { await put(`/transfer/${e.currentTarget.dataset.id}/cancel`); wx.showToast({ title: '已取消', icon: 'success' }); this.resetAndLoad(); }
  }
});
