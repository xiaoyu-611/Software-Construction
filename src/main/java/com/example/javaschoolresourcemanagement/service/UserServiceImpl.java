package com.example.javaschoolresourcemanagement.service;

import com.example.javaschoolresourcemanagement.common.Result;
import com.example.javaschoolresourcemanagement.common.annotation.OperationLog;
import com.example.javaschoolresourcemanagement.dao.DaoFactory;
import com.example.javaschoolresourcemanagement.dao.UserDao;
import com.example.javaschoolresourcemanagement.entity.User;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 用户业务实现（饿汉式单例，任务 12 起由 ServiceFactory 统一分发）
 * <p>
 * 负责登录校验与注册查重：数据从 DAO 一次性载入内存列表，读多写少，写操作加锁保证一致性。
 *
 * @author 12421
 */
public class UserServiceImpl implements UserService {

    /** 饿汉式单例：类加载时创建唯一实例 */
    private static final UserServiceImpl INSTANCE = new UserServiceImpl();

    /** 任务 17：写时复制列表，多线程读写安全 */
    private final List<User> userList = new CopyOnWriteArrayList<>();
    private final UserDao userDao = DaoFactory.getUserDao();

    /** 私有构造，禁止外部 new；DAO 统一由工厂获取 */
    private UserServiceImpl() {
        this.userList.addAll(userDao.loadAll());
    }

    public static UserService getInstance() {
        return INSTANCE;
    }

    @OperationLog("用户登录")
    @Override
    public synchronized Result<User> login(String username, String password) {
        if (username == null || username.trim().isEmpty()) {
            return Result.fail("账号不能为空！");
        }
        if (password == null || password.isEmpty()) {
            return Result.fail("密码不能为空！");
        }
        for (User user : userList) {
            if (user.getUsername().equals(username)) {
                if (user.getPassword().equals(password)) {
                    return Result.success("登录成功", user);
                }
                return Result.fail("密码错误！");
            }
        }
        return Result.fail("用户不存在！");
    }

    @OperationLog("用户注册")
    @Override
    public synchronized Result<User> register(String username, String password) {
        if (username == null || username.trim().isEmpty()) {
            return Result.fail("账号不能为空！");
        }
        if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
            return Result.fail("密码长度不能小于6位！");
        }
        for (User user : userList) {
            if (user.getUsername().equals(username)) {
                return Result.fail("该用户名已存在！");
            }
        }
        User newUser = new User(username, password, "student", LocalDateTime.now());
        userList.add(newUser);
        userDao.append(newUser);
        return Result.success("注册成功", newUser);
    }
}