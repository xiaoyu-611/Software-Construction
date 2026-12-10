package com.example.javaschoolresourcemanagement.exception;

import com.example.javaschoolresourcemanagement.common.BusinessException;

class EmptyParameterException extends BusinessException {
    public EmptyParameterException(String message) {
        super(message);
    }
}