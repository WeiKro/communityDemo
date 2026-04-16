package com.community.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 费用类型VO
 */
@Data
public class FeeTypeVO implements Serializable {
    
    private static final long serialVersionUID = 1L;

    /**
     * 费用类型ID
     */
    private Long id;

    /**
     * 费用名称
     */
    private String name;

    /**
     * 单价
     */
    private BigDecimal unitPrice;

    /**
     * 说明
     */
    private String description;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}

