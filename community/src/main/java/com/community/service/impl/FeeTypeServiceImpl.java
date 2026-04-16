package com.community.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.community.entity.FeeType;
import com.community.mapper.FeeTypeMapper;
import com.community.service.IFeeTypeService;
import org.springframework.stereotype.Service;

/**
 * 费用类型Service实现类
 */
@Service
public class FeeTypeServiceImpl extends ServiceImpl<FeeTypeMapper, FeeType> implements IFeeTypeService {
}

