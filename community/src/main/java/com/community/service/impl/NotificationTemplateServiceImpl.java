package com.community.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.community.entity.NotificationTemplate;
import com.community.mapper.NotificationTemplateMapper;
import com.community.service.INotificationTemplateService;
import org.springframework.stereotype.Service;

/**
 * 通知模板服务实现类
 */
@Service
public class NotificationTemplateServiceImpl extends ServiceImpl<NotificationTemplateMapper, NotificationTemplate> implements INotificationTemplateService {
}

