package com.example.javaschoolresourcemanagement.exception;

import com.example.javaschoolresourcemanagement.common.BusinessException;

import java.io.Serial;

/**
 * 用户名已存在异常（注册时查重命中）
 * <p>
 * 预留的分层异常：UserService 当前用 {@code Result.fail} 返回错误，本类保留备用。
 *
 * @author 12421
 */
@SuppressWarnings("unused")
public class UserAlreadyExistsException extends BusinessException {

    /** 序列化版本号（异常可能随日志跨进程传输，固定下来防止反序列化失败） */
    @Serial
    private static final long serialVersionUID = 1L;

    public UserAlreadyExistsException(String message) {
        super(message);
    }
}