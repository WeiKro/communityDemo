package com.community.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.community.common.Result;
import com.community.dto.ComplaintDTO;
import com.community.entity.Complaint;
import com.community.entity.Owner;
import com.community.entity.User;
import com.community.service.IComplaintService;
import com.community.service.IOwnerService;
import com.community.service.IUserService;
import com.community.utils.BeanCopyUtil;
import com.community.utils.JwtUtil;
import com.community.vo.ComplaintVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 投诉管理控制器
 */
@RestController
@RequestMapping("/complaint")
public class ComplaintController {

    @Autowired
    private IComplaintService complaintService;

    @Autowired
    private IOwnerService ownerService;

    @Autowired
    private IUserService userService;

    @Autowired
    private com.community.service.INotificationService notificationService;

    /**
     * 管理员端-分页查询投诉列表
     */
    @GetMapping("/list")
    public Result<Page<ComplaintVO>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String ownerName
    ) {
        Page<Complaint> pageParam = new Page<>(page, size);
        QueryWrapper<Complaint> queryWrapper = new QueryWrapper<>();
        
        if (status != null && !status.trim().isEmpty()) {
            queryWrapper.eq("status", status);
        }
        
        if (type != null && !type.trim().isEmpty()) {
            queryWrapper.eq("type", type);
        }
        
        queryWrapper.orderByDesc("create_time");
        Page<Complaint> complaintPage = complaintService.page(pageParam, queryWrapper);
        
        // 转换为VO
        Page<ComplaintVO> voPage = new Page<>();
        BeanUtils.copyProperties(complaintPage, voPage, "records");
        
        List<ComplaintVO> voList = complaintPage.getRecords().stream().map(complaint -> {
            ComplaintVO vo = BeanCopyUtil.copy(complaint, ComplaintVO.class);
            
            // 设置业主信息
            Owner owner = ownerService.getById(complaint.getOwnerId());
            if (owner != null) {
                vo.setOwnerName(owner.getRealName());
                vo.setOwnerPhone(owner.getPhone());
            }
            
            // 设置处理人信息
            if (complaint.getHandleUserId() != null) {
                User handleUser = userService.getById(complaint.getHandleUserId());
                if (handleUser != null) {
                    vo.setHandleUserName(handleUser.getRealName() != null ? handleUser.getRealName() : handleUser.getUsername());
                }
            }
            
            return vo;
        }).collect(Collectors.toList());
        
        // 如果需要根据业主姓名筛选，在VO转换后再过滤
        if (ownerName != null && !ownerName.trim().isEmpty()) {
            voList = voList.stream()
                    .filter(vo -> vo.getOwnerName() != null && vo.getOwnerName().contains(ownerName))
                    .collect(Collectors.toList());
            voPage.setTotal(voList.size());
        }
        
        voPage.setRecords(voList);
        return Result.success(voPage);
    }

    /**
     * 业主端-查看我的投诉
     */
    @GetMapping("/myComplaints")
    public Result<Page<ComplaintVO>> getMyComplaints(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String status,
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
            
            // 先根据userId查询Owner
            QueryWrapper<Owner> ownerWrapper = new QueryWrapper<>();
            ownerWrapper.eq("user_id", userId);
            Owner owner = ownerService.getOne(ownerWrapper);
            
            if (owner == null) {
                return Result.success(new Page<>(page, size));
            }
            
            Page<Complaint> pageParam = new Page<>(page, size);
            QueryWrapper<Complaint> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("owner_id", owner.getId());
            
            if (status != null && !status.trim().isEmpty()) {
                queryWrapper.eq("status", status);
            }
            
            queryWrapper.orderByDesc("create_time");
            Page<Complaint> complaintPage = complaintService.page(pageParam, queryWrapper);
            
            // 转换为VO
            Page<ComplaintVO> voPage = new Page<>();
            BeanUtils.copyProperties(complaintPage, voPage, "records");
            
            List<ComplaintVO> voList = complaintPage.getRecords().stream().map(complaint -> {
                ComplaintVO vo = BeanCopyUtil.copy(complaint, ComplaintVO.class);
                
                // 设置业主信息
                vo.setOwnerName(owner.getRealName());
                vo.setOwnerPhone(owner.getPhone());
                
                // 设置处理人信息
                if (complaint.getHandleUserId() != null) {
                    User handleUser = userService.getById(complaint.getHandleUserId());
                    if (handleUser != null) {
                        vo.setHandleUserName(handleUser.getRealName() != null ? handleUser.getRealName() : handleUser.getUsername());
                    }
                }
                
                return vo;
            }).collect(Collectors.toList());
            
            voPage.setRecords(voList);
            return Result.success(voPage);
        } catch (io.jsonwebtoken.ExpiredJwtException e) {
            return Result.error(401, "登录已过期，请重新登录");
        } catch (io.jsonwebtoken.JwtException e) {
            return Result.error(401, "Token无效：" + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error(500, "查询失败：" + e.getMessage());
        }
    }

    /**
     * 业主端-新增投诉
     */
    @PostMapping("/add")
    public Result<String> add(
            @RequestBody ComplaintDTO complaintDTO,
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
            
            // 先根据userId查询Owner
            QueryWrapper<Owner> ownerWrapper = new QueryWrapper<>();
            ownerWrapper.eq("user_id", userId);
            Owner owner = ownerService.getOne(ownerWrapper);
            
            if (owner == null) {
                return Result.error(400, "业主信息不存在，请联系管理员");
            }
            
            // 参数校验
            if (complaintDTO.getTitle() == null || complaintDTO.getTitle().trim().isEmpty()) {
                return Result.error(400, "投诉标题不能为空");
            }
            if (complaintDTO.getType() == null || complaintDTO.getType().trim().isEmpty()) {
                return Result.error(400, "投诉类型不能为空");
            }
            if (complaintDTO.getContent() == null || complaintDTO.getContent().trim().isEmpty()) {
                return Result.error(400, "投诉内容不能为空");
            }
            
            Complaint complaint = BeanCopyUtil.copy(complaintDTO, Complaint.class);
            complaint.setOwnerId(owner.getId());
            complaint.setStatus("pending"); // 默认状态为待处理
            // 图片字段预留，待后续完善
            
            boolean success = complaintService.save(complaint);
            return success ? Result.success("提交成功") : Result.error("提交失败");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("提交失败：" + e.getMessage());
        }
    }

    /**
     * 删除投诉（业主端和管理员端通用）
     */
    @DeleteMapping("/delete/{id}")
    public Result<String> delete(
            @PathVariable Long id,
            @RequestHeader(value = "Authorization", required = false) String token) {
        
        try {
            Complaint complaint = complaintService.getById(id);
            if (complaint == null) {
                return Result.error("投诉不存在");
            }
            
            // 如果有token，进行权限验证
            if (token != null && !token.trim().isEmpty()) {
                String actualToken = token.replace("Bearer ", "");
                Long userId = JwtUtil.getUserId(actualToken);
                
                if (userId != null) {
                    // 查询当前用户
                    User currentUser = userService.getById(userId);
                    
                    // 如果是业主角色，需要验证权限
                    if (currentUser != null && "owner".equals(currentUser.getRole())) {
                        // 先根据userId查询Owner
                        QueryWrapper<Owner> ownerWrapper = new QueryWrapper<>();
                        ownerWrapper.eq("user_id", userId);
                        Owner owner = ownerService.getOne(ownerWrapper);
                        
                        if (owner == null) {
                            return Result.error(400, "业主信息不存在");
                        }
                        
                        // 验证是否为本人的投诉
                        if (!complaint.getOwnerId().equals(owner.getId())) {
                            return Result.error(403, "无权删除他人的投诉");
                        }
                        
                        // 只能删除待处理的投诉
                        if (!"pending".equals(complaint.getStatus())) {
                            return Result.error(400, "只能删除待处理的投诉");
                        }
                    }
                    // 管理员可以删除任何投诉，无需额外验证
                }
            }
            
            boolean success = complaintService.removeById(id);
            return success ? Result.success("删除成功") : Result.error("删除失败");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("删除失败：" + e.getMessage());
        }
    }

    /**
     * 管理员端-受理投诉
     */
    @PutMapping("/handle/{id}")
    public Result<String> handle(
            @PathVariable Long id,
            @RequestBody Map<String, String> params,
            @RequestHeader(value = "Authorization", required = false) String token) {
        
        try {
            // 检查token是否存在
            if (token == null || token.trim().isEmpty()) {
                return Result.error(401, "用户未登录，请先登录");
            }
            
            // 从token中获取用户ID
            String actualToken = token.replace("Bearer ", "").trim();
            
            // 验证token格式
            if (actualToken.isEmpty() || !actualToken.contains(".")) {
                return Result.error(401, "Token格式错误，请重新登录");
            }
            
            Long userId = JwtUtil.getUserId(actualToken);
            
            if (userId == null) {
                return Result.error(401, "用户未登录或token无效");
            }
            
            Complaint complaint = complaintService.getById(id);
            if (complaint == null) {
                return Result.error("投诉不存在");
            }
            
            String handleOpinion = params.get("handleOpinion");
            String newStatus = params.get("status");
            
            complaint.setHandleUserId(userId);
            complaint.setHandleOpinion(handleOpinion);
            
            if (newStatus != null && !newStatus.trim().isEmpty()) {
                complaint.setStatus(newStatus);
            }
            
            // 如果状态改为已完成，记录处理时间
            if ("completed".equals(newStatus)) {
                complaint.setHandleTime(LocalDateTime.now());
            }
            
            boolean success = complaintService.updateById(complaint);
            return success ? Result.success("受理成功") : Result.error("受理失败");
        } catch (io.jsonwebtoken.ExpiredJwtException e) {
            return Result.error(401, "登录已过期，请重新登录");
        } catch (io.jsonwebtoken.JwtException e) {
            return Result.error(401, "Token无效：" + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("受理失败：" + e.getMessage());
        }
    }

    /**
     * 管理员端-处理投诉
     */
    @PutMapping("/process/{id}")
    public Result<String> process(
            @PathVariable Long id,
            @RequestBody Map<String, String> params) {
        
        Complaint complaint = complaintService.getById(id);
        if (complaint == null) {
            return Result.error("投诉不存在");
        }
        
        String handleResult = params.get("handleResult");
        String status = params.get("status");
        String sendNotificationStr = params.get("sendNotification");
        boolean sendNotification = "true".equals(sendNotificationStr); // 是否发送通知
        
        if (handleResult != null && !handleResult.trim().isEmpty()) {
            complaint.setHandleResult(handleResult);
        }
        
        if (status != null && !status.trim().isEmpty()) {
            complaint.setStatus(status);
        }
        
        // 如果状态改为已完成，记录处理时间
        if ("completed".equals(status)) {
            complaint.setHandleTime(LocalDateTime.now());
        }
        
        boolean success = complaintService.updateById(complaint);
        
        // 处理成功后，根据选项决定是否发送通知给业主
        if (success && "completed".equals(status) && sendNotification) {
            try {
                Owner owner = ownerService.getById(complaint.getOwnerId());
                if (owner != null && owner.getUserId() != null) {
                    notificationService.sendToUser(
                        owner.getUserId(),
                        "COMPLAINT",
                        "投诉已处理",
                        "您的投诉《" + complaint.getTitle() + "》已处理完成，请查看处理结果",
                        complaint.getId()
                    );
                }
            } catch (Exception e) {
                e.printStackTrace();
                // 通知失败不影响主流程
            }
        }
        
        return success ? Result.success("处理成功") : Result.error("处理失败");
    }

    /**
     * 管理员端-批量删除投诉
     */
    @DeleteMapping("/deleteBatch")
    public Result<String> deleteBatch(@RequestBody List<Long> ids) {
        boolean success = complaintService.removeByIds(ids);
        return success ? Result.success("删除成功") : Result.error("删除失败");
    }

    /**
     * 根据ID查询投诉详情
     */
    @GetMapping("/{id}")
    public Result<ComplaintVO> getById(@PathVariable Long id) {
        Complaint complaint = complaintService.getById(id);
        if (complaint == null) {
            return Result.error("投诉不存在");
        }
        
        ComplaintVO vo = BeanCopyUtil.copy(complaint, ComplaintVO.class);
        
        // 设置业主信息
        Owner owner = ownerService.getById(complaint.getOwnerId());
        if (owner != null) {
            vo.setOwnerName(owner.getRealName());
            vo.setOwnerPhone(owner.getPhone());
        }
        
        // 设置处理人信息
        if (complaint.getHandleUserId() != null) {
            User handleUser = userService.getById(complaint.getHandleUserId());
            if (handleUser != null) {
                vo.setHandleUserName(handleUser.getRealName() != null ? handleUser.getRealName() : handleUser.getUsername());
            }
        }
        
        return Result.success(vo);
    }

    /**
     * 投诉统计
     */
    @GetMapping("/stats")
    public Result<Map<String, Object>> stats() {
        long totalCount = complaintService.count();
        long pendingCount = complaintService.count(new QueryWrapper<Complaint>().eq("status", "pending"));
        long processingCount = complaintService.count(new QueryWrapper<Complaint>().eq("status", "processing"));
        long completedCount = complaintService.count(new QueryWrapper<Complaint>().eq("status", "completed"));
        
        // 按类型统计
        long type1Count = complaintService.count(new QueryWrapper<Complaint>().eq("type", "设施损坏"));
        long type2Count = complaintService.count(new QueryWrapper<Complaint>().eq("type", "环境卫生"));
        long type3Count = complaintService.count(new QueryWrapper<Complaint>().eq("type", "噪音扰民"));
        long type4Count = complaintService.count(new QueryWrapper<Complaint>().eq("type", "服务态度"));
        long type5Count = complaintService.count(new QueryWrapper<Complaint>().eq("type", "安全隐患"));
        long type6Count = complaintService.count(new QueryWrapper<Complaint>().eq("type", "其他"));
        
        Map<String, Object> result = new HashMap<>();
        result.put("totalCount", totalCount);
        result.put("pendingCount", pendingCount);
        result.put("processingCount", processingCount);
        result.put("completedCount", completedCount);
        
        // 类型统计
        Map<String, Long> typeStats = new HashMap<>();
        typeStats.put("设施损坏", type1Count);
        typeStats.put("环境卫生", type2Count);
        typeStats.put("噪音扰民", type3Count);
        typeStats.put("服务态度", type4Count);
        typeStats.put("安全隐患", type5Count);
        typeStats.put("其他", type6Count);
        result.put("typeStats", typeStats);
        
        return Result.success(result);
    }
}


