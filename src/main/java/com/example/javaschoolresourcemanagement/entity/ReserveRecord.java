package com.example.javaschoolresourcemanagement.entity;

import com.example.javaschoolresourcemanagement.enums.ReserveStatus;

import java.time.LocalDateTime;

/**
 * 预约记录实体类，仅承载数据，无业务逻辑
 * <p>
 * 一条记录对应「某用户预约某资源的一段时间」，status 记录其生命周期状态，
 * 审核结果（rejectReason / auditTime）在状态流转时一并写入。
 * <p>
 * 纯数据载体：getter/setter 按 JavaBean 规范全量保留（供反射工具、JSP EL 使用），
 * 主流程未必逐个调用，因此整体抑制“未使用”提示。
 *
 * @author 12421
 */
@SuppressWarnings("unused")
public class ReserveRecord {
    private String recordId;
    private String resourceId;
    private String applicantUsername;
    private LocalDateTime applyTime;
    private LocalDateTime reserveStartTime;
    private LocalDateTime reserveEndTime;
    private ReserveStatus status;
    private String remark;
    /** 驳回原因，仅管理员审核驳回时写入 */
    private String rejectReason;
    /** 审核时间，管理员审核（通过/驳回）时自动回填 */
    private LocalDateTime auditTime;

    public ReserveRecord() {}

    /**
     * 兼容任务 9 的历史构造方式（不含驳回原因、审核时间）
     */
    public ReserveRecord(String recordId, String resourceId, String applicantUsername,
                         LocalDateTime applyTime, LocalDateTime reserveStartTime,
                         LocalDateTime reserveEndTime, ReserveStatus status, String remark) {
        this(recordId, resourceId, applicantUsername, applyTime, reserveStartTime,
                reserveEndTime, status, remark, "", null);
    }

    /**
     * 全参构造
     */
    public ReserveRecord(String recordId, String resourceId, String applicantUsername,
                         LocalDateTime applyTime, LocalDateTime reserveStartTime,
                         LocalDateTime reserveEndTime, ReserveStatus status, String remark,
                         String rejectReason, LocalDateTime auditTime) {
        this.recordId = recordId;
        this.resourceId = resourceId;
        this.applicantUsername = applicantUsername;
        this.applyTime = applyTime;
        this.reserveStartTime = reserveStartTime;
        this.reserveEndTime = reserveEndTime;
        this.status = status;
        this.remark = remark;
        this.rejectReason = rejectReason;
        this.auditTime = auditTime;
    }

    public String getRecordId() { return recordId; }
    public void setRecordId(String recordId) { this.recordId = recordId; }
    public String getResourceId() { return resourceId; }
    public void setResourceId(String resourceId) { this.resourceId = resourceId; }
    public String getApplicantUsername() { return applicantUsername; }
    public void setApplicantUsername(String applicantUsername) { this.applicantUsername = applicantUsername; }
    public LocalDateTime getApplyTime() { return applyTime; }
    public void setApplyTime(LocalDateTime applyTime) { this.applyTime = applyTime; }
    public LocalDateTime getReserveStartTime() { return reserveStartTime; }
    public void setReserveStartTime(LocalDateTime reserveStartTime) { this.reserveStartTime = reserveStartTime; }
    public LocalDateTime getReserveEndTime() { return reserveEndTime; }
    public void setReserveEndTime(LocalDateTime reserveEndTime) { this.reserveEndTime = reserveEndTime; }
    public ReserveStatus getStatus() { return status; }
    public void setStatus(ReserveStatus status) { this.status = status; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
    public String getRejectReason() { return rejectReason; }
    public void setRejectReason(String rejectReason) { this.rejectReason = rejectReason; }
    public LocalDateTime getAuditTime() { return auditTime; }
    public void setAuditTime(LocalDateTime auditTime) { this.auditTime = auditTime; }

    @Override
    public String toString() {
        return "entity.ReserveRecord{" +
                "recordId='" + recordId + '\'' +
                ", resourceId='" + resourceId + '\'' +
                ", applicantUsername='" + applicantUsername + '\'' +
                ", applyTime=" + applyTime +
                ", reserveStartTime=" + reserveStartTime +
                ", reserveEndTime=" + reserveEndTime +
                ", status=" + status +
                ", remark='" + remark + '\'' +
                ", rejectReason='" + rejectReason + '\'' +
                ", auditTime=" + auditTime +
                '}';
    }
}
