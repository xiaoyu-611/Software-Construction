package com.example.javaschoolresourcemanagement.dao;

import com.example.javaschoolresourcemanagement.entity.User;
import com.example.javaschoolresourcemanagement.utils.FileUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 用户 DAO 文件实现（饿汉单例）
 * <p>
 * 全局唯一实例，构造时一次性把 user.txt 加载进内存缓存；新增用户时同时写文件与缓存，
 * 避免多处 new 造成的重复读取与数据不一致。
 */
public class UserDaoFileImpl implements UserDao {

    /** 饿汉式单例：类加载时即创建唯一实例 */
    private static final UserDaoFileImpl INSTANCE = new UserDaoFileImpl();

    private final List<User> cache = new CopyOnWriteArrayList<>();

    /** 私有构造，禁止外部 new */
    private UserDaoFileImpl() {
        cache.addAll(FileUtil.loadUsers());
    }

    public static UserDao getInstance() {
        return INSTANCE;
    }

    @Override
    public synchronized List<User> loadAll() {
        // 返回副本，防止调用方直接改动 DAO 内部缓存
        return new ArrayList<>(cache);
    }

    @Override
    public synchronized void append(User user) {
        FileUtil.appendUser(user);
        cache.add(user);
    }
}
