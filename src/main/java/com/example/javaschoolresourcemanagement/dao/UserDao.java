package com.example.javaschoolresourcemanagement.dao;

import com.example.javaschoolresourcemanagement.entity.User;
import java.util.List;

/**
 * 用户数据访问接口（Dao 层）
 * <p>
 * 只声明「读全部 + 追加一条」的读写能力，不关心数据落在文件还是数据库；
 * 具体实现由 {@link DaoFactory} 按配置选择（策略模式 + 简单工厂）。
 *
 * @author 12421
 */
public interface UserDao {

    /**
     * 读取全部用户。
     *
     * @return 用户列表，没有数据时返回空集合
     */
    List<User> loadAll();

    /**
     * 追加一条用户（文件实现追加一行，数据库实现插入一行）。
     *
     * @param user 待保存的用户
     */
    void append(User user);
}