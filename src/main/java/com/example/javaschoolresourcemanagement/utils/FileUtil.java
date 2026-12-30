package com.example.javaschoolresourcemanagement.utils;

import com.example.javaschoolresourcemanagement.entity.User;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * 文件操作工具类：负责用户数据的读取和追加写入
 * 迪米特法则体现：业务代码不直接操作 IO 流，统一由本工具类完成
 * <p>
 * 任务 19 容错加固：
 * <ul>
 *   <li>文件不存在 / 空文件 → 视为空数据，正常启动；</li>
 *   <li>存在无法解析的脏行 → 跳过该行，把原文件备份成 *.corrupt-时间戳.bak，并把有效数据重写回文件（自动兜底修复）；</li>
 *   <li>读取异常 → 打印提示并按空数据启动，绝不抛异常让程序崩溃。</li>
 * </ul>
 *
 * @author 12421
 */
public class FileUtil {

    /** 用户数据文件路径（相对路径，存放在项目根目录） */
    private static final String USER_FILE = "user.txt";

    /** 字段分隔符 */
    private static final String FIELD_SEPARATOR = "|";

    /** 按字段分隔符切分的正则（竖线在正则里是元字符，必须转义） */
    private static final String FIELD_SEPARATOR_REGEX = "\\|";

    /** 一行文本应有的字段个数：username|password|role|registerTime */
    private static final int FIELD_COUNT = 4;

    /** 备份文件的时间戳格式 */
    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");

    /**
     * 从文件加载所有用户。
     * 文件不存在时返回空列表（首次运行程序时自动创建）。
     *
     * @return 用户列表，永不返回 null
     */
    public static List<User> loadUsers() {
        List<User> users = new ArrayList<>();
        File file = new File(USER_FILE);
        // 文件不存在或内容为空：当作空数据，直接返回
        if (!file.exists() || file.length() == 0) {
            return users;
        }

        int invalidLines = 0;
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
                } else {
                    invalidLines++;
                }
            }
        } catch (IOException e) {
            System.err.println("[文件容错] 读取用户数据失败：" + e.getMessage() + "，本次按空数据启动。");
            return users;
        }

        // 有脏行：备份原文件并把有效数据重写回去，避免脏数据一直被重复解析
        if (invalidLines > 0) {
            repairFile(file, users, invalidLines);
        }
        return users;
    }

    /**
     * 将新用户追加写入文件
     * 如果文件不存在会自动创建
     */
    public static void appendUser(User user) {
        File file = new File(USER_FILE);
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
     * 备份脏文件并用有效数据覆盖重写（任务 19 自动修复）
     */
    private static void repairFile(File file, List<User> users, int invalidLines) {
        File backup = new File(file.getName() + ".corrupt-" + STAMP.format(LocalDateTime.now()) + ".bak");
        try {
            Files.copy(file.toPath(), backup.toPath(), StandardCopyOption.REPLACE_EXISTING);
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
                for (User user : users) {
                    writer.write(formatUser(user));
                    writer.newLine();
                }
            }
            System.err.println("[文件容错] " + file.getName() + " 中有 " + invalidLines
                    + " 行无法解析，已备份为 " + backup.getName() + "，并保留 " + users.size() + " 条有效数据。");
        } catch (IOException e) {
            System.err.println("[文件容错] " + file.getName() + " 自动修复失败：" + e.getMessage());
        }
    }

    /**
     * 将 User 对象格式化为一行字符串（用于写入文件），格式：username|password|role|registerTime。
     *
     * @param user 用户对象
     * @return 单行文本
     */
    private static String formatUser(User user) {
        return user.getUsername() + FIELD_SEPARATOR
                + user.getPassword() + FIELD_SEPARATOR
                + user.getRole() + FIELD_SEPARATOR
                + user.getRegisterTime().toString();
    }

    /**
     * 将一行字符串解析为 User 对象。
     *
     * @param line 一行文本，格式为 username|password|role|registerTime
     * @return 解析出的用户；字段个数不符或时间格式非法时返回 null（由调用方按脏行跳过）
     */
    private static User parseUser(String line) {
        String[] parts = line.split(FIELD_SEPARATOR_REGEX);
        if (parts.length != FIELD_COUNT) {
            return null;
        }
        try {
            String username = parts[0];
            String password = parts[1];
            String role = parts[2];
            LocalDateTime registerTime = LocalDateTime.parse(parts[3]);
            return new User(username, password, role, registerTime);
        } catch (Exception e) {
            // 单行解析失败不再刷屏打印，由 loadUsers 统一汇总后提示
            return null;
        }
    }
}
