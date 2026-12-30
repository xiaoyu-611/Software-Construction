package com.example.javaschoolresourcemanagement.common;

import java.io.Serial;

/**
 * 业务异常基类
 * <p>
 * 所有自定义业务异常均继承此类，统一在 Controller 层捕获并包装为 {@code Result}，
 * 方便前端统一处理。
 *
 * @author 12421
 */
public class BusinessException extends RuntimeException {

    /** 序列化版本号（异常可能随日志跨进程传输，固定下来防止反序列化失败） */
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 仅携带错误消息的构造器。
     *
     * @param message 面向用户的错误提示
     */
    public BusinessException(String message) {
        super(message);
    }

    /**
     * 携带原始原因的构造器，便于排查问题时保留完整的异常链。
     *
     * @param message 面向用户的错误提示
     * @param cause   触发本次业务异常的底层异常，可为 null
     */
    public BusinessException(String message, Throwable cause) {
        super(message, cause);
    }
}
