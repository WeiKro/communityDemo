package com.community.vo;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 投诉VO
 */
@Data
public class ComplaintVO implements Serializable {
    
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long ownerId;
    private String ownerName;
    private String ownerPhone;
    private String title;
    private String type;
    private String content;
    private String images;
    private String status;
    private Long handleUserId;
    private String handleUserName;
    private String handleOpinion;
    private String handleResult;
    private LocalDateTime handleTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}

