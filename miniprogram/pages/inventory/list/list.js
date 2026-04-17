const { get, put } = require('../../../utils/request');
const app = getApp();

Page({
  data: {
    list: [], loading: false, page: 1, hasMore: true, canOperate: false, statusIndex: 0,
    statusOptions: [
      { label: '全部', value: '' }, { label: '待处理', value: 'PENDING' },
      { label: '已确认', value: 'CONFIRMED' }, { label: '已调整', value: 'ADJUSTED' }
    ]
  },
  onShow() {
    this.setData({ canOperate: app.hasPermission(['ADMIN', 'KEEPER']) });
    this.resetAndLoad();
  },
  resetAndLoad() { this.setData({ list: [], page: 1, hasMore: true }); this.loadData(); },
  async loadData() {
    if (this.data.loading || !this.data.hasMore) return;
    this.setData({ loading: true });
    try {
      const status = this.data.statusOptions[this.data.statusIndex].value;
      const res = await get('/inventory/list', { page: this.data.page, size: 20, status });
      const newList = this.data.list.concat(res.records || []);
      this.setData({ list: newList, hasMore: newList.length < res.total, page: this.data.page + 1 });
    } catch (err) { console.error(err); }
    finally { this.setData({ loading: false }); }
  },
  onReachBottom() { this.loadData(); },
  onPullDownRefresh() { this.resetAndLoad(); wx.stopPullDownRefresh(); },
  onStatusChange(e) { this.setData({ statusIndex: e.detail.value }); this.resetAndLoad(); },
  goCheck() { wx.navigateTo({ url: '/pages/inventory/check/check' }); },
  async confirmOnly(e) {
    const r = await wx.showModal({ title: '确认', content: '仅确认盘点结果,不调整库存？' });
    if (r.confirm) { await put(`/inventory/${e.currentTarget.dataset.id}/confirm`); wx.showToast({ title: '已确认', icon: 'success' }); this.resetAndLoad(); }
  },
  async confirmAdjust(e) {
    const r = await wx.showModal({ title: '确认', content: '确认并将库存调整为实盘数量？此操作不可撤销！' });
    if (r.confirm) { await put(`/inventory/${e.currentTarget.dataset.id}/adjust`); wx.showToast({ title: '已调整', icon: 'success' }); this.resetAndLoad(); }
  }
});
