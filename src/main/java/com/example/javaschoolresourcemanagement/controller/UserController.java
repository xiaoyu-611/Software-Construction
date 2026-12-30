package com.example.javaschoolresourcemanagement.controller;

import com.example.javaschoolresourcemanagement.common.BusinessException;
import com.example.javaschoolresourcemanagement.common.LogAspect;
import com.example.javaschoolresourcemanagement.common.Result;
import com.example.javaschoolresourcemanagement.entity.User;
import com.example.javaschoolresourcemanagement.service.ServiceFactory;
import com.example.javaschoolresourcemanagement.service.UserService;

/**
 * 用户控制器（MVC-Controller）
 * <p>
 * 职责：接收 MainView 传入的账号密码，做简单的非空校验后转发给 UserService，
 * 并把 Service 返回的 Result 原样回传给 View；不处理菜单与打印。
 *
 * @author 12421
 */
public class UserController {

    /** 通过服务工厂获取业务服务，Controller 不关心实例创建与装饰过程 */
    private final UserService userService = ServiceFactory.getUserService();

    /**
     * 登录：View → Controller → LogAspect → Service → Dao
     * <p>
     * 任务 15 起 Controller 不再直接调用 Service，统一交给日志切面执行：
     * 切面读到 @OperationLog("用户登录") 后自动记录操作人、入参与结果。
     */
    public Result<User> login(String username, String password) {
        try {
            if (isBlank(username)) {
                return Result.fail("账号不能为空！");
            }
            if (password == null || password.isEmpty()) {
                return Result.fail("密码不能为空！");
            }
            // 登录时尚未拿到登录用户，操作人由切面从入参账号推断
            return LogAspect.invoke(userService, "login",
                    new Object[]{username.trim(), password}, null);
        } catch (BusinessException e) {
            return Result.fail(e.getMessage());
        }
    }

    /**
     * 注册：View → Controller → LogAspect → Service → Dao
     */
    public Result<User> register(String username, String password) {
        try {
            if (isBlank(username)) {
                return Result.fail("账号不能为空！");
            }
            if (password == null || password.length() < UserService.MIN_PASSWORD_LENGTH) {
                return Result.fail("密码长度不能小于" + UserService.MIN_PASSWORD_LENGTH + "位字符！");
            }
            return LogAspect.invoke(userService, "register",
                    new Object[]{username.trim(), password}, null);
        } catch (BusinessException e) {
            return Result.fail(e.getMessage());
        }
    }

    /**
     * 判断登录用户是否为管理员，用于 MainView 选择进入哪个菜单视图。
     * 角色判定属于业务规则，放在 Controller，View 不做业务判断。
     */
    public boolean isAdmin(User user) {
        return user != null && User.ROLE_ADMIN.equals(user.getRole());
    }

    private boolean isBlank(String text) {
        return text == null || text.trim().isEmpty();
    }
}
