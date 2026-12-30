package com.example.javaschoolresourcemanagement.entity;

/**
 * 资源预约统计 DTO（仅用于传输统计结果，不持久化、不落文件）
 * <p>
 * 由 ReserveService 通过 Stream 分组聚合生成，View 只负责把它渲染成报表。
 * <p>
 * 纯数据载体：getter/setter 按 JavaBean 规范全量保留（供反射工具、JSP EL 使用），
 * 主流程未必逐个调用，因此整体抑制「未使用」提示；计数字段按规范使用包装类型。
 *
 * @author 12421
 */
@SuppressWarnings("unused")
public class ResourceStatDTO {

    /** 资源编号 */
    private String resourceId;

    /** 资源名称（资源被删除时填「资源已删除」） */
    private String resourceName;

    /** 总预约申请次数（待审核 + 通过 + 驳回 + 取消） */
    private Long totalApplyCount;

    /** 审核通过次数 */
    private Long passCount;

    /** 驳回次数 */
    private Long rejectCount;

    /** 取消次数 */
    private Long cancelCount;

    /** 通过率 = 通过次数 / 总申请次数；总申请为 0 时取 0 */
    private Double passRate;

    /** 无参构造，供反射/JSP EL 使用 */
    public ResourceStatDTO() {
    }

    /**
     * 全参构造，由统计管道一次性填好所有字段。
     *
     * @param resourceId      资源编号
     * @param resourceName    资源名称
     * @param totalApplyCount 总申请次数
     * @param passCount       通过次数
     * @param rejectCount     驳回次数
     * @param cancelCount     取消次数
     * @param passRate        通过率（0~1 之间的小数）
     */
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

    /**
     * @return 资源编号
     */
    public String getResourceId() {
        return resourceId;
    }

    /**
     * @param resourceId 资源编号
     */
    public void setResourceId(String resourceId) {
        this.resourceId = resourceId;
    }

    /**
     * @return 资源名称
     */
    public String getResourceName() {
        return resourceName;
    }

    /**
     * @param resourceName 资源名称
     */
    public void setResourceName(String resourceName) {
        this.resourceName = resourceName;
    }

    /**
     * @return 总申请次数
     */
    public Long getTotalApplyCount() {
        return totalApplyCount;
    }

    /**
     * @param totalApplyCount 总申请次数
     */
    public void setTotalApplyCount(Long totalApplyCount) {
        this.totalApplyCount = totalApplyCount;
    }

    /**
     * @return 通过次数
     */
    public Long getPassCount() {
        return passCount;
    }

    /**
     * @param passCount 通过次数
     */
    public void setPassCount(Long passCount) {
        this.passCount = passCount;
    }

    /**
     * @return 驳回次数
     */
    public Long getRejectCount() {
        return rejectCount;
    }

    /**
     * @param rejectCount 驳回次数
     */
    public void setRejectCount(Long rejectCount) {
        this.rejectCount = rejectCount;
    }

    /**
     * @return 取消次数
     */
    public Long getCancelCount() {
        return cancelCount;
    }

    /**
     * @param cancelCount 取消次数
     */
    public void setCancelCount(Long cancelCount) {
        this.cancelCount = cancelCount;
    }

    /**
     * @return 通过率（0~1 之间的小数）
     */
    public Double getPassRate() {
        return passRate;
    }

    /**
     * @param passRate 通过率（0~1 之间的小数）
     */
    public void setPassRate(Double passRate) {
        this.passRate = passRate;
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "{"
                + "resourceId='" + resourceId + '\''
                + ", resourceName='" + resourceName + '\''
                + ", totalApplyCount=" + totalApplyCount
                + ", passCount=" + passCount
                + ", rejectCount=" + rejectCount
                + ", cancelCount=" + cancelCount
                + ", passRate=" + passRate
                + '}';
    }
}
