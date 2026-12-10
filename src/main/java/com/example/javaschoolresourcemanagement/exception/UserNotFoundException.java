package com.example.javaschoolresourcemanagement.exception;

import com.example.javaschoolresourcemanagement.common.BusinessException;

class UserNotFoundException extends BusinessException {
    public UserNotFoundException(String message) {
        super(message);
    }
}