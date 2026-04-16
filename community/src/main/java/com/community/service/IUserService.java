package com.community.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.community.entity.User;

/**
 * 用户服务接口
 */
public interface IUserService extends IService<User> {
    
    /**
     * IService已经提供了丰富的CRUD方法：
     * - save(T entity)                     保存
     * - saveBatch(Collection<T> entityList) 批量保存
     * - removeById(Serializable id)        根据ID删除
     * - updateById(T entity)               根据ID更新
     * - getById(Serializable id)           根据ID查询
     * - list()                             查询所有
     * - page(Page<T> page)                 分页查询
     * 等等...
     */

    /**
     * 根据用户名查询用户
     * @param username 用户名
     * @return 用户信息
     */
    User getUserByUsername(String username);

    /**
     * 用户登录
     * @param username 用户名
     * @param password 密码
     * @return 用户信息
     */
    User login(String username, String password);

    /**
     * 用户注册
     * @param user 用户信息
     * @return 注册结果
     */
    boolean register(User user);
}


