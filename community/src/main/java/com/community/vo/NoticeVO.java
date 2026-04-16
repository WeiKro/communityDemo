package com.community.vo;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 公告VO
 */
@Data
public class NoticeVO implements Serializable {
    
    private static final long serialVersionUID = 1L;

    private Long id;
    private String title;
    private String content;
    private Long publisherId;
    private String publisherName;
    private Integer isTop;
    private LocalDateTime publishTime;
    private LocalDateTime updateTime;
}

