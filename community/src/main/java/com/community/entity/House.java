package com.community.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 房屋实体类
 */
@Data
@TableName("house")
public class House implements Serializable {
    
    private static final long serialVersionUID = 1L;

    /**
     * 房屋ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 所属楼栋ID
     */
    @TableField("building_id")
    private Long buildingId;

    /**
     * 单元号
     */
    @TableField("unit")
    private String unit;

    /**
     * 楼层
     */
    @TableField("floor")
    private String floor;

    /**
     * 房号
     */
    @TableField("room_number")
    private String roomNumber;

    /**
     * 户型
     */
    @TableField("house_type")
    private String houseType;

    /**
     * 建筑面积
     */
    @TableField("area")
    private BigDecimal area;

    /**
     * 业主ID
     */
    @TableField("owner_id")
    private Long ownerId;

    /**
     * 状态：1-正常
     */
    @TableField("status")
    private Integer status;

    /**
     * 创建时间
     */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}

