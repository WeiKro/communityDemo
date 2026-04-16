/**
 * 简单的日期格式化工具
 */

/**
 * 格式化日期时间
 */
export function formatDateTime(date: any): string {
  if (!date) return ''
  
  try {
    // 直接使用Date构造函数，它能处理大多数格式
    const d = new Date(date)
    
    // 检查日期是否有效
    if (isNaN(d.getTime())) {
      return String(date) // 如果无法解析，返回原始值
    }
    
    const year = d.getFullYear()
    const month = String(d.getMonth() + 1).padStart(2, '0')
    const day = String(d.getDate()).padStart(2, '0')
    const hours = String(d.getHours()).padStart(2, '0')
    const minutes = String(d.getMinutes()).padStart(2, '0')
    const seconds = String(d.getSeconds()).padStart(2, '0')
    
    return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
  } catch (error) {
    console.error('日期格式化失败:', date, error)
    return String(date)
  }
}

/**
 * 格式化日期（不含时间）
 */
export function formatDate(date: any): string {
  if (!date) return ''
  
  try {
    const d = new Date(date)
    if (isNaN(d.getTime())) {
      return String(date)
    }
    
    const year = d.getFullYear()
    const month = String(d.getMonth() + 1).padStart(2, '0')
    const day = String(d.getDate()).padStart(2, '0')
    
    return `${year}-${month}-${day}`
  } catch (error) {
    console.error('日期格式化失败:', date, error)
    return String(date)
  }
}

