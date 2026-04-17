const { download, upload } = require('../../utils/request');
const app = getApp();

Page({
  data: { canOperate: false },
  onShow() {
    this.setData({ canOperate: app.hasPermission(['ADMIN', 'KEEPER']) });
  },

  exportAction(e) {
    const typeMap = {
      'products-excel': '/data/export/products/excel',
      'products-csv': '/data/export/products/csv',
      'inbound-excel': '/data/export/inbound/excel',
      'stock-excel': '/data/export/stock/excel',
      'stock-pdf': '/data/export/stock/pdf'
    };
    const type = e.currentTarget.dataset.type;
    const url = typeMap[type];
    if (url) {
      download(url, type);
    }
  },

  importProducts() {
    wx.chooseMessageFile({
      count: 1,
      type: 'file',
      extension: ['xlsx', 'xls'],
      success(res) {
        const filePath = res.tempFiles[0].path;
        upload('/data/import/products', filePath);
      }
    });
  }
});
