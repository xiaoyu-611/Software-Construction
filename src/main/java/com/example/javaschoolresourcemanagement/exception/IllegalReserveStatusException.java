package com.example.javaschoolresourcemanagement.exception;

import com.example.javaschoolresourcemanagement.common.BusinessException;

import java.io.Serial;

/**
 * 预约状态非法变更异常
 * 当状态流转不符合状态机规则时抛出（如：已驳回再次审核、已取消二次取消、已通过驳回等）
 *
 * @author 12421
 */
public class IllegalReserveStatusException extends BusinessException {

    /** 序列化版本号（异常可能随日志跨进程传输，固定下来防止反序列化失败） */
    @Serial
    private static final long serialVersionUID = 1L;

    public IllegalReserveStatusException(String message) {
        super(message);
    }
}
