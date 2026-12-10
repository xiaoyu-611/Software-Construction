package com.example.javaschoolresourcemanagement.entity;

/**
 * 用户预约统计 DTO（仅用于传输统计结果，不持久化）
 * <p>
 * 由 ReserveService 按 applicantUsername 分组聚合生成。
 */
public class UserStatDTO {

    /** 申请人用户名 */
    private String applicantUsername;
    /** 总提交数 */
    private long totalApplyCount;
    /** 审核通过数 */
    private long passCount;
    /** 驳回数 */
    private long rejectCount;

    public UserStatDTO() {
    }

    public UserStatDTO(String applicantUsername, long totalApplyCount, long passCount, long rejectCount) {
        this.applicantUsername = applicantUsername;
        this.totalApplyCount = totalApplyCount;
        this.passCount = passCount;
        this.rejectCount = rejectCount;
    }

    public String getApplicantUsername() { return applicantUsername; }
    public void setApplicantUsername(String applicantUsername) { this.applicantUsername = applicantUsername; }

    public long getTotalApplyCount() { return totalApplyCount; }
    public void setTotalApplyCount(long totalApplyCount) { this.totalApplyCount = totalApplyCount; }

    public long getPassCount() { return passCount; }
    public void setPassCount(long passCount) { this.passCount = passCount; }

    public long getRejectCount() { return rejectCount; }
    public void setRejectCount(long rejectCount) { this.rejectCount = rejectCount; }

    @Override
    public String toString() {
        return "entity.UserStatDTO{" +
                "applicantUsername='" + applicantUsername + '\'' +
                ", totalApplyCount=" + totalApplyCount +
                ", passCount=" + passCount +
                ", rejectCount=" + rejectCount +
                '}';
    }
}
