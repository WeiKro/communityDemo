package com.community.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 账单DTO
 */
@Data
public class BillDTO implements Serializable {
    
    private static final long serialVersionUID = 1L;

    /**
     * 账单ID（修改时需要）
     */
    private Long id;

    /**
     * 房产ID
     */
    private Long houseId;

    /**
     * 业主ID
     */
    private Long ownerId;

    /**
     * 费用类型ID
     */
    private Long feeTypeId;

    /**
     * 金额（可以前端传入，也可以后端自动计算）
     */
    private BigDecimal amount;

    /**
     * 用量（吨/度/平方米等）
     */
    private BigDecimal usage;

    /**
     * 单位（吨/度/平方米等）
     */
    private String unit;

    /**
     * 账期
     */
    private String billingPeriod;

    /**
     * 应缴日期
     */
    private LocalDate dueDate;

    /**
     * 状态：0-未缴，1-已缴
     */
    private Integer status;

    /**
     * 缴费时间
     */
    private LocalDateTime payTime;

    /**
     * 缴费方式
     */
    private String payMethod;

    /**
     * 备注
     */
    private String remark;

    /**
     * 是否发送通知
     */
    private Boolean sendNotification;
}

