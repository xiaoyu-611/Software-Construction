package com.example.javaschoolresourcemanagement.entity;

public enum ReserveStatus {
    PENDING("待审核"),
    PASS("已通过"),
    REJECT("已驳回"),
    CANCEL("已取消");

    private final String label;
    ReserveStatus(String label) { this.label = label; }
    public String getLabel() { return label; }
}