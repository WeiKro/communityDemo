package com.community.controller;

import cn.hutool.crypto.digest.DigestUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.community.common.Result;
import com.community.dto.UserDTO;
import com.community.entity.Owner;
import com.community.entity.User;
import com.community.service.CaptchaService;
import com.community.service.IOwnerService;
import com.community.service.IUserService;
import com.community.utils.BeanCopyUtil;
import com.community.utils.JwtUtil;
import com.community.vo.UserVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 用户控制器
 */
@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private IUserService userService;

    @Autowired
    private IOwnerService ownerService;
    
    @Autowired
    private CaptchaService captchaService;

    /**
     * 用户注册
     */
    @PostMapping("/register")
    public Result<Map<String, Object>> register(@RequestBody Map<String, String> registerRequest) {
        try {
            String username = registerRequest.get("username");
            String password = registerRequest.get("password");
            String captcha = registerRequest.get("captcha");
            String captchaKey = registerRequest.get("captchaKey");
            
            // 验证验证码
            if (captcha == null || captcha.trim().isEmpty()) {
                return Result.error("验证码不能为空");
            }
            if (captchaKey == null || captchaKey.trim().isEmpty()) {
                return Result.error("验证码Key不能为空");
            }
            
            if (!captchaService.verifyCaptcha(captchaKey, captcha)) {
                return Result.error("验证码错误或已过期");
            }
            
            // 创建用户对象
            User user = new User();
            user.setUsername(username);
            user.setPassword(password);
            
            boolean success = userService.register(user);
            if (success) {
                // 生成Token
                String token = JwtUtil.generateToken(user.getId(), user.getUsername());
                
                // 不返回密码信息
                user.setPassword(null);
                
                Map<String, Object> data = new HashMap<>();
                data.put("user", user);
                data.put("token", token);
                
                return Result.success("注册成功", data);
            } else {
                return Result.error("注册失败");
            }
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> loginRequest) {
        try {
            String username = loginRequest.get("username");
            String password = loginRequest.get("password");
            String captcha = loginRequest.get("captcha");
            String captchaKey = loginRequest.get("captchaKey");
            
            if (username == null || username.trim().isEmpty()) {
                return Result.error(400, "用户名不能为空");
            }
            if (password == null || password.trim().isEmpty()) {
                return Result.error(400, "密码不能为空");
            }
            
            // 验证验证码
            if (captcha == null || captcha.trim().isEmpty()) {
                return Result.error("验证码不能为空");
            }
            if (captchaKey == null || captchaKey.trim().isEmpty()) {
                return Result.error("验证码Key不能为空");
            }
            
            if (!captchaService.verifyCaptcha(captchaKey, captcha)) {
                return Result.error("验证码错误或已过期");
            }
            
            User user = userService.login(username, password);
            if (user != null) {
                // 生成Token
                String token = JwtUtil.generateToken(user.getId(), user.getUsername());
                
                // 不返回密码信息
                user.setPassword(null);
                
                Map<String, Object> data = new HashMap<>();
                data.put("user", user);
                data.put("token", token);
                
                return Result.success("登录成功", data);
            } else {
                return Result.error(401, "用户名或密码错误");
            }
        } catch (RuntimeException e) {
            // 捕获业务异常（如账户被禁用）
            if (e.getMessage().contains("已被禁用")) {
                return Result.error(403, e.getMessage());
            }
            return Result.error(401, e.getMessage());
        } catch (Exception e) {
            return Result.error("登录失败：" + e.getMessage());
        }
    }

    /**
     * 分页查询用户列表
     */
    @GetMapping("/list")
    public Result<Page<UserVO>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String realName,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) Integer status
    ) {
        Page<User> pageParam = new Page<>(page, size);
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        
        if (username != null && !username.trim().isEmpty()) {
            queryWrapper.like("username", username);
        }
        
        if (realName != null && !realName.trim().isEmpty()) {
            queryWrapper.like("real_name", realName);
        }
        
        if (phone != null && !phone.trim().isEmpty()) {
            queryWrapper.like("phone", phone);
        }
        
        if (role != null && !role.trim().isEmpty()) {
            queryWrapper.eq("role", role);
        }
        
        if (status != null) {
            queryWrapper.eq("status", status);
        }
        
        queryWrapper.orderByDesc("id");
        Page<User> userPage = userService.page(pageParam, queryWrapper);
        
        // 转换为VO（不返回密码）
        Page<UserVO> voPage = new Page<>();
        BeanUtils.copyProperties(userPage, voPage, "records");
        
        List<UserVO> voList = userPage.getRecords().stream().map(user -> 
            BeanCopyUtil.copy(user, UserVO.class)
        ).collect(Collectors.toList());
        
        voPage.setRecords(voList);
        return Result.success(voPage);
    }

    /**
     * 根据ID查询用户
     */
    @GetMapping("/{id}")
    public Result<UserVO> getById(@PathVariable Long id) {
        User user = userService.getById(id);
        if (user == null) {
            return Result.error("用户不存在");
        }
        
        UserVO vo = BeanCopyUtil.copy(user, UserVO.class);
        return Result.success(vo);
    }

    /**
     * 新增用户
     */
    @PostMapping("/add")
    public Result<String> add(@RequestBody UserDTO userDTO) {
        // 参数校验
        if (userDTO.getUsername() == null || userDTO.getUsername().trim().isEmpty()) {
            return Result.error(400, "用户名不能为空");
        }
        
        if (userDTO.getPassword() == null || userDTO.getPassword().trim().isEmpty()) {
            return Result.error(400, "密码不能为空");
        }
        
        if (userDTO.getRole() == null || userDTO.getRole().trim().isEmpty()) {
            return Result.error(400, "角色不能为空");
        }

        // 检查用户名是否已存在
        QueryWrapper<User> usernameQuery = new QueryWrapper<>();
        usernameQuery.eq("username", userDTO.getUsername());
        if (userService.count(usernameQuery) > 0) {
            return Result.error(400, "该用户名已存在");
        }
        
        // 检查手机号是否已存在（如果提供了）
        if (userDTO.getPhone() != null && !userDTO.getPhone().trim().isEmpty()) {
            QueryWrapper<User> phoneQuery = new QueryWrapper<>();
            phoneQuery.eq("phone", userDTO.getPhone());
            if (userService.count(phoneQuery) > 0) {
                return Result.error(400, "该手机号已存在");
            }
        }

        // DTO转Entity
        User user = BeanCopyUtil.copy(userDTO, User.class);
        
        // 加密密码
        user.setPassword(DigestUtil.md5Hex(userDTO.getPassword()));
        
        // 设置默认状态为正常
        if (user.getStatus() == null) {
            user.setStatus(1);
        }
        
        boolean success = userService.save(user);
        
        // 如果是业主角色，自动创建业主档案
        if (success && "owner".equals(user.getRole())) {
            Owner owner = new Owner();
            owner.setUserId(user.getId());
            owner.setRealName(user.getRealName() != null ? user.getRealName() : user.getUsername());
            owner.setPhone(user.getPhone());
            owner.setStatus(1);
            ownerService.save(owner);
        }
        
        return success ? Result.success("新增成功") : Result.error("新增失败");
    }

    /**
     * 修改用户
     */
    @PutMapping("/update")
    public Result<String> update(@RequestBody UserDTO userDTO) {
        // 参数校验
        if (userDTO.getId() == null) {
            return Result.error(400, "用户ID不能为空");
        }
        
        if (userDTO.getUsername() == null || userDTO.getUsername().trim().isEmpty()) {
            return Result.error(400, "用户名不能为空");
        }

        // 检查用户名是否已存在（排除自己）
        QueryWrapper<User> usernameQuery = new QueryWrapper<>();
        usernameQuery.eq("username", userDTO.getUsername()).ne("id", userDTO.getId());
        if (userService.count(usernameQuery) > 0) {
            return Result.error(400, "该用户名已被其他用户使用");
        }
        
        // 检查手机号是否已存在（排除自己）
        if (userDTO.getPhone() != null && !userDTO.getPhone().trim().isEmpty()) {
            QueryWrapper<User> phoneQuery = new QueryWrapper<>();
            phoneQuery.eq("phone", userDTO.getPhone()).ne("id", userDTO.getId());
            if (userService.count(phoneQuery) > 0) {
                return Result.error(400, "该手机号已被其他用户使用");
            }
        }

        // DTO转Entity
        User user = BeanCopyUtil.copy(userDTO, User.class);
        
        // 如果提供了密码，则加密
        if (userDTO.getPassword() != null && !userDTO.getPassword().trim().isEmpty()) {
            user.setPassword(DigestUtil.md5Hex(userDTO.getPassword()));
        } else {
            // 不修改密码
            user.setPassword(null);
        }
        
        boolean success = userService.updateById(user);
        return success ? Result.success("修改成功") : Result.error("修改失败");
    }

    /**
     * 重置密码
     */
    @PutMapping("/resetPassword/{id}")
    public Result<String> resetPassword(@PathVariable Long id, @RequestBody Map<String, String> request) {
        String newPassword = request.get("password");
        
        if (newPassword == null || newPassword.trim().isEmpty()) {
            return Result.error(400, "新密码不能为空");
        }
        
        User user = userService.getById(id);
        if (user == null) {
            return Result.error("用户不存在");
        }
        
        user.setPassword(DigestUtil.md5Hex(newPassword));
        boolean success = userService.updateById(user);
        
        return success ? Result.success("密码重置成功") : Result.error("密码重置失败");
    }

    /**
     * 删除用户
     */
    @DeleteMapping("/delete/{id}")
    public Result<String> delete(@PathVariable Long id) {
        User user = userService.getById(id);
        if (user == null) {
            return Result.error("用户不存在");
        }
        
        // 如果是业主角色，检查是否有关联的业主档案
        if ("owner".equals(user.getRole())) {
            QueryWrapper<Owner> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("user_id", id);
            Owner owner = ownerService.getOne(queryWrapper);
            
            if (owner != null) {
                // 删除业主档案
                ownerService.removeById(owner.getId());
            }
        }
        
        boolean success = userService.removeById(id);
        return success ? Result.success("删除成功") : Result.error("删除失败");
    }

    /**
     * 批量删除用户
     */
    @DeleteMapping("/deleteBatch")
    public Result<String> deleteBatch(@RequestBody List<Long> ids) {
        // 删除关联的业主档案
        for (Long id : ids) {
            User user = userService.getById(id);
            if (user != null && "owner".equals(user.getRole())) {
                QueryWrapper<Owner> queryWrapper = new QueryWrapper<>();
                queryWrapper.eq("user_id", id);
                ownerService.remove(queryWrapper);
            }
        }
        
        boolean success = userService.removeByIds(ids);
        return success ? Result.success("删除成功") : Result.error("删除失败");
    }

    /**
     * 业主端-修改个人资料
     */
    @PutMapping("/updateProfile")
    public Result<String> updateProfile(
            @RequestBody Map<String, String> request,
            @RequestHeader(value = "Authorization", required = false) String token) {
        
        try {
            // 检查token是否存在
            if (token == null || token.trim().isEmpty()) {
                return Result.error(401, "用户未登录，请先登录");
            }
            
            // 从token中获取用户ID
            String actualToken = token.replace("Bearer ", "");
            Long userId = JwtUtil.getUserId(actualToken);
            
            if (userId == null) {
                return Result.error(401, "用户未登录或token无效");
            }
            
            User user = userService.getById(userId);
            if (user == null) {
                return Result.error("用户不存在");
            }
            
            String realName = request.get("realName");
            String phone = request.get("phone");
            
            if (realName != null && !realName.trim().isEmpty()) {
                user.setRealName(realName);
            }
            
            if (phone != null && !phone.trim().isEmpty()) {
                // 检查手机号是否已被其他用户使用
                QueryWrapper<User> phoneQuery = new QueryWrapper<>();
                phoneQuery.eq("phone", phone).ne("id", userId);
                if (userService.count(phoneQuery) > 0) {
                    return Result.error(400, "该手机号已被其他用户使用");
                }
                user.setPhone(phone);
            }
            
            boolean success = userService.updateById(user);
            return success ? Result.success("修改成功") : Result.error("修改失败");
        } catch (Exception e) {
            return Result.error("修改失败：" + e.getMessage());
        }
    }

    /**
     * 业主端-修改密码
     */
    @PutMapping("/changePassword")
    public Result<String> changePassword(
            @RequestBody Map<String, String> request,
            @RequestHeader(value = "Authorization", required = false) String token) {
        
        try {
            // 检查token是否存在
            if (token == null || token.trim().isEmpty()) {
                return Result.error(401, "用户未登录，请先登录");
            }
            
            // 从token中获取用户ID
            String actualToken = token.replace("Bearer ", "");
            Long userId = JwtUtil.getUserId(actualToken);
            
            if (userId == null) {
                return Result.error(401, "用户未登录或token无效");
            }
            
            String oldPassword = request.get("oldPassword");
            String newPassword = request.get("newPassword");
            
            if (oldPassword == null || oldPassword.trim().isEmpty()) {
                return Result.error(400, "当前密码不能为空");
            }
            
            if (newPassword == null || newPassword.trim().isEmpty()) {
                return Result.error(400, "新密码不能为空");
            }
            
            User user = userService.getById(userId);
            if (user == null) {
                return Result.error("用户不存在");
            }
            
            // 验证当前密码是否正确
            String encryptedOldPassword = DigestUtil.md5Hex(oldPassword);
            if (!encryptedOldPassword.equals(user.getPassword())) {
                return Result.error(400, "当前密码不正确");
            }
            
            // 设置新密码
            user.setPassword(DigestUtil.md5Hex(newPassword));
            boolean success = userService.updateById(user);
            
            return success ? Result.success("密码修改成功") : Result.error("密码修改失败");
        } catch (Exception e) {
            return Result.error("密码修改失败：" + e.getMessage());
        }
    }
}
