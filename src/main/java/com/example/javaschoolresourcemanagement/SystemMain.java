package com.example.javaschoolresourcemanagement;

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

        // 统一通过 getInstance() 获取全局唯一业务服务实例，不再 new Service / Dao；
        // 服务内部依赖的 DAO 由 DaoFactory 提供，程序启动只加载一次磁盘数据。
        UserService userService = UserServiceImpl.getInstance();
        ResourceService resourceService = ResourceServiceImpl.getInstance();
        ReserveService reserveService = ReserveServiceImpl.getInstance();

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
