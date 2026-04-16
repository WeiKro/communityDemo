import request from './request'

/**
 * 通知模板API
 */

// 获取所有启用的模板
export const getTemplateList = (params?: any) => {
  return request.get('/notification-template/list', { params })
}

// 管理员-获取所有模板（包括禁用的）
export const getAdminTemplateList = () => {
  return request.get('/notification-template/admin/list')
}

// 管理员-新增模板
export const addTemplate = (data: any) => {
  return request.post('/notification-template/admin/add', data)
}

// 管理员-修改模板
export const updateTemplate = (data: any) => {
  return request.put('/notification-template/admin/update', data)
}

// 管理员-删除模板
export const deleteTemplate = (id: number) => {
  return request.delete(`/notification-template/admin/delete/${id}`)
}

// 管理员-启用/禁用模板
export const toggleTemplateActive = (id: number) => {
  return request.put(`/notification-template/admin/toggle-active/${id}`)
}

