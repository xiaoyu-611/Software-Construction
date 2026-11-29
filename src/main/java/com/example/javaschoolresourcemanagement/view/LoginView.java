package com.example.javaschoolresourcemanagement.view;

import com.example.javaschoolresourcemanagement.entity.Result;
import com.example.javaschoolresourcemanagement.entity.User;
import com.example.javaschoolresourcemanagement.service.UserService;

import java.util.Scanner;

public class LoginView {
    private final Scanner scanner;
    private final UserService userService;

    public LoginView(Scanner scanner, UserService userService) {
        this.scanner = scanner;
        this.userService = userService;
    }

    public User show() {
        while (true) {
            System.out.println("\n===== 校园资源预约系统 V3.2 =====");
            System.out.println("1. 登录");
            System.out.println("2. 注册");
            System.out.println("0. 退出程序");
            System.out.print("请选择操作：");
            int op = readInt();
            if (op == 0) return null;
            if (op == 1) {
                System.out.print("请输入账号：");
                String username = scanner.nextLine().trim();
                System.out.print("请输入密码：");
                String password = scanner.nextLine();
                Result<User> result = userService.login(username, password);
                if (result.isSuccess()) {
                    System.out.println("登录成功！欢迎 " + result.getData().getUsername());
                    return result.getData();
                }
                System.out.println("操作失败：" + result.getMsg());
            } else if (op == 2) {
                System.out.print("请输入用户名：");
                String username = scanner.nextLine().trim();
                System.out.print("请输入密码：");
                String password = scanner.nextLine();
                Result<User> result = userService.register(username, password);
                if (result.isSuccess()) {
                    System.out.println(result.getMsg());
                    System.out.println(result.getData());
                } else {
                    System.out.println("操作失败：" + result.getMsg());
                }
            } else {
                System.out.println("选项不存在，请重新输入！");
            }
        }
    }

    private int readInt() {
        while (true) {
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.print("输入无效，请输入数字：");
            }
        }
    }
}
