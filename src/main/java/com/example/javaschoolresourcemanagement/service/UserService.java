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
 * <p>
 * 注意：两个方法都由 Controller 交给 {@code LogAspect.invoke(userService, "login"/"register", ...)}
 * 反射派发，静态分析看不到调用关系，因此标注 {@code @SuppressWarnings("unused")} 说明并非死代码。
 *
 * @author 12421
 */
public interface UserService {

    /** 注册密码的最小长度：Controller 的快速校验与 Service 的兜底校验共用这一条规则 */
    int MIN_PASSWORD_LENGTH = 6;

    /**
     * 用户登录。
     *
     * @param username 账号
     * @param password 密码
     * @return 成功时携带登录用户，失败时携带原因
     */
    @SuppressWarnings("unused")
    @OperationLog("用户登录")
    Result<User> login(String username, String password);

    /**
     * 用户注册。
     *
     * @param username 账号
     * @param password 密码，长度不得小于 {@link #MIN_PASSWORD_LENGTH}
     * @return 成功时携带新用户，失败时携带原因
     */
    @SuppressWarnings("unused")
    @OperationLog("用户注册")
    Result<User> register(String username, String password);
}
