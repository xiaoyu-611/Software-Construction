package com.example.javaschoolresourcemanagement.exception;

import com.example.javaschoolresourcemanagement.common.BusinessException;

import java.io.Serial;

/**
 * 用户不存在异常（登录时账号查无此人）
 * <p>
 * 预留的分层异常：UserService 当前用 {@code Result.fail} 返回错误，本类保留备用。
 *
 * @author 12421
 */
@SuppressWarnings("unused")
class UserNotFoundException extends BusinessException {

    /** 序列化版本号（异常可能随日志跨进程传输，固定下来防止反序列化失败） */
    @Serial
    private static final long serialVersionUID = 1L;

    public UserNotFoundException(String message) {
        super(message);
    }
}