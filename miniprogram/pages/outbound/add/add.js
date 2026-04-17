const { post } = require('../../../utils/request');
const { validateRequired, validateNumber } = require('../../../utils/util');

Page({
  data: {
    productId: '', warehouseId: '', quantity: '', receiver: '', department: '', remark: '', loading: false,
    typeIndex: 0,
    typeOptions: [
      { label: '领用出库', value: 'REQUISITION' },
      { label: '销售出库', value: 'SALE' },
      { label: '其他出库', value: 'OTHER' }
    ]
  },
  onInput(e) { this.setData({ [e.currentTarget.dataset.field]: e.detail.value }); },
  onTypeChange(e) { this.setData({ typeIndex: e.detail.value }); },
  async handleSubmit() {
    const { productId, warehouseId, quantity, receiver, department, remark, typeIndex, typeOptions } = this.data;
    if (!validateRequired(productId, '商品ID')) return;
    if (!validateRequired(warehouseId, '仓库ID')) return;
    if (!validateNumber(quantity, '出库数量')) return;
    this.setData({ loading: true });
    try {
      await post('/outbound', {
        productId: Number(productId), warehouseId: Number(warehouseId),
        quantity: Number(quantity), type: typeOptions[typeIndex].value,
        receiver, department, remark
      });
      wx.showToast({ title: '创建成功', icon: 'success' });
      setTimeout(() => wx.navigateBack(), 1500);
    } catch (err) { console.error(err); }
    finally { this.setData({ loading: false }); }
  }
});
