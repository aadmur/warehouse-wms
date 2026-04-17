const { post } = require('../../../utils/request');
const { validateRequired, validateNumber } = require('../../../utils/util');

Page({
  data: {
    productId: '', warehouseId: '', quantity: '', unitPrice: '',
    supplier: '', remark: '', loading: false,
    typeIndex: 0,
    typeOptions: [
      { label: '采购入库', value: 'PURCHASE' },
      { label: '退货入库', value: 'RETURN' },
      { label: '其他入库', value: 'OTHER' }
    ]
  },

  onInput(e) {
    this.setData({ [e.currentTarget.dataset.field]: e.detail.value });
  },

  onTypeChange(e) {
    this.setData({ typeIndex: e.detail.value });
  },

  async handleSubmit() {
    const { productId, warehouseId, quantity, unitPrice, supplier, remark, typeIndex, typeOptions } = this.data;
    if (!validateRequired(productId, '商品ID')) return;
    if (!validateRequired(warehouseId, '仓库ID')) return;
    if (!validateNumber(quantity, '入库数量')) return;

    this.setData({ loading: true });
    try {
      const body = {
        productId: Number(productId),
        warehouseId: Number(warehouseId),
        quantity: Number(quantity),
        type: typeOptions[typeIndex].value,
        supplier, remark
      };
      if (unitPrice) body.unitPrice = Number(unitPrice);
      await post('/inbound', body);
      wx.showToast({ title: '创建成功', icon: 'success' });
      setTimeout(() => wx.navigateBack(), 1500);
    } catch (err) { console.error(err); }
    finally { this.setData({ loading: false }); }
  }
});
