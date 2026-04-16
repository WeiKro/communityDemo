package com.community.enums;

/**
 * 通知类型枚举
 */
public enum NotificationType {
    COMPLAINT("投诉相关"),
    BILL("账单相关"),
    NOTICE("公告相关"),
    SYSTEM("系统通知");

    private final String description;

    NotificationType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}

