package com.example.javaschoolresourcemanagement.entity;

/**
 * 资源预约统计 DTO（仅用于传输统计结果，不持久化、不落文件）
 * <p>
 * 由 ReserveService 通过 Stream 分组聚合生成，View 只负责把它渲染成报表。
 */
public class ResourceStatDTO {

    /** 资源编号 */
    private String resourceId;
    /** 资源名称（资源被删除时填「资源已删除」） */
    private String resourceName;
    /** 总预约申请次数（待审核 + 通过 + 驳回 + 取消） */
    private long totalApplyCount;
    /** 审核通过次数 */
    private long passCount;
    /** 驳回次数 */
    private long rejectCount;
    /** 取消次数 */
    private long cancelCount;
    /** 通过率 = 通过次数 / 总申请次数；总申请为 0 时取 0 */
    private double passRate;

    public ResourceStatDTO() {
    }

    public ResourceStatDTO(String resourceId, String resourceName, long totalApplyCount,
                           long passCount, long rejectCount, long cancelCount, double passRate) {
        this.resourceId = resourceId;
        this.resourceName = resourceName;
        this.totalApplyCount = totalApplyCount;
        this.passCount = passCount;
        this.rejectCount = rejectCount;
        this.cancelCount = cancelCount;
        this.passRate = passRate;
    }

    public String getResourceId() { return resourceId; }
    public void setResourceId(String resourceId) { this.resourceId = resourceId; }

    public String getResourceName() { return resourceName; }
    public void setResourceName(String resourceName) { this.resourceName = resourceName; }

    public long getTotalApplyCount() { return totalApplyCount; }
    public void setTotalApplyCount(long totalApplyCount) { this.totalApplyCount = totalApplyCount; }

    public long getPassCount() { return passCount; }
    public void setPassCount(long passCount) { this.passCount = passCount; }

    public long getRejectCount() { return rejectCount; }
    public void setRejectCount(long rejectCount) { this.rejectCount = rejectCount; }

    public long getCancelCount() { return cancelCount; }
    public void setCancelCount(long cancelCount) { this.cancelCount = cancelCount; }

    public double getPassRate() { return passRate; }
    public void setPassRate(double passRate) { this.passRate = passRate; }

    @Override
    public String toString() {
        return "entity.ResourceStatDTO{" +
                "resourceId='" + resourceId + '\'' +
                ", resourceName='" + resourceName + '\'' +
                ", totalApplyCount=" + totalApplyCount +
                ", passCount=" + passCount +
                ", rejectCount=" + rejectCount +
                ", cancelCount=" + cancelCount +
                ", passRate=" + passRate +
                '}';
    }
}
