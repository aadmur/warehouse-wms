const { post } = require('../../../utils/request');
const { validateRequired } = require('../../../utils/util');

Page({
  data: { productId: '', warehouseId: '', actualQty: '', remark: '', loading: false },
  onInput(e) { this.setData({ [e.currentTarget.dataset.field]: e.detail.value }); },
  async handleSubmit() {
    const { productId, warehouseId, actualQty, remark } = this.data;
    if (!validateRequired(productId, '商品ID')) return;
    if (!validateRequired(warehouseId, '仓库ID')) return;
    if (!validateRequired(actualQty, '实盘数量')) return;
    this.setData({ loading: true });
    try {
      await post('/inventory', {
        productId: Number(productId), warehouseId: Number(warehouseId),
        actualQty: Number(actualQty), remark
      });
      wx.showToast({ title: '盘点提交成功', icon: 'success' });
      setTimeout(() => wx.navigateBack(), 1500);
    } catch (err) { console.error(err); }
    finally { this.setData({ loading: false }); }
  }
});
