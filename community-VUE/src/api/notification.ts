import request from './request'

/**
 * 通知API
 */

// 获取通知列表
export const getNotificationList = (params: any) => {
  return request.get('/notification/list', { params })
}

// 获取未读通知数量
export const getUnreadCount = () => {
  return request.get('/notification/unread-count')
}

// 标记通知为已读
export const markAsRead = (id: number) => {
  return request.put(`/notification/mark-read/${id}`)
}

// 标记所有通知为已读
export const markAllAsRead = () => {
  return request.put('/notification/mark-all-read')
}

// 删除通知
export const deleteNotification = (id: number) => {
  return request.delete(`/notification/delete/${id}`)
}

// 管理员-发送通知给指定用户
export const sendToUser = (data: any) => {
  return request.post('/notification/admin/send-to-user', data)
}

// 管理员-群发通知给所有业主
export const sendToAll = (data: any) => {
  return request.post('/notification/admin/send-to-all', data)
}

// 管理员-获取所有业主列表
export const getOwnerList = () => {
  return request.get('/notification/admin/owner-list')
}

