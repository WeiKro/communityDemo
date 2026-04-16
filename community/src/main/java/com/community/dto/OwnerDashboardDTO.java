package com.community.dto;

import lombok.Data;

/**
 * 业主仪表盘统计数据DTO
 */
@Data
public class OwnerDashboardDTO {

    /**
     * 待缴账单数
     */
    private Long unpaidBillCount;

    /**
     * 待评价投诉数
     */
    private Long unevaluatedComplaintCount;
}

