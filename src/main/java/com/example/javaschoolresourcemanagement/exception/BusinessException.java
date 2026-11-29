package com.example.javaschoolresourcemanagement.exception;

/**
 * 业务异常基类
 * 所有自定义业务异常均继承此类，统一在表现层捕获处理
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }

    // 可选：带原因的构造器，便于调试
    public BusinessException(String message, Throwable cause) {
        super(message, cause);
    }
}