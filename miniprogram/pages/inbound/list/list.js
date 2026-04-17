const { get, put } = require('../../../utils/request');
const app = getApp();

Page({
  data: {
    list: [],
    loading: false,
    page: 1,
    hasMore: true,
    canOperate: false,
    statusIndex: 0,
    statusOptions: [
      { label: '全部', value: '' },
      { label: '待处理', value: 'PENDING' },
      { label: '已完成', value: 'COMPLETED' },
      { label: '已取消', value: 'CANCELLED' }
    ]
  },

  onShow() {
    this.setData({ canOperate: app.hasPermission(['ADMIN', 'KEEPER']) });
    this.resetAndLoad();
  },

  resetAndLoad() {
    this.setData({ list: [], page: 1, hasMore: true });
    this.loadData();
  },

  async loadData() {
    if (this.data.loading || !this.data.hasMore) return;
    this.setData({ loading: true });
    try {
      const status = this.data.statusOptions[this.data.statusIndex].value;
      const res = await get('/inbound/list', { page: this.data.page, size: 20, status });
      const newList = this.data.list.concat(res.records || []);
      this.setData({
        list: newList,
        hasMore: newList.length < res.total,
        page: this.data.page + 1
      });
    } catch (err) { console.error(err); }
    finally { this.setData({ loading: false }); }
  },

  onReachBottom() { this.loadData(); },
  onPullDownRefresh() { this.resetAndLoad(); wx.stopPullDownRefresh(); },

  onStatusChange(e) {
    this.setData({ statusIndex: e.detail.value });
    this.resetAndLoad();
  },

  goAdd() { wx.navigateTo({ url: '/pages/inbound/add/add' }); },

  async confirmOrder(e) {
    const id = e.currentTarget.dataset.id;
    const res = await wx.showModal({ title: '确认', content: '确认入库将增加库存,是否继续？' });
    if (res.confirm) {
      await put(`/inbound/${id}/confirm`);
      wx.showToast({ title: '入库成功', icon: 'success' });
      this.resetAndLoad();
    }
  },

  async cancelOrder(e) {
    const id = e.currentTarget.dataset.id;
    const res = await wx.showModal({ title: '确认', content: '确定要取消这条入库单吗？' });
    if (res.confirm) {
      await put(`/inbound/${id}/cancel`);
      wx.showToast({ title: '已取消', icon: 'success' });
      this.resetAndLoad();
    }
  }
});
