package com.example.javaschoolresourcemanagement;

import com.example.javaschoolresourcemanagement.common.util.ThreadPoolUtil;
import com.example.javaschoolresourcemanagement.dao.DaoFactory;
import com.example.javaschoolresourcemanagement.view.MainView;

import java.util.Scanner;

/**
 * 程序入口（MVC 启动器）
 * <p>
 * 只做两件事：预加载持久化数据、启动主视图。
 * 不再持有 Service、不再写任何菜单与打印逻辑，所有交互交给 MainView → Controller → Service → Dao 链路。
 */
public class SystemMain {

    public static void main(String[] args) {
        // 启动时一次性加载磁盘数据（DAO 饿汉单例，由 DaoFactory 统一提供）
        DaoFactory.getUserDao();
        DaoFactory.getResourceDao();
        DaoFactory.getReserveRecordDao();
        // 任务 15：把 operation_log.txt 的历史日志读入内存，保证重启后日志仍可查询
        DaoFactory.getOperationLogDao();

        // 启动主视图
        new MainView(new Scanner(System.in)).start();

        // 任务 17：用户退出后优雅关闭线程池，阻塞等待队列里的异步日志全部落盘
        ThreadPoolUtil.shutdown();
    }
}
