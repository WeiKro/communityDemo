package com.community.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.community.entity.Building;
import com.community.mapper.BuildingMapper;
import com.community.service.IBuildingService;
import org.springframework.stereotype.Service;

/**
 * 楼栋服务实现类
 */
@Service
public class BuildingServiceImpl extends ServiceImpl<BuildingMapper, Building> implements IBuildingService {
}

