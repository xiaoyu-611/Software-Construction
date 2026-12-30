package com.example.javaschoolresourcemanagement.enums;

/**
 * 资源状态枚举
 *
 * @author 12421
 */
public enum ResourceStatus {

    /** 可预约：资源空闲，学生可以提交预约 */
    AVAILABLE("可预约"),

    /** 占用：已有通过的预约，暂不对外发放 */
    OCCUPIED("占用"),

    /** 停用：管理员手动下线，任何人不可预约 */
    DISABLED("停用");

    /** 中文显示名，直接用于界面与日志 */
    private final String label;

    ResourceStatus(String label) {
        this.label = label;
    }

    /**
     * @return 中文显示名
     */
    public String getLabel() {
        return label;
    }
}
