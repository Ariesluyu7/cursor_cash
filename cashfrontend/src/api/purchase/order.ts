import request from '@/utils/Request'

// 分页查询采购订单
export function listPurchaseOrders(query: any): any {
  return request({
    url: '/purchase/order/fetch',
    method: 'get',
    params: query,
  })
}

// 获取采购订单详情
export function getPurchaseOrder(id: string): any {
  return request({
    url: `/purchase/order/get/${id}`,
    method: 'get',
  })
}

// 新增采购订单
export function addPurchaseOrder(data: any): any {
  return request({
    url: '/purchase/order/save',
    method: 'post',
    data,
  })
}

// 更新采购订单
export function updatePurchaseOrder(data: any): any {
  return request({
    url: '/purchase/order/update',
    method: 'put',
    data,
  })
}

// 删除采购订单（支持批量）
export function deletePurchaseOrders(data: any): any {
  return request({
    url: '/purchase/order/delete',
    method: 'delete',
    data,
  })
}

