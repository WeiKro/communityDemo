package com.community.websocket;

import cn.hutool.json.JSONObject;
import com.community.utils.JwtUtil;
import jakarta.websocket.*;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * WebSocket服务端
 * 端点地址：ws://localhost:8080/ws/notification/{token}
 */
@Slf4j
@Component
@ServerEndpoint("/ws/notification/{token}")
public class WebSocketServer {

    /**
     * 在线连接数
     */
    private static final AtomicInteger onlineCount = new AtomicInteger(0);

    /**
     * 存储所有在线客户端
     * key: userId, value: Session
     */
    private static final ConcurrentHashMap<Long, Session> sessionMap = new ConcurrentHashMap<>();

    /**
     * 当前会话的用户ID
     */
    private Long userId;

    /**
     * 连接建立成功调用的方法
     */
    @OnOpen
    public void onOpen(Session session, @PathParam("token") String token) {
        try {
            // 验证token并获取用户ID
            Long uid = JwtUtil.getUserId(token);
            if (uid == null) {
                log.warn("WebSocket连接失败：token无效");
                session.close();
                return;
            }

            this.userId = uid;

            // 如果该用户已有连接，先关闭旧连接
            if (sessionMap.containsKey(userId)) {
                Session oldSession = sessionMap.get(userId);
                try {
                    oldSession.close();
                } catch (Exception e) {
                    log.error("关闭旧连接失败", e);
                }
            }

            // 保存新连接
            sessionMap.put(userId, session);
            onlineCount.incrementAndGet();

            log.info("用户{}连接成功，当前在线人数：{}", userId, onlineCount.get());

        } catch (Exception e) {
            log.error("WebSocket连接异常", e);
            try {
                session.close();
            } catch (IOException ex) {
                log.error("关闭连接失败", ex);
            }
        }
    }

    /**
     * 连接关闭调用的方法
     */
    @OnClose
    public void onClose() {
        if (userId != null) {
            sessionMap.remove(userId);
            onlineCount.decrementAndGet();
            log.info("用户{}断开连接，当前在线人数：{}", userId, onlineCount.get());
        }
    }

    /**
     * 收到客户端消息后调用的方法
     */
    @OnMessage
    public void onMessage(String message, Session session) {
        // 心跳检测，不记录日志
        if ("ping".equals(message)) {
            sendMessage(session, "pong");
            return;
        }
        
        // 其他消息记录日志
        log.info("收到用户{}的消息：{}", userId, message);
    }

    /**
     * 发生错误时调用
     */
    @OnError
    public void onError(Session session, Throwable error) {
        log.error("WebSocket发生错误，用户ID：{}", userId, error);
    }

    /**
     * 发送消息给指定用户
     */
    public static void sendToUser(Long userId, String message) {
        Session session = sessionMap.get(userId);
        if (session != null && session.isOpen()) {
            sendMessage(session, message);
        } else {
            log.warn("用户{}不在线，无法推送消息", userId);
        }
    }

    /**
     * 发送通知给指定用户
     */
    public static void sendNotification(Long userId, String type, String title, String content, Long relatedId) {
        String message = createMessage(type, title, content, relatedId);
        sendToUser(userId, message);
    }

    /**
     * 群发消息给所有在线用户
     */
    public static void sendToAll(String message) {
        sessionMap.forEach((userId, session) -> {
            if (session.isOpen()) {
                sendMessage(session, message);
            }
        });
        log.info("群发消息给{}个在线用户", sessionMap.size());
    }

    /**
     * 发送消息的实际方法
     */
    private static void sendMessage(Session session, String message) {
        try {
            session.getBasicRemote().sendText(message);
        } catch (IOException e) {
            log.error("发送消息失败", e);
        }
    }

    /**
     * 创建消息JSON字符串
     */
    private static String createMessage(String type, String title, String content, Long relatedId) {
        JSONObject json = new JSONObject();
        json.set("type", type);
        json.set("title", title);
        json.set("content", content);
        json.set("relatedId", relatedId);
        json.set("sendTime", System.currentTimeMillis());
        return json.toString();
    }

    /**
     * 获取当前在线人数
     */
    public static int getOnlineCount() {
        return onlineCount.get();
    }

    /**
     * 判断用户是否在线
     */
    public static boolean isOnline(Long userId) {
        return sessionMap.containsKey(userId) && sessionMap.get(userId).isOpen();
    }
}

