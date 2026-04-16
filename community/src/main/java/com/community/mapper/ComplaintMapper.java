package com.community.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.community.entity.Complaint;
import org.apache.ibatis.annotations.Mapper;

/**
 * 投诉Mapper接口
 */
@Mapper
public interface ComplaintMapper extends BaseMapper<Complaint> {
}

