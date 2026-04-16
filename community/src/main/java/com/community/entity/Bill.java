package com.community.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 账单实体类
 */
@Data
@TableName("bill")
public class Bill implements Serializable {
    
    private static final long serialVersionUID = 1L;

    /**
     * 账单ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 房产ID
     */
    @TableField("house_id")
    private Long houseId;

    /**
     * 业主ID
     */
    @TableField("owner_id")
    private Long ownerId;

    /**
     * 费用类型ID
     */
    @TableField("fee_type_id")
    private Long feeTypeId;

    /**
     * 金额
     */
    @TableField("amount")
    private BigDecimal amount;

    /**
     * 用量（吨/度/平方米等）
     */
    @TableField("`usage`")
    private BigDecimal usage;

    /**
     * 单位（吨/度/平方米等）
     */
    @TableField("`unit`")
    private String unit;

    /**
     * 账期
     */
    @TableField("billing_period")
    private String billingPeriod;

    /**
     * 应缴日期
     */
    @TableField("due_date")
    private LocalDate dueDate;

    /**
     * 状态：0-未缴，1-已缴
     */
    @TableField("status")
    private Integer status;

    /**
     * 缴费时间
     */
    @TableField("pay_time")
    private LocalDateTime payTime;

    /**
     * 缴费方式
     */
    @TableField("pay_method")
    private String payMethod;

    /**
     * 备注
     */
    @TableField("remark")
    private String remark;

    /**
     * 创建时间
     */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}

