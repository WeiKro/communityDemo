package com.community.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.community.common.Result;
import com.community.entity.Notification;
import com.community.service.INotificationService;
import com.community.utils.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 通知管理控制器
 */
@RestController
@RequestMapping("/notification")
public class NotificationController {

    @Autowired
    private INotificationService notificationService;

    @Autowired
    private com.community.service.IOwnerService ownerService;

    @Autowired
    private com.community.service.IUserService userService;

    /**
     * 分页查询当前用户的通知列表
     */
    @GetMapping("/list")
    public Result<Page<Notification>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Integer isRead,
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

            // 查询条件
            Page<Notification> pageParam = new Page<>(page, size);
            QueryWrapper<Notification> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("user_id", userId);
            
            if (type != null && !type.trim().isEmpty()) {
                queryWrapper.eq("type", type);
            }
            
            if (isRead != null) {
                queryWrapper.eq("is_read", isRead);
            }
            
            // 按发送时间倒序
            queryWrapper.orderByDesc("send_time");
            
            Page<Notification> result = notificationService.page(pageParam, queryWrapper);
            return Result.success(result);
            
        } catch (Exception e) {
            return Result.error("查询失败：" + e.getMessage());
        }
    }

    /**
     * 获取未读通知数量
     */
    @GetMapping("/unread-count")
    public Result<Long> getUnreadCount(@RequestHeader(value = "Authorization", required = false) String token) {
        try {
            if (token == null || token.trim().isEmpty()) {
                return Result.error(401, "用户未登录");
            }
            
            String actualToken = token.replace("Bearer ", "").trim();
            Long userId = JwtUtil.getUserId(actualToken);
            
            if (userId == null) {
                return Result.error(401, "token无效");
            }

            long count = notificationService.getUnreadCount(userId);
            return Result.success(count);
            
        } catch (Exception e) {
            return Result.error("查询失败：" + e.getMessage());
        }
    }

    /**
     * 标记通知为已读
     */
    @PutMapping("/mark-read/{id}")
    public Result<String> markAsRead(
            @PathVariable Long id,
            @RequestHeader(value = "Authorization", required = false) String token) {
        
        try {
            if (token == null || token.trim().isEmpty()) {
                return Result.error(401, "用户未登录");
            }
            
            String actualToken = token.replace("Bearer ", "").trim();
            Long userId = JwtUtil.getUserId(actualToken);
            
            if (userId == null) {
                return Result.error(401, "token无效");
            }

            boolean success = notificationService.markAsRead(id, userId);
            return success ? Result.success("标记成功") : Result.error("标记失败");
            
        } catch (Exception e) {
            return Result.error("操作失败：" + e.getMessage());
        }
    }

    /**
     * 标记所有通知为已读
     */
    @PutMapping("/mark-all-read")
    public Result<String> markAllAsRead(@RequestHeader(value = "Authorization", required = false) String token) {
        try {
            if (token == null || token.trim().isEmpty()) {
                return Result.error(401, "用户未登录");
            }
            
            String actualToken = token.replace("Bearer ", "").trim();
            Long userId = JwtUtil.getUserId(actualToken);
            
            if (userId == null) {
                return Result.error(401, "token无效");
            }

            boolean success = notificationService.markAllAsRead(userId);
            return success ? Result.success("标记成功") : Result.error("标记失败");
            
        } catch (Exception e) {
            return Result.error("操作失败：" + e.getMessage());
        }
    }

    /**
     * 删除通知
     */
    @DeleteMapping("/delete/{id}")
    public Result<String> delete(
            @PathVariable Long id,
            @RequestHeader(value = "Authorization", required = false) String token) {
        
        try {
            if (token == null || token.trim().isEmpty()) {
                return Result.error(401, "用户未登录");
            }
            
            String actualToken = token.replace("Bearer ", "").trim();
            Long userId = JwtUtil.getUserId(actualToken);
            
            if (userId == null) {
                return Result.error(401, "token无效");
            }

            // 验证通知属于当前用户
            Notification notification = notificationService.getById(id);
            if (notification == null) {
                return Result.error("通知不存在");
            }
            
            if (!notification.getUserId().equals(userId)) {
                return Result.error(403, "无权删除此通知");
            }

            boolean success = notificationService.removeById(id);
            return success ? Result.success("删除成功") : Result.error("删除失败");
            
        } catch (Exception e) {
            return Result.error("操作失败：" + e.getMessage());
        }
    }

    /**
     * 管理员-发送通知给指定用户
     */
    @PostMapping("/admin/send-to-user")
    public Result<String> sendToUser(
            @RequestBody java.util.Map<String, Object> params,
            @RequestHeader(value = "Authorization", required = false) String token) {
        
        try {
            // 验证管理员权限
            if (token == null || token.trim().isEmpty()) {
                return Result.error(401, "用户未登录");
            }
            
            String actualToken = token.replace("Bearer ", "").trim();
            Long adminUserId = JwtUtil.getUserId(actualToken);
            
            if (adminUserId == null) {
                return Result.error(401, "token无效");
            }

            // 验证是否为管理员
            com.community.entity.User adminUser = userService.getById(adminUserId);
            if (adminUser == null || !"admin".equals(adminUser.getRole())) {
                return Result.error(403, "无权限操作");
            }

            // 参数校验
            Long userId = params.get("userId") != null ? Long.valueOf(params.get("userId").toString()) : null;
            String type = (String) params.get("type");
            String title = (String) params.get("title");
            String content = (String) params.get("content");

            if (userId == null) {
                return Result.error(400, "接收用户不能为空");
            }
            if (title == null || title.trim().isEmpty()) {
                return Result.error(400, "通知标题不能为空");
            }
            if (content == null || content.trim().isEmpty()) {
                return Result.error(400, "通知内容不能为空");
            }

            // 发送通知
            notificationService.sendToUser(userId, type != null ? type : "SYSTEM", title, content, null);
            return Result.success("发送成功");
            
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("发送失败：" + e.getMessage());
        }
    }

    /**
     * 管理员-群发通知给所有业主
     */
    @PostMapping("/admin/send-to-all")
    public Result<String> sendToAllOwners(
            @RequestBody java.util.Map<String, Object> params,
            @RequestHeader(value = "Authorization", required = false) String token) {
        
        try {
            // 验证管理员权限
            if (token == null || token.trim().isEmpty()) {
                return Result.error(401, "用户未登录");
            }
            
            String actualToken = token.replace("Bearer ", "").trim();
            Long adminUserId = JwtUtil.getUserId(actualToken);
            
            if (adminUserId == null) {
                return Result.error(401, "token无效");
            }

            // 验证是否为管理员
            com.community.entity.User adminUser = userService.getById(adminUserId);
            if (adminUser == null || !"admin".equals(adminUser.getRole())) {
                return Result.error(403, "无权限操作");
            }

            // 参数校验
            String type = (String) params.get("type");
            String title = (String) params.get("title");
            String content = (String) params.get("content");

            if (title == null || title.trim().isEmpty()) {
                return Result.error(400, "通知标题不能为空");
            }
            if (content == null || content.trim().isEmpty()) {
                return Result.error(400, "通知内容不能为空");
            }

            // 获取所有业主的用户ID
            java.util.List<com.community.entity.Owner> owners = ownerService.list();
            int successCount = 0;
            int failCount = 0;

            // 逐个发送给每位业主（不包括管理员）
            for (com.community.entity.Owner owner : owners) {
                if (owner.getUserId() != null) {
                    try {
                        notificationService.sendToUser(
                            owner.getUserId(),
                            type != null ? type : "SYSTEM",
                            title,
                            content,
                            null
                        );
                        successCount++;
                    } catch (Exception e) {
                        failCount++;
                        e.printStackTrace();
                    }
                }
            }

            return Result.success("群发完成，成功：" + successCount + "，失败：" + failCount);
            
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("群发失败：" + e.getMessage());
        }
    }

    /**
     * 管理员-获取所有业主列表（用于选择发送对象）
     */
    @GetMapping("/admin/owner-list")
    public Result<java.util.List<java.util.Map<String, Object>>> getOwnerList(
            @RequestHeader(value = "Authorization", required = false) String token) {
        
        try {
            // 验证管理员权限
            if (token == null || token.trim().isEmpty()) {
                return Result.error(401, "用户未登录");
            }
            
            String actualToken = token.replace("Bearer ", "").trim();
            Long adminUserId = JwtUtil.getUserId(actualToken);
            
            if (adminUserId == null) {
                return Result.error(401, "token无效");
            }

            // 验证是否为管理员
            com.community.entity.User adminUser = userService.getById(adminUserId);
            if (adminUser == null || !"admin".equals(adminUser.getRole())) {
                return Result.error(403, "无权限操作");
            }

            // 获取所有业主
            java.util.List<com.community.entity.Owner> owners = ownerService.list();
            java.util.List<java.util.Map<String, Object>> result = new java.util.ArrayList<>();

            for (com.community.entity.Owner owner : owners) {
                if (owner.getUserId() != null) {
                    java.util.Map<String, Object> map = new java.util.HashMap<>();
                    map.put("userId", owner.getUserId());
                    map.put("realName", owner.getRealName());
                    map.put("phone", owner.getPhone());
                    result.add(map);
                }
            }

            return Result.success(result);
            
        } catch (Exception e) {
            return Result.error("查询失败：" + e.getMessage());
        }
    }
}

