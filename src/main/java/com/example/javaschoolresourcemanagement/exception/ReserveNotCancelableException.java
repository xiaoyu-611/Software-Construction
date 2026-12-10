package com.example.javaschoolresourcemanagement.exception;

import com.example.javaschoolresourcemanagement.common.BusinessException;

/**
 * 预约不可取消异常
 * 已驳回、已取消的预约再次取消时抛出
 */
public class ReserveNotCancelableException extends BusinessException {

    public ReserveNotCancelableException(String message) {
        super(message);
    }
}
