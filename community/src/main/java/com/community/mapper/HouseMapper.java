package com.community.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.community.entity.House;
import org.apache.ibatis.annotations.Mapper;

/**
 * 房屋Mapper接口
 */
@Mapper
public interface HouseMapper extends BaseMapper<House> {
}

