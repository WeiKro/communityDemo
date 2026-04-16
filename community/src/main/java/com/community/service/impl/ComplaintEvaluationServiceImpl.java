package com.community.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.community.entity.ComplaintEvaluation;
import com.community.mapper.ComplaintEvaluationMapper;
import com.community.service.IComplaintEvaluationService;
import org.springframework.stereotype.Service;

/**
 * 投诉评价 Service 实现
 */
@Service
public class ComplaintEvaluationServiceImpl extends ServiceImpl<ComplaintEvaluationMapper, ComplaintEvaluation> 
        implements IComplaintEvaluationService {
    
    @Override
    public ComplaintEvaluation getByComplaintId(Long complaintId) {
        LambdaQueryWrapper<ComplaintEvaluation> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ComplaintEvaluation::getComplaintId, complaintId);
        return this.getOne(queryWrapper);
    }
    
    @Override
    public boolean saveOrUpdateEvaluation(ComplaintEvaluation evaluation) {
        ComplaintEvaluation existing = getByComplaintId(evaluation.getComplaintId());
        if (existing != null) {
            evaluation.setId(existing.getId());
            return this.updateById(evaluation);
        } else {
            return this.save(evaluation);
        }
    }
}

