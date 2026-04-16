package com.community.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.community.entity.House;
import com.community.mapper.HouseMapper;
import com.community.service.IHouseService;
import org.springframework.stereotype.Service;

/**
 * 房屋服务实现类
 */
@Service
public class HouseServiceImpl extends ServiceImpl<HouseMapper, House> implements IHouseService {
}

