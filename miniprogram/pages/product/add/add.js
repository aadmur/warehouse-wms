const { post } = require('../../../utils/request');
const { validateRequired } = require('../../../utils/util');

Page({
  data: { code: '', name: '', category: '', brand: '', spec: '', unit: '', price: '', minStock: '', barcode: '', loading: false },
  onInput(e) { this.setData({ [e.currentTarget.dataset.field]: e.detail.value }); },
  async handleSubmit() {
    const { code, name, category, brand, spec, unit, price, minStock, barcode } = this.data;
    if (!validateRequired(code, '商品编码')) return;
    if (!validateRequired(name, '商品名称')) return;
    this.setData({ loading: true });
    try {
      const body = { code, name, category, brand, spec, unit: unit || '个', barcode };
      if (price) body.price = Number(price);
      if (minStock) body.minStock = Number(minStock);
      await post('/product', body);
      wx.showToast({ title: '保存成功', icon: 'success' });
      setTimeout(() => wx.navigateBack(), 1500);
    } catch (err) { console.error(err); }
    finally { this.setData({ loading: false }); }
  }
});
