package com.community.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.community.entity.Notification;

/**
 * 通知服务接口
 */
public interface INotificationService extends IService<Notification> {

    /**
     * 发送通知给指定用户
     */
    void sendToUser(Long userId, String type, String title, String content, Long relatedId);

    /**
     * 获取用户未读通知数量
     */
    long getUnreadCount(Long userId);

    /**
     * 标记通知为已读
     */
    boolean markAsRead(Long notificationId, Long userId);

    /**
     * 标记所有通知为已读
     */
    boolean markAllAsRead(Long userId);
}

