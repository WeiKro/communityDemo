package com.community.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 仪表盘统计数据DTO
 */
@Data
public class DashboardStatsDTO {

    /**
     * 业主总数
     */
    private Long ownerCount;

    /**
     * 房屋总数
     */
    private Long houseCount;

    /**
     * 本月缴费金额
     */
    private BigDecimal monthlyPayment;

    /**
     * 待处理投诉数
     */
    private Long pendingComplaintCount;

    /**
     * 楼栋总数
     */
    private Long buildingCount;

    /**
     * 本月新增投诉数
     */
    private Long monthlyComplaintCount;

    /**
     * 本月新增公告数
     */
    private Long monthlyNoticeCount;

    /**
     * 已缴费账单数（本月）
     */
    private Long paidBillCount;

    /**
     * 未缴费账单数（本月）
     */
    private Long unpaidBillCount;
}

