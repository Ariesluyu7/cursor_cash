import request from '@/utils/Request'

// 获取全部启用客户
export function fetchAllCustomers(): any {
  return request({
    url: '/sales/customer/fetchAll',
    method: 'get',
  })
}

// 分页查询客户
export function listCustomers(query: any): any {
  return request({
    url: '/sales/customer/fetch',
    method: 'get',
    params: query,
  })
}

// 获取客户详情
export function getCustomer(id: string): any {
  return request({
    url: `/sales/customer/get/${id}`,
    method: 'get',
  })
}

// 新增客户
export function addCustomer(data: any): any {
  return request({
    url: '/sales/customer/save',
    method: 'post',
    data,
  })
}

// 更新客户
export function updateCustomer(data: any): any {
  return request({
    url: '/sales/customer/update',
    method: 'put',
    data,
  })
}

// 删除客户（支持批量）
export function deleteCustomers(data: any): any {
  return request({
    url: '/sales/customer/delete',
    method: 'delete',
    data,
  })
}

