package com.community.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.community.common.Result;
import com.community.entity.Complaint;
import com.community.entity.ComplaintEvaluation;
import com.community.entity.Owner;
import com.community.service.IComplaintEvaluationService;
import com.community.service.IComplaintService;
import com.community.service.IOwnerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 投诉评价控制器
 */
@RestController
@RequestMapping("/complaintEvaluation")
public class ComplaintEvaluationController {

    @Autowired
    private IComplaintEvaluationService complaintEvaluationService;
    
    @Autowired
    private IComplaintService complaintService;
    
    @Autowired
    private IOwnerService ownerService;

    /**
     * 根据评价ID获取评价详情
     */
    @GetMapping("/getById/{id}")
    public Result getById(@PathVariable Long id) {
        ComplaintEvaluation evaluation = complaintEvaluationService.getById(id);
        if (evaluation == null) {
            return Result.error("评价不存在");
        }
        return Result.success(evaluation);
    }

    /**
     * 根据投诉ID获取评价
     */
    @GetMapping("/getByComplaintId/{complaintId}")
    public Result getByComplaintId(@PathVariable Long complaintId) {
        ComplaintEvaluation evaluation = complaintEvaluationService.getByComplaintId(complaintId);
        return Result.success(evaluation);
    }

    /**
     * 提交评价
     */
    @PostMapping("/submit")
    public Result submit(@RequestBody ComplaintEvaluation evaluation) {
        // 验证评分范围
        if (evaluation.getRating() == null || evaluation.getRating() < 1 || evaluation.getRating() > 5) {
            return Result.error("评分必须在1-5之间");
        }
        
        if (evaluation.getComplaintId() == null) {
            return Result.error("投诉ID不能为空");
        }
        
        boolean success = complaintEvaluationService.saveOrUpdateEvaluation(evaluation);
        if (success) {
            return Result.success("评价提交成功");
        } else {
            return Result.error("评价提交失败");
        }
    }

    /**
     * 删除评价
     */
    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Long id) {
        boolean success = complaintEvaluationService.removeById(id);
        if (success) {
            return Result.success("删除成功");
        } else {
            return Result.error("删除失败");
        }
    }

    /**
     * 评价统计
     */
    @GetMapping("/statistics")
    public Result statistics() {
        Map<String, Object> stats = new HashMap<>();
        
        // 总评价数
        long total = complaintEvaluationService.count();
        stats.put("total", total);
        
        // 平均评分
        List<ComplaintEvaluation> allEvaluations = complaintEvaluationService.list();
        double avgRating = 0;
        if (!allEvaluations.isEmpty()) {
            avgRating = allEvaluations.stream()
                    .mapToInt(ComplaintEvaluation::getRating)
                    .average()
                    .orElse(0);
        }
        stats.put("avgRating", Math.round(avgRating * 10) / 10.0);
        
        // 满意度（4星及以上）
        long satisfiedCount = allEvaluations.stream()
                .filter(e -> e.getRating() >= 4)
                .count();
        double satisfactionRate = total > 0 ? (satisfiedCount * 100.0 / total) : 0;
        stats.put("satisfactionRate", Math.round(satisfactionRate * 10) / 10.0);
        
        // 待评价投诉数（已完成但未评价）
        long completedCount = complaintService.count(
                new LambdaQueryWrapper<Complaint>().eq(Complaint::getStatus, "completed")
        );
        long pendingEvaluation = completedCount - total;
        stats.put("pendingEvaluation", Math.max(0, pendingEvaluation));
        
        // 评分分布
        Map<Integer, Long> ratingDistribution = new HashMap<>();
        for (int i = 1; i <= 5; i++) {
            final int rating = i;
            long count = allEvaluations.stream()
                    .filter(e -> e.getRating() == rating)
                    .count();
            ratingDistribution.put(i, count);
        }
        stats.put("ratingDistribution", ratingDistribution);
        
        return Result.success(stats);
    }

    /**
     * 评价列表（分页）
     */
    @GetMapping("/list")
    public Result list(@RequestParam(defaultValue = "1") Integer page,
                      @RequestParam(defaultValue = "10") Integer size,
                      @RequestParam(required = false) Integer rating) {
        Page<ComplaintEvaluation> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<ComplaintEvaluation> queryWrapper = new LambdaQueryWrapper<>();
        
        // 按评分筛选
        if (rating != null && rating > 0) {
            queryWrapper.eq(ComplaintEvaluation::getRating, rating);
        }
        
        // 按创建时间倒序
        queryWrapper.orderByDesc(ComplaintEvaluation::getCreateTime);
        
        Page<ComplaintEvaluation> result = complaintEvaluationService.page(pageParam, queryWrapper);
        
        // 补充投诉信息和业主信息
        List<Map<String, Object>> records = result.getRecords().stream().map(evaluation -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", evaluation.getId());
            map.put("complaintId", evaluation.getComplaintId());
            map.put("rating", evaluation.getRating());
            map.put("comment", evaluation.getComment());
            map.put("createTime", evaluation.getCreateTime());
            
            // 获取投诉信息
            Complaint complaint = complaintService.getById(evaluation.getComplaintId());
            if (complaint != null) {
                map.put("complaintTitle", complaint.getTitle());
                
                // 获取业主信息
                Owner owner = ownerService.getById(complaint.getOwnerId());
                if (owner != null) {
                    map.put("ownerName", owner.getRealName());
                }
            }
            
            return map;
        }).collect(Collectors.toList());
        
        Map<String, Object> data = new HashMap<>();
        data.put("records", records);
        data.put("total", result.getTotal());
        data.put("current", result.getCurrent());
        data.put("size", result.getSize());
        
        return Result.success(data);
    }
}

