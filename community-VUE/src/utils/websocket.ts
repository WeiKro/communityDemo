/**
 * WebSocket客户端工具类
 */

// 通知消息类型
export interface NotificationMessage {
  type: string
  title: string
  content: string
  relatedId?: number
  sendTime: number
}

// 消息回调函数类型
type MessageCallback = (message: NotificationMessage) => void

class WebSocketClient {
  private ws: WebSocket | null = null
  private url: string = ''
  private token: string = ''
  private reconnectTimer: number | null = null
  private heartbeatTimer: number | null = null
  private reconnectAttempts: number = 0
  private maxReconnectAttempts: number = 5
  private reconnectDelay: number = 3000
  private messageCallbacks: MessageCallback[] = []
  private isManualClose: boolean = false

  /**
   * 连接WebSocket
   */
  connect(token: string) {
    if (!token) {
      console.error('WebSocket连接失败：token不能为空')
      return
    }

    // 如果已经连接或正在连接，不重复创建
    if (this.ws && (this.ws.readyState === WebSocket.OPEN || this.ws.readyState === WebSocket.CONNECTING)) {
      console.log('WebSocket已连接或正在连接，跳过重复连接')
      return
    }

    this.token = token
    this.isManualClose = false

    // 开发环境和生产环境的WebSocket地址
    const wsProtocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:'
    const wsHost = import.meta.env.DEV ? 'localhost:8080' : window.location.host
    this.url = `${wsProtocol}//${wsHost}/api/ws/notification/${token}`

    try {
      this.ws = new WebSocket(this.url)

      this.ws.onopen = () => {
        console.log('✅ WebSocket连接成功')
        this.reconnectAttempts = 0
        this.startHeartbeat()
      }

      this.ws.onmessage = (event) => {
        try {
          // 心跳响应不记录日志
          if (event.data === 'pong') {
            return
          }
          
          const message: NotificationMessage = JSON.parse(event.data)
          console.log('📩 收到WebSocket消息：', message)
          
          // 触发所有回调函数
          this.messageCallbacks.forEach(callback => {
            callback(message)
          })
        } catch (error) {
          console.error('❌ 解析WebSocket消息失败：', error)
        }
      }

      this.ws.onerror = (error) => {
        console.error('❌ WebSocket错误：', error)
      }

      this.ws.onclose = (event) => {
        console.log('🔌 WebSocket连接关闭，code:', event.code, 'reason:', event.reason)
        this.stopHeartbeat()
        this.ws = null
        
        // 如果不是主动关闭，尝试重连
        if (!this.isManualClose && this.reconnectAttempts < this.maxReconnectAttempts) {
          this.reconnect()
        }
      }
    } catch (error) {
      console.error('创建WebSocket连接失败：', error)
    }
  }

  /**
   * 重连
   */
  private reconnect() {
    if (this.reconnectTimer) {
      return
    }

    this.reconnectAttempts++
    console.log(`WebSocket重连中... (${this.reconnectAttempts}/${this.maxReconnectAttempts})`)

    this.reconnectTimer = window.setTimeout(() => {
      this.reconnectTimer = null
      this.connect(this.token)
    }, this.reconnectDelay)
  }

  /**
   * 启动心跳检测
   */
  private startHeartbeat() {
    // 清除旧的心跳定时器
    this.stopHeartbeat()
    
    this.heartbeatTimer = window.setInterval(() => {
      if (this.ws && this.ws.readyState === WebSocket.OPEN) {
        this.ws.send('ping')
      }
    }, 30000) // 每30秒发送一次心跳
  }

  /**
   * 停止心跳检测
   */
  private stopHeartbeat() {
    if (this.heartbeatTimer) {
      clearInterval(this.heartbeatTimer)
      this.heartbeatTimer = null
    }
  }

  /**
   * 发送消息
   */
  send(message: string) {
    if (this.ws && this.ws.readyState === WebSocket.OPEN) {
      this.ws.send(message)
    } else {
      console.warn('WebSocket未连接，无法发送消息')
    }
  }

  /**
   * 断开连接
   */
  disconnect() {
    this.isManualClose = true
    this.stopHeartbeat()
    
    if (this.reconnectTimer) {
      clearTimeout(this.reconnectTimer)
      this.reconnectTimer = null
    }

    if (this.ws) {
      this.ws.close()
      this.ws = null
    }
    
    console.log('WebSocket已主动断开')
  }

  /**
   * 添加消息监听回调
   */
  onMessage(callback: MessageCallback) {
    this.messageCallbacks.push(callback)
  }

  /**
   * 移除消息监听回调
   */
  offMessage(callback: MessageCallback) {
    const index = this.messageCallbacks.indexOf(callback)
    if (index > -1) {
      this.messageCallbacks.splice(index, 1)
    }
  }

  /**
   * 获取连接状态
   */
  isConnected(): boolean {
    return this.ws !== null && this.ws.readyState === WebSocket.OPEN
  }
}

// 导出单例
export const wsClient = new WebSocketClient()

