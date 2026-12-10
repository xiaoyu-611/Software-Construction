package com.example.javaschoolresourcemanagement.exception;

import com.example.javaschoolresourcemanagement.common.BusinessException;

/**
 * 资源被占用异常
 * 资源处于 OCCUPIED（占用）状态时，学生再次提交预约申请抛出
 */
public class ResourceOccupiedException extends BusinessException {

    public ResourceOccupiedException(String message) {
        super(message);
    }
}
