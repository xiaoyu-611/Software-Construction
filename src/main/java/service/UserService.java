package com.example.javaschoolresourcemanagement.service;

import com.example.javaschoolresourcemanagement.entity.Result;
import com.example.javaschoolresourcemanagement.entity.User;

public interface UserService {
    Result<User> login(String username, String password);
    Result<User> register(String username, String password);
}