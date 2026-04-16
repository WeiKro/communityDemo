package com.community.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.community.common.Result;
import com.community.entity.NotificationTemplate;
import com.community.entity.User;
import com.community.service.INotificationTemplateService;
import com.community.service.IUserService;
import com.community.utils.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 通知模板管理控制器
 */
@RestController
@RequestMapping("/notification-template")
public class NotificationTemplateController {

    @Autowired
    private INotificationTemplateService templateService;

    @Autowired
    private IUserService userService;

    /**
     * 获取所有启用的模板列表
     */
    @GetMapping("/list")
    public Result<List<NotificationTemplate>> list(
            @RequestParam(required = false) String type,
            @RequestHeader(value = "Authorization", required = false) String token) {
        
        try {
            // 验证token
            if (token == null || token.trim().isEmpty()) {
                return Result.error(401, "用户未登录");
            }
            
            String actualToken = token.replace("Bearer ", "").trim();
            Long userId = JwtUtil.getUserId(actualToken);
            
            if (userId == null) {
                return Result.error(401, "token无效");
            }

            QueryWrapper<NotificationTemplate> queryWrapper = new QueryWrapper<>();
            
            // 只查询启用的模板
            queryWrapper.eq("is_active", 1);
            
            // 按类型筛选
            if (type != null && !type.trim().isEmpty()) {
                queryWrapper.eq("type", type);
            }
            
            // 按排序字段排序
            queryWrapper.orderByAsc("sort_order").orderByDesc("id");
            
            List<NotificationTemplate> templates = templateService.list(queryWrapper);
            return Result.success(templates);
            
        } catch (Exception e) {
            return Result.error("查询失败：" + e.getMessage());
        }
    }

    /**
     * 管理员-获取所有模板（包括禁用的）
     */
    @GetMapping("/admin/list")
    public Result<List<NotificationTemplate>> adminList(
            @RequestHeader(value = "Authorization", required = false) String token) {
        
        try {
            // 验证管理员权限
            if (token == null || token.trim().isEmpty()) {
                return Result.error(401, "用户未登录");
            }
            
            String actualToken = token.replace("Bearer ", "").trim();
            Long userId = JwtUtil.getUserId(actualToken);
            
            if (userId == null) {
                return Result.error(401, "token无效");
            }

            User user = userService.getById(userId);
            if (user == null || !"admin".equals(user.getRole())) {
                return Result.error(403, "无权限操作");
            }

            QueryWrapper<NotificationTemplate> queryWrapper = new QueryWrapper<>();
            queryWrapper.orderByAsc("sort_order").orderByDesc("id");
            
            List<NotificationTemplate> templates = templateService.list(queryWrapper);
            return Result.success(templates);
            
        } catch (Exception e) {
            return Result.error("查询失败：" + e.getMessage());
        }
    }

    /**
     * 管理员-新增模板
     */
    @PostMapping("/admin/add")
    public Result<String> add(
            @RequestBody NotificationTemplate template,
            @RequestHeader(value = "Authorization", required = false) String token) {
        
        try {
            // 验证管理员权限
            if (token == null || token.trim().isEmpty()) {
                return Result.error(401, "用户未登录");
            }
            
            String actualToken = token.replace("Bearer ", "").trim();
            Long userId = JwtUtil.getUserId(actualToken);
            
            if (userId == null) {
                return Result.error(401, "token无效");
            }

            User user = userService.getById(userId);
            if (user == null || !"admin".equals(user.getRole())) {
                return Result.error(403, "无权限操作");
            }

            // 参数校验
            if (template.getName() == null || template.getName().trim().isEmpty()) {
                return Result.error(400, "模板名称不能为空");
            }
            if (template.getType() == null || template.getType().trim().isEmpty()) {
                return Result.error(400, "通知类型不能为空");
            }
            if (template.getTitle() == null || template.getTitle().trim().isEmpty()) {
                return Result.error(400, "通知标题不能为空");
            }
            if (template.getContent() == null || template.getContent().trim().isEmpty()) {
                return Result.error(400, "通知内容不能为空");
            }

            // 默认启用
            if (template.getIsActive() == null) {
                template.setIsActive(1);
            }

            // 默认排序
            if (template.getSortOrder() == null) {
                template.setSortOrder(0);
            }

            boolean success = templateService.save(template);
            return success ? Result.success("新增成功") : Result.error("新增失败");
            
        } catch (Exception e) {
            return Result.error("新增失败：" + e.getMessage());
        }
    }

    /**
     * 管理员-修改模板
     */
    @PutMapping("/admin/update")
    public Result<String> update(
            @RequestBody NotificationTemplate template,
            @RequestHeader(value = "Authorization", required = false) String token) {
        
        try {
            // 验证管理员权限
            if (token == null || token.trim().isEmpty()) {
                return Result.error(401, "用户未登录");
            }
            
            String actualToken = token.replace("Bearer ", "").trim();
            Long userId = JwtUtil.getUserId(actualToken);
            
            if (userId == null) {
                return Result.error(401, "token无效");
            }

            User user = userService.getById(userId);
            if (user == null || !"admin".equals(user.getRole())) {
                return Result.error(403, "无权限操作");
            }

            // 参数校验
            if (template.getId() == null) {
                return Result.error(400, "模板ID不能为空");
            }

            boolean success = templateService.updateById(template);
            return success ? Result.success("修改成功") : Result.error("修改失败");
            
        } catch (Exception e) {
            return Result.error("修改失败：" + e.getMessage());
        }
    }

    /**
     * 管理员-删除模板
     */
    @DeleteMapping("/admin/delete/{id}")
    public Result<String> delete(
            @PathVariable Long id,
            @RequestHeader(value = "Authorization", required = false) String token) {
        
        try {
            // 验证管理员权限
            if (token == null || token.trim().isEmpty()) {
                return Result.error(401, "用户未登录");
            }
            
            String actualToken = token.replace("Bearer ", "").trim();
            Long userId = JwtUtil.getUserId(actualToken);
            
            if (userId == null) {
                return Result.error(401, "token无效");
            }

            User user = userService.getById(userId);
            if (user == null || !"admin".equals(user.getRole())) {
                return Result.error(403, "无权限操作");
            }

            boolean success = templateService.removeById(id);
            return success ? Result.success("删除成功") : Result.error("删除失败");
            
        } catch (Exception e) {
            return Result.error("删除失败：" + e.getMessage());
        }
    }

    /**
     * 管理员-启用/禁用模板
     */
    @PutMapping("/admin/toggle-active/{id}")
    public Result<String> toggleActive(
            @PathVariable Long id,
            @RequestHeader(value = "Authorization", required = false) String token) {
        
        try {
            // 验证管理员权限
            if (token == null || token.trim().isEmpty()) {
                return Result.error(401, "用户未登录");
            }
            
            String actualToken = token.replace("Bearer ", "").trim();
            Long userId = JwtUtil.getUserId(actualToken);
            
            if (userId == null) {
                return Result.error(401, "token无效");
            }

            User user = userService.getById(userId);
            if (user == null || !"admin".equals(user.getRole())) {
                return Result.error(403, "无权限操作");
            }

            NotificationTemplate template = templateService.getById(id);
            if (template == null) {
                return Result.error("模板不存在");
            }

            // 切换启用状态
            template.setIsActive(template.getIsActive() == 1 ? 0 : 1);
            boolean success = templateService.updateById(template);
            
            return success ? Result.success(template.getIsActive() == 1 ? "已启用" : "已禁用") : Result.error("操作失败");
            
        } catch (Exception e) {
            return Result.error("操作失败：" + e.getMessage());
        }
    }
}

