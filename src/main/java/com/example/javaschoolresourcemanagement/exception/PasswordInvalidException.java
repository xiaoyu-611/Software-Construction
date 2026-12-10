package com.example.javaschoolresourcemanagement.exception;

import com.example.javaschoolresourcemanagement.common.BusinessException;

public class PasswordInvalidException extends BusinessException {
    public PasswordInvalidException(String message) {
        super(message);
    }
}