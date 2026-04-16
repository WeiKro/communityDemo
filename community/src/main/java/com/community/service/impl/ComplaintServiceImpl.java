package com.community.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.community.entity.Complaint;
import com.community.mapper.ComplaintMapper;
import com.community.service.IComplaintService;
import org.springframework.stereotype.Service;

/**
 * 投诉Service实现类
 */
@Service
public class ComplaintServiceImpl extends ServiceImpl<ComplaintMapper, Complaint> implements IComplaintService {
}

