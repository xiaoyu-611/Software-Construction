package com.example.javaschoolresourcemanagement.service;

import com.example.javaschoolresourcemanagement.common.Result;
import com.example.javaschoolresourcemanagement.common.annotation.OperationLog;
import com.example.javaschoolresourcemanagement.entity.User;

/**
 * 用户服务接口
 * <p>
 * 任务 18：{@code @OperationLog} 注解从实现类上移到接口方法上。
 * 这样无论实际对象是 {@code UserServiceImpl} 还是将来套上的装饰器，
 * 切面都能在「接口声明」这一层读到注解，装饰器不需要重复写注解，日志也不会丢。
 */
public interface UserService {

    @OperationLog("用户登录")
    Result<User> login(String username, String password);

    @OperationLog("用户注册")
    Result<User> register(String username, String password);
}
