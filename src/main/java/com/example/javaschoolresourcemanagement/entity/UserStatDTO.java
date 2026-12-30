package com.example.javaschoolresourcemanagement.entity;

/**
 * 用户预约统计 DTO（仅用于传输统计结果，不持久化）
 * <p>
 * 由 ReserveService 按 applicantUsername 分组聚合生成；计数字段按规范使用包装类型。
 *
 * @author 12421
 */
@SuppressWarnings("unused")
public class UserStatDTO {

    /** 申请人用户名 */
    private String applicantUsername;

    /** 总提交数 */
    private Long totalApplyCount;

    /** 审核通过数 */
    private Long passCount;

    /** 驳回数 */
    private Long rejectCount;

    /** 无参构造，供反射/JSP EL 使用 */
    public UserStatDTO() {
    }

    /**
     * 全参构造，由统计管道一次性填好所有字段。
     *
     * @param applicantUsername 申请人用户名
     * @param totalApplyCount   总提交数
     * @param passCount         审核通过数
     * @param rejectCount       驳回数
     */
    public UserStatDTO(String applicantUsername, long totalApplyCount, long passCount, long rejectCount) {
        this.applicantUsername = applicantUsername;
        this.totalApplyCount = totalApplyCount;
        this.passCount = passCount;
        this.rejectCount = rejectCount;
    }

    /**
     * @return 申请人用户名
     */
    public String getApplicantUsername() {
        return applicantUsername;
    }

    /**
     * @param applicantUsername 申请人用户名
     */
    public void setApplicantUsername(String applicantUsername) {
        this.applicantUsername = applicantUsername;
    }

    /**
     * @return 总提交数
     */
    public Long getTotalApplyCount() {
        return totalApplyCount;
    }

    /**
     * @param totalApplyCount 总提交数
     */
    public void setTotalApplyCount(Long totalApplyCount) {
        this.totalApplyCount = totalApplyCount;
    }

    /**
     * @return 审核通过数
     */
    public Long getPassCount() {
        return passCount;
    }

    /**
     * @param passCount 审核通过数
     */
    public void setPassCount(Long passCount) {
        this.passCount = passCount;
    }

    /**
     * @return 驳回数
     */
    public Long getRejectCount() {
        return rejectCount;
    }

    /**
     * @param rejectCount 驳回数
     */
    public void setRejectCount(Long rejectCount) {
        this.rejectCount = rejectCount;
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "{"
                + "applicantUsername='" + applicantUsername + '\''
                + ", totalApplyCount=" + totalApplyCount
                + ", passCount=" + passCount
                + ", rejectCount=" + rejectCount
                + '}';
    }
}
