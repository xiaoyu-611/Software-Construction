package com.example.javaschoolresourcemanagement.dao;

import com.example.javaschoolresourcemanagement.entity.User;
import java.util.List;

public interface UserDao {
    List<User> loadAll();
    void append(User user);
}