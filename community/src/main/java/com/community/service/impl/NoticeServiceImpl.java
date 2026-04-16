package com.community.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.community.entity.Notice;
import com.community.mapper.NoticeMapper;
import com.community.service.INoticeService;
import org.springframework.stereotype.Service;

/**
 * 公告Service实现类
 */
@Service
public class NoticeServiceImpl extends ServiceImpl<NoticeMapper, Notice> implements INoticeService {
}

