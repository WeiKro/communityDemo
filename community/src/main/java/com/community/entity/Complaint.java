package com.community.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 投诉实体类
 */
@Data
@TableName("complaint")
public class Complaint implements Serializable {
    
    private static final long serialVersionUID = 1L;

    /**
     * 投诉ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 投诉人（业主ID）
     */
    @TableField("owner_id")
    private Long ownerId;

    /**
     * 投诉标题
     */
    @TableField("title")
    private String title;

    /**
     * 投诉类型
     */
    @TableField("type")
    private String type;

    /**
     * 投诉内容
     */
    @TableField("content")
    private String content;

    /**
     * 图片
     */
    @TableField("images")
    private String images;

    /**
     * 状态：pending-待处理，processing-处理中，completed-已完成
     */
    @TableField("status")
    private String status;

    /**
     * 处理人（用户ID）
     */
    @TableField("handle_user_id")
    private Long handleUserId;

    /**
     * 受理意见
     */
    @TableField("handle_opinion")
    private String handleOpinion;

    /**
     * 处理结果
     */
    @TableField("handle_result")
    private String handleResult;

    /**
     * 处理时间
     */
    @TableField("handle_time")
    private LocalDateTime handleTime;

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

