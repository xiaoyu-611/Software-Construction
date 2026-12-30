package com.example.javaschoolresourcemanagement.entity;

import java.time.LocalDateTime;

/**
 * 操作日志实体（任务 15 V4.2）
 * <p>
 * 纯数据载体：一条记录对应一次带 {@code @OperationLog} 注解的业务方法调用。
 * 由 LogAspect 组装、OperationLogDao 负责内存缓存与 operation_log.txt 持久化。
 *
 * @author 12421
 */
public class OperationLogRecord {

    /** 日志唯一编号 */
    private String logId;
    /** 操作人用户名；未登录场景（如登录失败）记录尝试登录的账号 */
    private String username;
    /** 操作发生时间 */
    private LocalDateTime operateTime;
    /** 被调用方法全限定名（类名.方法名） */
    private String methodFullName;
    /** 操作描述，取自注解 value */
    private String operationDesc;
    /** 方法入参序列化字符串 */
    private String params;
    /** 方法返回 Result 结果信息 */
    private String resultInfo;
    /** 异常信息；无异常时为空字符串 */
    private String exceptionMsg;

    public OperationLogRecord() {
    }

    public OperationLogRecord(String logId, String username, LocalDateTime operateTime,
                              String methodFullName, String operationDesc, String params,
                              String resultInfo, String exceptionMsg) {
        this.logId = logId;
        this.username = username;
        this.operateTime = operateTime;
        this.methodFullName = methodFullName;
        this.operationDesc = operationDesc;
        this.params = params;
        this.resultInfo = resultInfo;
        this.exceptionMsg = exceptionMsg;
    }

    public String getLogId() { return logId; }
    public void setLogId(String logId) { this.logId = logId; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public LocalDateTime getOperateTime() { return operateTime; }
    public void setOperateTime(LocalDateTime operateTime) { this.operateTime = operateTime; }

    public String getMethodFullName() { return methodFullName; }
    public void setMethodFullName(String methodFullName) { this.methodFullName = methodFullName; }

    public String getOperationDesc() { return operationDesc; }
    public void setOperationDesc(String operationDesc) { this.operationDesc = operationDesc; }

    public String getParams() { return params; }
    public void setParams(String params) { this.params = params; }

    public String getResultInfo() { return resultInfo; }
    public void setResultInfo(String resultInfo) { this.resultInfo = resultInfo; }

    public String getExceptionMsg() { return exceptionMsg; }
    public void setExceptionMsg(String exceptionMsg) { this.exceptionMsg = exceptionMsg; }

    @Override
    public String toString() {
        return "entity.OperationLogRecord{" +
                "logId='" + logId + '\'' +
                ", username='" + username + '\'' +
                ", operateTime=" + operateTime +
                ", methodFullName='" + methodFullName + '\'' +
                ", operationDesc='" + operationDesc + '\'' +
                ", params='" + params + '\'' +
                ", resultInfo='" + resultInfo + '\'' +
                ", exceptionMsg='" + exceptionMsg + '\'' +
                '}';
    }
}
