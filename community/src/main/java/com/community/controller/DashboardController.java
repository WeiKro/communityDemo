package com.community.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.community.common.Result;
import com.community.dto.DashboardStatsDTO;
import com.community.dto.OwnerDashboardDTO;
import com.community.entity.*;
import com.community.service.*;
import com.community.utils.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 仪表盘控制器
 */
@RestController
@RequestMapping("/dashboard")
public class DashboardController {

    @Autowired
    private IOwnerService ownerService;

    @Autowired
    private IHouseService houseService;

    @Autowired
    private IBillService billService;

    @Autowired
    private IComplaintService complaintService;

    @Autowired
    private IBuildingService buildingService;

    @Autowired
    private INoticeService noticeService;

    @Autowired
    private IUserService userService;

    @Autowired
    private IComplaintEvaluationService complaintEvaluationService;

    /**
     * 获取仪表盘统计数据
     */
    @GetMapping("/stats")
    public Result<DashboardStatsDTO> getStats(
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
                return Result.error(403, "无权限访问");
            }

            DashboardStatsDTO stats = new DashboardStatsDTO();

            // 1. 业主总数
            long ownerCount = ownerService.count();
            stats.setOwnerCount(ownerCount);

            // 2. 房屋总数
            long houseCount = houseService.count();
            stats.setHouseCount(houseCount);

            // 3. 楼栋总数
            long buildingCount = buildingService.count();
            stats.setBuildingCount(buildingCount);

            // 4. 本月缴费金额（已缴费的账单）
            YearMonth currentMonth = YearMonth.now();
            LocalDateTime monthStart = currentMonth.atDay(1).atStartOfDay();
            LocalDateTime monthEnd = currentMonth.atEndOfMonth().atTime(23, 59, 59);
            
            QueryWrapper<Bill> paidBillWrapper = new QueryWrapper<>();
            paidBillWrapper.eq("status", 1)  // 1-已缴
                          .between("pay_time", monthStart, monthEnd);
            List<Bill> paidBills = billService.list(paidBillWrapper);
            
