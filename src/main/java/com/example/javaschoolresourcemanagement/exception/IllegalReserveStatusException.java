package com.example.javaschoolresourcemanagement.exception;

import com.example.javaschoolresourcemanagement.common.BusinessException;

/**
 * 预约状态非法变更异常
 * 当状态流转不符合状态机规则时抛出（如：已驳回再次审核、已取消二次取消、已通过驳回等）
 */
public class IllegalReserveStatusException extends BusinessException {

    public IllegalReserveStatusException(String message) {
        super(message);
    }
}
