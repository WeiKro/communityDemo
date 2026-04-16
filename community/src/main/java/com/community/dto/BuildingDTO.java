package com.community.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 楼栋数据传输对象
 */
@Data
public class BuildingDTO implements Serializable {
    
    private static final long serialVersionUID = 1L;

    /**
     * 楼栋ID（更新时使用）
     */
    private Long id;

    /**
     * 楼栋名称
     */
    private String name;

    /**
     * 总楼层数
     */
    private Integer totalFloors;

    /**
     * 总单元数
     */
    private Integer totalUnits;
}

