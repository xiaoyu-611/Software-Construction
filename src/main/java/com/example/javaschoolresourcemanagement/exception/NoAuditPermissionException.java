package com.example.javaschoolresourcemanagement.exception;

import com.example.javaschoolresourcemanagement.common.BusinessException;

import java.io.Serial;

/**
 * 无权审核异常
 * 学生或未登录用户尝试执行管理员审核操作时抛出
 *
 * @author 12421
 */
public class NoAuditPermissionException extends BusinessException {

    /** 序列化版本号（异常可能随日志跨进程传输，固定下来防止反序列化失败） */
    @Serial
    private static final long serialVersionUID = 1L;

    public NoAuditPermissionException(String message) {
        super(message);
    }
}
