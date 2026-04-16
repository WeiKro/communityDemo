package com.community.vo;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 楼栋视图对象
 */
@Data
public class BuildingVO implements Serializable {
    
    private static final long serialVersionUID = 1L;

    /**
     * 楼栋ID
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

    /**
     * 房屋数量
     */
    private Integer houseCount;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}

