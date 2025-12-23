import request from '@/utils/Request'

// 分页查询发票
export function listInvoices(query: any): any {
  return request({
    url: '/sales/invoice/fetch',
    method: 'get',
    params: query,
  })
}

// 获取发票详情
export function getInvoice(id: string): any {
  return request({
    url: `/sales/invoice/get/${id}`,
    method: 'get',
  })
}

// 新增发票
export function addInvoice(data: any): any {
  return request({
    url: '/sales/invoice/save',
    method: 'post',
    data,
  })
}

// 更新发票
export function updateInvoice(data: any): any {
  return request({
    url: '/sales/invoice/update',
    method: 'put',
    data,
  })
}

// 删除发票（支持批量）
export function deleteInvoices(data: any): any {
  return request({
    url: '/sales/invoice/delete',
    method: 'delete',
    data,
  })
}

