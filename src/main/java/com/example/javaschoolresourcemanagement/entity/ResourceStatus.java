package com.example.javaschoolresourcemanagement.entity;

/**
 * 资源状态枚举
 */
public enum ResourceStatus {
    AVAILABLE("可预约"),
    OCCUPIED("占用"),
    DISABLED("停用");

    private final String label;

    ResourceStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}