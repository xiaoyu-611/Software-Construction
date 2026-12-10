package com.example.javaschoolresourcemanagement.exception;

import com.example.javaschoolresourcemanagement.common.BusinessException;

/**
 * 无权审核异常
 * 学生或未登录用户尝试执行管理员审核操作时抛出
 */
public class NoAuditPermissionException extends BusinessException {

    public NoAuditPermissionException(String message) {
        super(message);
    }
}
