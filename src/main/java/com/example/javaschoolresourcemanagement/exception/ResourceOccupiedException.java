package com.example.javaschoolresourcemanagement.exception;

import com.example.javaschoolresourcemanagement.common.BusinessException;

import java.io.Serial;

/**
 * 资源被占用异常
 * 资源处于 OCCUPIED（占用）状态时，学生再次提交预约申请抛出
 *
 * @author 12421
 */
public class ResourceOccupiedException extends BusinessException {

    /** 序列化版本号（异常可能随日志跨进程传输，固定下来防止反序列化失败） */
    @Serial
    private static final long serialVersionUID = 1L;

    public ResourceOccupiedException(String message) {
        super(message);
    }
}
