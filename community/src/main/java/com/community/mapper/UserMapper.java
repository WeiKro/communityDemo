package com.community.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.community.entity.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户Mapper接口
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
    
    /**
     * BaseMapper已经提供了基础的CRUD方法：
     * - insert(T entity)              插入一条记录
     * - deleteById(Serializable id)   根据ID删除
     * - updateById(T entity)          根据ID更新
     * - selectById(Serializable id)   根据ID查询
     * - selectList(Wrapper<T> wrapper) 查询列表
     * - selectPage(Page<T> page, Wrapper<T> wrapper) 分页查询
     * 等等...
     * 
     * 如果需要自定义SQL，可以在这里添加方法并在UserMapper.xml中实现
     */

    // 示例：自定义查询方法
    // User selectByUsername(String username);
}





