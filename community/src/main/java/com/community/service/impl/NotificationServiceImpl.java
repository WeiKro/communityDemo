package com.community.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.community.entity.Notification;
import com.community.mapper.NotificationMapper;
import com.community.service.INotificationService;
import com.community.websocket.WebSocketServer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 通知服务实现类
 */
@Slf4j
@Service
public class NotificationServiceImpl extends ServiceImpl<NotificationMapper, Notification> implements INotificationService {

    @Override
    public void sendToUser(Long userId, String type, String title, String content, Long relatedId) {
        // 保存通知到数据库
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setType(type);
        notification.setTitle(title);
        notification.setContent(content);
        notification.setRelatedId(relatedId);
        notification.setIsRead(0);
        notification.setSendTime(LocalDateTime.now());
        
        boolean saved = this.save(notification);
        
        if (saved) {
            log.info("保存通知成功：用户ID={}, 类型={}, 标题={}", userId, type, title);
            
            // 如果用户在线，通过WebSocket推送
            if (WebSocketServer.isOnline(userId)) {
                WebSocketServer.sendNotification(userId, type, title, content, relatedId);
                log.info("WebSocket推送通知成功：用户ID={}", userId);
            } else {
                log.info("用户{}不在线，通知已保存到数据库", userId);
            }
        } else {
            log.error("保存通知失败：用户ID={}, 类型={}, 标题={}", userId, type, title);
        }
    }

    @Override
    public long getUnreadCount(Long userId) {
        QueryWrapper<Notification> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        queryWrapper.eq("is_read", 0);
        return this.count(queryWrapper);
    }

    @Override
    public boolean markAsRead(Long notificationId, Long userId) {
        UpdateWrapper<Notification> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id", notificationId);
        updateWrapper.eq("user_id", userId);
        updateWrapper.set("is_read", 1);
        updateWrapper.set("read_time", LocalDateTime.now());
        
        return this.update(updateWrapper);
    }

    @Override
    public boolean markAllAsRead(Long userId) {
            // 先检查是否有未读通知
        QueryWrapper<Notification> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        queryWrapper.eq("is_read", 0);
        long unreadCount = this.count(queryWrapper);
        
        // 如果没有未读通知，直接返回成功
        if (unreadCount == 0) {
            log.info("用户{}没有未读通知，无需标记", userId);
            return true;
        }
        
        // 批量更新未读通知
        UpdateWrapper<Notification> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("user_id", userId);
        updateWrapper.eq("is_read", 0);
        updateWrapper.set("is_read", 1);
        updateWrapper.set("read_time", LocalDateTime.now());
        
        boolean result = this.update(updateWrapper);
        if (result) {
            log.info("用户{}标记全部已读成功，共{}条", userId, unreadCount);
        } else {
            log.error("用户{}标记全部已读失败", userId);
        }
        return result;
    }
}

