package com.community.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 用户DTO
 */
@Data
public class UserDTO implements Serializable {
    
    private static final long serialVersionUID = 1L;

    /**
     * 用户ID（修改时需要）
     */
    private Long id;

    /**
     * 登录账号
     */
    private String username;

    /**
     * 密码
     */
    private String password;

    /**
     * 角色
     */
    private String role;

    /**
     * 真实姓名
     */
    private String realName;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 状态
     */
    private Integer status;
}

