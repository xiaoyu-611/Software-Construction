package com.example.javaschoolresourcemanagement.exception;

import com.example.javaschoolresourcemanagement.common.BusinessException;

import java.io.Serial;

/**
 * 必填参数为空异常
 * <p>
 * 预留的分层异常：UserService 当前用 {@code Result.fail} 返回错误，本类保留，
 * 便于后续统一切换为「抛异常 + 切面兜底」的写法时直接接入。
 *
 * @author 12421
 */
@SuppressWarnings("unused")
class EmptyParameterException extends BusinessException {

    /** 序列化版本号（异常可能随日志跨进程传输，固定下来防止反序列化失败） */
    @Serial
    private static final long serialVersionUID = 1L;

    public EmptyParameterException(String message) {
        super(message);
    }
}