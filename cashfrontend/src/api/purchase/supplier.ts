import request from '@/utils/Request'

// 获取全部启用供应商（下拉用）
export function fetchAllSuppliers(): any {
  return request({
    url: '/purchase/supplier/fetchAll',
    method: 'get',
  })
}

// 分页查询供应商
export function listSuppliers(query: any): any {
  return request({
    url: '/purchase/supplier/fetch',
    method: 'get',
    params: query,
  })
}

// 获取供应商详情
export function getSupplier(id: string): any {
  return request({
    url: `/purchase/supplier/get/${id}`,
    method: 'get',
  })
}

// 新增供应商
export function addSupplier(data: any): any {
  return request({
    url: '/purchase/supplier/save',
    method: 'post',
    data,
  })
}

// 更新供应商
export function updateSupplier(data: any): any {
  return request({
    url: '/purchase/supplier/update',
    method: 'put',
    data,
  })
}

// 删除供应商（支持批量）
export function deleteSuppliers(data: any): any {
  return request({
    url: '/purchase/supplier/delete',
    method: 'delete',
    data,
  })
}

