package com.community.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.community.entity.Bill;
import com.community.mapper.BillMapper;
import com.community.service.IBillService;
import org.springframework.stereotype.Service;

/**
 * 账单Service实现类
 */
@Service
public class BillServiceImpl extends ServiceImpl<BillMapper, Bill> implements IBillService {
}

