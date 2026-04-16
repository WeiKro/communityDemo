package com.community.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 房屋数据传输对象
 */
@Data
public class HouseDTO implements Serializable {
    
    private static final long serialVersionUID = 1L;

    /**
     * 房屋ID（更新时使用）
     */
    private Long id;

    /**
     * 所属楼栋ID
     */
    private Long buildingId;

    /**
     * 单元号
     */
    private String unit;

    /**
     * 楼层
     */
    private String floor;

    /**
     * 房号
     */
    private String roomNumber;

    /**
     * 户型
     */
    private String houseType;

    /**
     * 建筑面积
     */
    private BigDecimal area;

    /**
     * 业主ID
     */
    private Long ownerId;

    /**
     * 状态：1-正常，0-禁用
     */
    private Integer status;
}

