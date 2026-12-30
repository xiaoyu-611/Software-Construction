package com.example.javaschoolresourcemanagement.exception;

import com.example.javaschoolresourcemanagement.common.BusinessException;

import java.io.Serial;

/**
 * 密码格式不合法异常（注册时长度等规则不满足）
 * <p>
 * 预留的分层异常：UserService 当前用 {@code Result.fail} 返回错误，本类保留备用。
 *
 * @author 12421
 */
@SuppressWarnings("unused")
public class PasswordInvalidException extends BusinessException {

    /** 序列化版本号（异常可能随日志跨进程传输，固定下来防止反序列化失败） */
    @Serial
    private static final long serialVersionUID = 1L;

    public PasswordInvalidException(String message) {
        super(message);
    }
}