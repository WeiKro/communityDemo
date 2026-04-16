package com.community.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 公告DTO
 */
@Data
public class NoticeDTO implements Serializable {
    
    private static final long serialVersionUID = 1L;

    private Long id;
    private String title;
    private String content;
    private Long publisherId;
    private Integer isTop;
    private Boolean sendNotification; // 是否发送通知
}

