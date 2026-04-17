/**
 * 工具函数库
 */

// 格式化日期
const formatDate = (dateStr) => {
  if (!dateStr) return '';
  const d = new Date(dateStr);
  const year = d.getFullYear();
  const month = String(d.getMonth() + 1).padStart(2, '0');
  const day = String(d.getDate()).padStart(2, '0');
  const hour = String(d.getHours()).padStart(2, '0');
  const min = String(d.getMinutes()).padStart(2, '0');
  return `${year}-${month}-${day} ${hour}:${min}`;
};

// 状态文字映射
const statusText = {
  'PENDING': '待处理',
  'COMPLETED': '已完成',
  'CANCELLED': '已取消',
  'IN_TRANSIT': '运输中',
  'CONFIRMED': '已确认',
  'ADJUSTED': '已调整'
};

const getStatusText = (status) => statusText[status] || status;

// 入库类型映射
const inboundTypeText = {
  'PURCHASE': '采购入库',
  'RETURN': '退货入库',
  'OTHER': '其他入库'
};

// 出库类型映射
const outboundTypeText = {
  'SALE': '销售出库',
  'REQUISITION': '领用出库',
  'OTHER': '其他出库'
};

// 角色文字映射
const roleText = {
  'ADMIN': '管理员',
  'KEEPER': '仓管员',
  'VIEWER': '查看者'
};

const getRoleText = (role) => roleText[role] || role;

// 表单校验
const validateRequired = (value, fieldName) => {
  if (!value || (typeof value === 'string' && !value.trim())) {
    wx.showToast({ title: `${fieldName}不能为空`, icon: 'none' });
    return false;
  }
  return true;
};

const validateNumber = (value, fieldName) => {
  if (isNaN(value) || Number(value) <= 0) {
    wx.showToast({ title: `${fieldName}必须为正数`, icon: 'none' });
    return false;
  }
  return true;
};

module.exports = {
  formatDate,
  getStatusText,
  getRoleText,
  inboundTypeText,
  outboundTypeText,
  validateRequired,
  validateNumber
};
