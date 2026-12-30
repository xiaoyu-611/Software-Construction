package com.example.javaschoolresourcemanagement.dao.file;

import com.example.javaschoolresourcemanagement.dao.UserDao;
import com.example.javaschoolresourcemanagement.entity.User;
import com.example.javaschoolresourcemanagement.utils.FileUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 用户 DAO 的文件实现（任务 19：原 UserDaoFileImpl，重命名为 FileUserDao，语义更贴合「文件方案」）
 * <p>
 * 饿汉单例，构造时一次性把 user.txt 加载进内存缓存；新增用户时同时写文件与缓存。
 * 任务 17 起缓存为写时复制列表、读写方法加锁，多线程并发提交不会抛并发修改异常。
 *
 * @author 12421
 */
public class FileUserDao implements UserDao {

    /** 饿汉式单例：类加载时即创建唯一实例 */
    private static final FileUserDao INSTANCE = new FileUserDao();

    private final List<User> cache = new CopyOnWriteArrayList<>();

    /** 私有构造，禁止外部 new */
    private FileUserDao() {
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
