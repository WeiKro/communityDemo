import request from './request'

/**
 * 仪表盘API
 */

// 管理员端 - 获取统计数据
export const getDashboardStats = () => {
  return request.get('/dashboard/stats')
}

// 管理员端 - 获取最近的投诉
export const getRecentComplaints = () => {
  return request.get('/dashboard/recent-complaints')
}

// 管理员端 - 获取最近的公告
export const getRecentNotices = () => {
  return request.get('/dashboard/recent-notices')
}

// 管理员端 - 获取投诉状态统计
export const getComplaintStats = () => {
  return request.get('/dashboard/complaint-stats')
}

// 业主端 - 获取统计数据
export const getOwnerDashboardStats = () => {
  return request.get('/dashboard/owner-stats')
}

