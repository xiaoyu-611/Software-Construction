package com.example.javaschoolresourcemanagement.view;

import com.example.javaschoolresourcemanagement.common.Result;
import com.example.javaschoolresourcemanagement.controller.OperationLogController;
import com.example.javaschoolresourcemanagement.controller.ReserveController;
import com.example.javaschoolresourcemanagement.controller.ResourceController;
import com.example.javaschoolresourcemanagement.controller.UserController;
import com.example.javaschoolresourcemanagement.entity.User;

import java.util.Scanner;

/**
 * 主视图（MVC-View）
 * <p>
 * 只负责登录 / 注册界面的菜单展示、控制台输入读取、以及把输入交给 UserController；
 * 不写业务规则、不访问 Service / Dao、不判断状态机。
 *
 * @author 12421
 */
public class MainView {

    /** 输入组件，三个视图共享同一个 Scanner */
    private final ConsoleReader reader;
    private final UserController userController;
    private final ResourceController resourceController;
    private final ReserveController reserveController;
    /** 任务 15：操作日志查询控制器（仅管理员菜单使用） */
    private final OperationLogController operationLogController;

    public MainView(Scanner scanner) {
        this.reader = new ConsoleReader(scanner);
        this.userController = new UserController();
        this.resourceController = new ResourceController();
        this.reserveController = new ReserveController();
        this.operationLogController = new OperationLogController();
    }

    /** 视图入口：程序主循环 */
    public void start() {
        while (true) {
            printMenu();
            int op = reader.readInt("请选择操作：");
            switch (op) {
                case 0:
                    ConsolePrinter.println("程序退出，感谢使用！");
                    reader.close();
                    return;
                case 1:
                    doLogin();
                    break;
                case 2:
                    doRegister();
                    break;
                default:
                    ConsolePrinter.println("选项不存在，请重新输入！");
            }
        }
    }

    private void printMenu() {
        ConsolePrinter.println("\n===== 校园资源预约系统 V3.3（MVC 版）=====");
        ConsolePrinter.println("1. 登录");
        ConsolePrinter.println("2. 注册");
        ConsolePrinter.println("0. 退出程序");
    }

    /** 登录成功后按角色进入对应菜单视图 */
    private void doLogin() {
        String username = reader.readLine("请输入账号：");
        String password = reader.readLine("请输入密码：");

        Result<User> result = userController.login(username, password);
        if (!result.isSuccess()) {
            ConsolePrinter.println("操作失败：" + result.getMsg());
            return;
        }

        User currentUser = result.getData();
        ConsolePrinter.println("登录成功！欢迎 " + currentUser.getUsername());

        if (userController.isAdmin(currentUser)) {
            new AdminView(reader, resourceController, reserveController,
                    operationLogController, currentUser).start();
        } else {
            new StudentView(reader, resourceController, reserveController, currentUser).start();
        }
    }

    private void doRegister() {
        String username = reader.readLine("请输入用户名：");
        String password = reader.readLine("请输入密码：");

        Result<User> result = userController.register(username, password);
        if (result.isSuccess()) {
            ConsolePrinter.println(result.getMsg());
            ConsolePrinter.println(String.valueOf(result.getData()));
        } else {
            ConsolePrinter.println("操作失败：" + result.getMsg());
        }
    }
}
