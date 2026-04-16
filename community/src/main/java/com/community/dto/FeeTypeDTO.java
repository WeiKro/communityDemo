package com.community.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 费用类型DTO
 */
@Data
public class FeeTypeDTO implements Serializable {
    
    private static final long serialVersionUID = 1L;

    /**
     * 费用类型ID（修改时需要）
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
}

