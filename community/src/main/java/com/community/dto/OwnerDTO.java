package com.community.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 业主DTO
 */
@Data
public class OwnerDTO implements Serializable {
    
    private static final long serialVersionUID = 1L;

    /**
     * 业主ID（修改时需要）
     */
    private Long id;

    /**
     * 关联用户ID
     */
    private Long userId;

    /**
     * 姓名
     */
    private String realName;

    /**
     * 性别
     */
    private String gender;

    /**
     * 身份证号
     */
    private String idCard;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 状态
     */
    private Integer status;
}

