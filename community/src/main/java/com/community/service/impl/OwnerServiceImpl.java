package com.community.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.community.entity.Owner;
import com.community.mapper.OwnerMapper;
import com.community.service.IOwnerService;
import org.springframework.stereotype.Service;

/**
 * 业主Service实现类
 */
@Service
public class OwnerServiceImpl extends ServiceImpl<OwnerMapper, Owner> implements IOwnerService {
}

