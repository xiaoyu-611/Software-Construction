package com.example.javaschoolresourcemanagement.exception;

import com.example.javaschoolresourcemanagement.common.BusinessException;

public class PasswordErrorException extends BusinessException {
    public PasswordErrorException(String message) {
        super(message);
    }
}