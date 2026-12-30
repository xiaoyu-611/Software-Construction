package com.example.javaschoolresourcemanagement.exception;

import com.example.javaschoolresourcemanagement.common.BusinessException;

import java.io.Serial;

/**
 * 预约不可取消异常
 * 已驳回、已取消的预约再次取消时抛出
 *
 * @author 12421
 */
public class ReserveNotCancelableException extends BusinessException {

    /** 序列化版本号（异常可能随日志跨进程传输，固定下来防止反序列化失败） */
    @Serial
    private static final long serialVersionUID = 1L;

    public ReserveNotCancelableException(String message) {
        super(message);
    }
}
