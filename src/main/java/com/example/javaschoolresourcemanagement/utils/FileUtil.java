package com.example.javaschoolresourcemanagement.utils;

import com.example.javaschoolresourcemanagement.entity.User;

import java.io.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 文件操作工具类：负责用户数据的读取和追加写入
 * 迪米特法则体现：业务代码不直接操作 IO 流，统一由本工具类完成
 */
public class FileUtil {

    // 用户数据文件路径（相对路径，存放在项目根目录）
    private static final String USER_FILE = "user.txt";

    /**
     * 从文件加载所有用户
     * 文件不存在时返回空列表（首次运行程序时自动创建）
     */
    public static List<User> loadUsers() {
        List<User> users = new ArrayList<>();
        File file = new File(USER_FILE);
        if (!file.exists()) {
            return users;
            // 文件不存在直接返回空列表
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                // 跳过空行
                if (line.trim().isEmpty()) {
                    continue;
                }
                User user = parseUser(line);
                if (user != null) {
                    users.add(user);
                }
            }
        } catch (IOException e) {
            System.err.println("读取用户数据失败：" + e.getMessage());
        }
        return users;
    }

    /**
     * 将新用户追加写入文件
     * 如果文件不存在会自动创建
     */
    public static void appendUser(User user) {
        File file = new File(USER_FILE);
        // 确保父目录存在（如果是相对路径，父目录就是当前目录，一般已存在）
        // 这里不涉及多级目录，所以省略

        // 使用 FileWriter 的第二个参数 true 表示追加模式
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file, true))) {
            String line = formatUser(user);
            writer.write(line);
            writer.newLine();  // 换行
        } catch (IOException e) {
            System.err.println("保存用户数据失败：" + e.getMessage());
            throw new RuntimeException("用户数据保存失败", e);
        }
    }

    /**
     * 将 entity.User 对象格式化为一行字符串（用于写入文件）
     * 格式：username|password|role|registerTime
     */
    private static String formatUser(User user) {
        return user.getUsername() + "|"
                + user.getPassword() + "|"
                + user.getRole() + "|"
                + user.getRegisterTime().toString();
    }

    /**
     * 将一行字符串解析为 entity.User 对象
     * 如果格式错误或解析失败，返回 null（由调用方决定是否跳过）
     */
    private static User parseUser(String line) {
        String[] parts = line.split("\\|");
        // 注意转义
        if (parts.length != 4) {
            return null;
        }
        try {
            String username = parts[0];
            String password = parts[1];
            String role = parts[2];
            LocalDateTime registerTime = LocalDateTime.parse(parts[3]);
            // ISO-8601 格式解析
            return new User(username, password, role, registerTime);
        } catch (Exception e) {
            System.err.println("解析用户数据失败，忽略该行：" + line);
            return null;
        }
    }
}