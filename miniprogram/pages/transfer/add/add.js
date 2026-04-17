const { post } = require('../../../utils/request');
const { validateRequired, validateNumber } = require('../../../utils/util');

Page({
  data: { productId: '', fromWarehouseId: '', toWarehouseId: '', quantity: '', remark: '', loading: false },
  onInput(e) { this.setData({ [e.currentTarget.dataset.field]: e.detail.value }); },
  async handleSubmit() {
    const { productId, fromWarehouseId, toWarehouseId, quantity, remark } = this.data;
    if (!validateRequired(productId, '商品ID')) return;
    if (!validateRequired(fromWarehouseId, '调出仓库ID')) return;
    if (!validateRequired(toWarehouseId, '调入仓库ID')) return;
    if (!validateNumber(quantity, '调拨数量')) return;
    if (fromWarehouseId === toWarehouseId) return wx.showToast({ title: '调出和调入仓库不能相同', icon: 'none' });
    this.setData({ loading: true });
    try {
      await post('/transfer', {
        productId: Number(productId), fromWarehouseId: Number(fromWarehouseId),
        toWarehouseId: Number(toWarehouseId), quantity: Number(quantity), remark
      });
      wx.showToast({ title: '创建成功', icon: 'success' });
      setTimeout(() => wx.navigateBack(), 1500);
    } catch (err) { console.error(err); }
    finally { this.setData({ loading: false }); }
  }
});
