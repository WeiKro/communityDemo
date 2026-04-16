package com.community.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 投诉DTO
 */
@Data
public class ComplaintDTO implements Serializable {
    
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long ownerId;
    private String title;
    private String type;
    private String content;
    private String images;
    private String status;
    private Long handleUserId;
    private String handleOpinion;
    private String handleResult;
}

