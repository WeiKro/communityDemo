package com.community.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.community.entity.ComplaintEvaluation;

/**
 * 投诉评价 Service
 */
public interface IComplaintEvaluationService extends IService<ComplaintEvaluation> {
    
    /**
     * 根据投诉ID获取评价
     */
    ComplaintEvaluation getByComplaintId(Long complaintId);
    
    /**
     * 添加或更新评价
     */
    boolean saveOrUpdateEvaluation(ComplaintEvaluation evaluation);
}