            BigDecimal monthlyPayment = paidBills.stream()
                    .map(Bill::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            stats.setMonthlyPayment(monthlyPayment);

            // 5. 已缴费账单数（本月）
            stats.setPaidBillCount((long) paidBills.size());

            // 6. 未缴费账单数（本月）
            QueryWrapper<Bill> unpaidBillWrapper = new QueryWrapper<>();
            unpaidBillWrapper.eq("status", 0)  // 0-未缴
                            .between("create_time", monthStart, monthEnd);
            long unpaidBillCount = billService.count(unpaidBillWrapper);
            stats.setUnpaidBillCount(unpaidBillCount);

            // 7. 待处理投诉数
            QueryWrapper<Complaint> pendingComplaintWrapper = new QueryWrapper<>();
            pendingComplaintWrapper.eq("status", "pending");  // pending - 待处理
            long pendingComplaintCount = complaintService.count(pendingComplaintWrapper);
            stats.setPendingComplaintCount(pendingComplaintCount);

            // 8. 本月新增投诉数
            QueryWrapper<Complaint> monthlyComplaintWrapper = new QueryWrapper<>();
            monthlyComplaintWrapper.between("create_time", monthStart, monthEnd);
            long monthlyComplaintCount = complaintService.count(monthlyComplaintWrapper);
            stats.setMonthlyComplaintCount(monthlyComplaintCount);

            // 9. 本月新增公告数
            QueryWrapper<Notice> monthlyNoticeWrapper = new QueryWrapper<>();
            monthlyNoticeWrapper.between("publish_time", monthStart, monthEnd);
            long monthlyNoticeCount = noticeService.count(monthlyNoticeWrapper);
            stats.setMonthlyNoticeCount(monthlyNoticeCount);

            return Result.success(stats);
            
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取统计数据失败：" + e.getMessage());
        }
    }

    /**
     * 获取最近的投诉列表
     */
    @GetMapping("/recent-complaints")
    public Result<List<Complaint>> getRecentComplaints(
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
                return Result.error(403, "无权限访问");
            }

            QueryWrapper<Complaint> queryWrapper = new QueryWrapper<>();
            queryWrapper.orderByDesc("create_time").last("LIMIT 5");
            
            List<Complaint> complaints = complaintService.list(queryWrapper);
            return Result.success(complaints);
            
        } catch (Exception e) {
            return Result.error("获取最近投诉失败：" + e.getMessage());
        }
    }

    /**
     * 获取最近的公告列表
     */
    @GetMapping("/recent-notices")
    public Result<List<Notice>> getRecentNotices(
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
                return Result.error(403, "无权限访问");
            }

            QueryWrapper<Notice> queryWrapper = new QueryWrapper<>();
            queryWrapper.orderByDesc("publish_time").last("LIMIT 5");
            
            List<Notice> notices = noticeService.list(queryWrapper);
            return Result.success(notices);
            
        } catch (Exception e) {
            return Result.error("获取最近公告失败：" + e.getMessage());
        }
    }

    /**
     * 获取投诉状态统计
     */
    @GetMapping("/complaint-stats")
    public Result<Map<String, Long>> getComplaintStats(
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
                return Result.error(403, "无权限访问");
            }

            Map<String, Long> stats = new HashMap<>();
            
            // 待处理 (pending)
            QueryWrapper<Complaint> pendingWrapper = new QueryWrapper<>();
            pendingWrapper.eq("status", "pending");
            stats.put("待处理", complaintService.count(pendingWrapper));
            
            // 处理中 (processing)
            QueryWrapper<Complaint> processingWrapper = new QueryWrapper<>();
            processingWrapper.eq("status", "processing");
            stats.put("处理中", complaintService.count(processingWrapper));
            
            // 已完成 (completed)
            QueryWrapper<Complaint> completedWrapper = new QueryWrapper<>();
            completedWrapper.eq("status", "completed");
            stats.put("已完成", complaintService.count(completedWrapper));
            
            return Result.success(stats);
            
        } catch (Exception e) {
            return Result.error("获取投诉统计失败：" + e.getMessage());
        }
    }

    /**
     * 获取业主仪表盘统计数据
     */
    @GetMapping("/owner-stats")
    public Result<OwnerDashboardDTO> getOwnerStats(
            @RequestHeader(value = "Authorization", required = false) String token) {
        
        try {
            // 验证用户登录
            if (token == null || token.trim().isEmpty()) {
                return Result.error(401, "用户未登录");
            }
            
            String actualToken = token.replace("Bearer ", "").trim();
            Long userId = JwtUtil.getUserId(actualToken);
            
            if (userId == null) {
                return Result.error(401, "token无效");
            }

            User user = userService.getById(userId);
            if (user == null) {
                return Result.error(401, "用户不存在");
            }

            // 获取业主信息
            QueryWrapper<Owner> ownerWrapper = new QueryWrapper<>();
            ownerWrapper.eq("user_id", userId);
            Owner owner = ownerService.getOne(ownerWrapper);
            
            if (owner == null) {
                return Result.error(403, "当前用户不是业主");
            }

            OwnerDashboardDTO stats = new OwnerDashboardDTO();

            // 1. 待缴账单数
            QueryWrapper<Bill> unpaidBillWrapper = new QueryWrapper<>();
            unpaidBillWrapper.eq("owner_id", owner.getId())
                            .eq("status", 0);  // 0-未缴
            long unpaidBillCount = billService.count(unpaidBillWrapper);
            stats.setUnpaidBillCount(unpaidBillCount);

            // 2. 待评价投诉数（已完成但未评价的）
            // 先获取该业主所有已完成的投诉
            QueryWrapper<Complaint> completedWrapper = new QueryWrapper<>();
            completedWrapper.eq("owner_id", owner.getId())
                           .eq("status", "completed");  // completed - 已完成
            List<Complaint> completedComplaints = complaintService.list(completedWrapper);
            
            // 统计未评价的数量
            long unevaluatedCount = 0;
            for (Complaint complaint : completedComplaints) {
                QueryWrapper<ComplaintEvaluation> evaluationWrapper = new QueryWrapper<>();
                evaluationWrapper.eq("complaint_id", complaint.getId());
                long evaluationCount = complaintEvaluationService.count(evaluationWrapper);
                if (evaluationCount == 0) {
                    unevaluatedCount++;
                }
            }
            stats.setUnevaluatedComplaintCount(unevaluatedCount);

            return Result.success(stats);
            
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取统计数据失败：" + e.getMessage());
        }
    }
}

