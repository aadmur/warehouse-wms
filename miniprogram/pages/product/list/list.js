const { get } = require('../../../utils/request');
const app = getApp();

Page({
  data: { list: [], loading: false, page: 1, hasMore: true, keyword: '', canOperate: false },
  onShow() {
    this.setData({ canOperate: app.hasPermission(['ADMIN', 'KEEPER']) });
    this.resetAndLoad();
  },
  resetAndLoad() { this.setData({ list: [], page: 1, hasMore: true }); this.loadData(); },
  async loadData() {
    if (this.data.loading || !this.data.hasMore) return;
    this.setData({ loading: true });
    try {
      const res = await get('/product/list', { page: this.data.page, size: 20, keyword: this.data.keyword });
      const newList = this.data.list.concat(res.records || []);
      this.setData({ list: newList, hasMore: newList.length < res.total, page: this.data.page + 1 });
    } catch (err) { console.error(err); }
    finally { this.setData({ loading: false }); }
  },
  onReachBottom() { this.loadData(); },
  onPullDownRefresh() { this.resetAndLoad(); wx.stopPullDownRefresh(); },
  onSearch(e) { this.setData({ keyword: e.detail.value }); },
  doSearch() { this.resetAndLoad(); },
  goAdd() { wx.navigateTo({ url: '/pages/product/add/add' }); },
  goDetail(e) { /* 可扩展商品详情页 */ }
});
