package com.example.javaschoolresourcemanagement;

import com.example.javaschoolresourcemanagement.dao.ReserveDao;
import com.example.javaschoolresourcemanagement.dao.ReserveDaoFileImpl;
import com.example.javaschoolresourcemanagement.dao.ResourceDao;
import com.example.javaschoolresourcemanagement.dao.ResourceDaoFileImpl;
import com.example.javaschoolresourcemanagement.dao.UserDao;
import com.example.javaschoolresourcemanagement.dao.UserDaoFileImpl;
import com.example.javaschoolresourcemanagement.entity.User;
import com.example.javaschoolresourcemanagement.service.ReserveService;
import com.example.javaschoolresourcemanagement.service.ReserveServiceImpl;
import com.example.javaschoolresourcemanagement.service.ResourceService;
import com.example.javaschoolresourcemanagement.service.ResourceServiceImpl;
import com.example.javaschoolresourcemanagement.service.UserService;
import com.example.javaschoolresourcemanagement.service.UserServiceImpl;
import com.example.javaschoolresourcemanagement.view.AdminMenuView;
import com.example.javaschoolresourcemanagement.view.LoginView;
import com.example.javaschoolresourcemanagement.view.StudentMenuView;

import java.util.Scanner;

public class SystemMain {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        UserDao userDao = new UserDaoFileImpl();
        ResourceDao resourceDao = new ResourceDaoFileImpl();
        ReserveDao reserveDao = new ReserveDaoFileImpl();

        UserService userService = new UserServiceImpl(userDao);
        ResourceService resourceService = new ResourceServiceImpl(resourceDao, reserveDao);
        ReserveService reserveService = new ReserveServiceImpl(reserveDao, resourceDao);

        LoginView loginView = new LoginView(scanner, userService);

        while (true) {
            User currentUser = loginView.show();
            if (currentUser == null) {
                System.out.println("程序退出，感谢使用！");
                scanner.close();
                return;
            }
            if ("admin".equals(currentUser.getRole())) {
                new AdminMenuView(scanner, resourceService, reserveService, currentUser).show();
            } else {
                new StudentMenuView(scanner, resourceService, reserveService, currentUser).show();
            }
        }
    }
}