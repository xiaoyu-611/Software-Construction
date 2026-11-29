package com.example.javaschoolresourcemanagement.dao;

import com.example.javaschoolresourcemanagement.entity.User;
import com.example.javaschoolresourcemanagement.utils.FileUtil;

import java.util.List;

public class UserDaoFileImpl implements UserDao {
    @Override
    public List<User> loadAll() {
        return FileUtil.loadUsers();
    }

    @Override
    public void append(User user) {
        FileUtil.appendUser(user);
    }
}