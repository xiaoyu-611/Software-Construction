package com.example.javaschoolresourcemanagement.exception;

class UserNotFoundException extends BusinessException {
    public UserNotFoundException(String message) {
        super(message);
    }
}