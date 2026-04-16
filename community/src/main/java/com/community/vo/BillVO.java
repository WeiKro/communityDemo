package com.community.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 账单VO
 */
@Data
public class BillVO implements Serializable {
    
    private static final long serialVersionUID = 1L;

    /**
     * 账单ID
     */
    private Long id;

    /**
     * 房产ID
     */
    private Long houseId;

    /**
     * 房屋地址（冗余字段，方便前端显示）
     */
    private String houseAddress;

    /**
     * 业主ID
     */
    private Long ownerId;

    /**
     * 业主姓名（冗余字段，方便前端显示）
     */
    private String ownerName;

    /**
     * 费用类型ID
     */
    private Long feeTypeId;

    /**
     * 费用类型名称（冗余字段，方便前端显示）
     */
    private String feeTypeName;

    /**
     * 金额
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
     * 创建时间
     */
    private LocalDateTime createTime;
}

