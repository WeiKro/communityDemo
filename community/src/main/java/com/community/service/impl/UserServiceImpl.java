package com.community.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.community.entity.User;
import com.community.mapper.UserMapper;
import com.community.service.IUserService;
import com.community.utils.Md5Util;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 用户服务实现类
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements IUserService {

    @Override
    public User getUserByUsername(String username) {
        // 使用MyBatis-Plus的LambdaQueryWrapper进行条件查询
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getUsername, username);
        return this.getOne(queryWrapper);
    }

    @Override
    public User login(String username, String password) {
        // 对密码进行MD5加密
        String encryptedPassword = Md5Util.encrypt(password);
        
        // 先查询用户名和密码是否匹配（不限制状态）
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getUsername, username);
        queryWrapper.eq(User::getPassword, encryptedPassword);
        
        User user = this.getOne(queryWrapper);
        
        // 如果用户存在但状态为禁用，抛出特定异常
        if (user != null && user.getStatus() != null && user.getStatus() == 0) {
            throw new RuntimeException("该账户已被禁用，请联系管理员");
        }
        
        return user;
    }

    @Override
    public boolean register(User user) {
        // 1. 参数校验
        if (!StringUtils.hasText(user.getUsername())) {
            throw new RuntimeException("用户名不能为空");
        }
        if (!StringUtils.hasText(user.getPassword())) {
            throw new RuntimeException("密码不能为空");
        }
        
        // 2. 检查用户名是否已存在
        User existUser = getUserByUsername(user.getUsername());
        if (existUser != null) {
            throw new RuntimeException("用户名已存在");
        }
        
        // 3. 对密码进行MD5加密
        user.setPassword(Md5Util.encrypt(user.getPassword()));
        
        // 4. 设置默认值
        if (user.getStatus() == null) {
            user.setStatus(1); // 默认状态为正常
        }
        if (!StringUtils.hasText(user.getRole())) {
            user.setRole("owner"); // 默认角色为业主
        }
        
        // 5. 保存用户
        return this.save(user);
    }
}


