package com.example.javaschoolresourcemanagement.config;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

/**
 * 配置读取工具（任务 19）
 * <p>
 * 负责读取项目根目录的 application.properties，对外只暴露「存储类型」和「数据库参数」两件事，
 * 业务层与工厂都不直接碰文件 IO（迪米特法则）。
 * <p>
 * 容错策略（逐级兜底，永不抛异常）：
 * <ol>
 *   <li>配置文件找不到 → 全部使用默认值，存储类型默认 file；</li>
 *   <li>配置项缺失 → 用默认值；</li>
 *   <li>storageType 非法 → {@link StorageType#from(String)} 内部降级为 file。</li>
 * </ol>
 *
 * @author 12421
 */
public final class ConfigUtil {

    /** 配置文件名（放在项目根目录） */
    public static final String CONFIG_FILE_NAME = "application.properties";

    private static final String KEY_STORAGE_TYPE = "storageType";
    private static final String KEY_DB_DRIVER = "db.driver";
    private static final String KEY_DB_URL = "db.url";
    private static final String KEY_DB_USER = "db.user";
    private static final String KEY_DB_PASSWORD = "db.password";

    private static final String DEFAULT_DB_DRIVER = "com.mysql.cj.jdbc.Driver";
    private static final String DEFAULT_DB_URL = "jdbc:mysql://localhost:3306/campus_reserve";
    private static final String DEFAULT_DB_USER = "root";
    private static final String DEFAULT_DB_PASSWORD = "123456";

    private static final Properties PROPERTIES = new Properties();
    private static final String SOURCE;

    static {
        SOURCE = load();
    }

    private ConfigUtil() {
    }

    /**
     * 依次尝试「工作目录 → 工作目录的上级目录 → classpath 根」，读到即止。
     *
     * @return 配置来源描述，供启动日志展示
     */
    private static String load() {
        File[] candidates = {
                new File(CONFIG_FILE_NAME),
                new File(".." + File.separator + CONFIG_FILE_NAME)
        };
        for (File file : candidates) {
            if (file.isFile()) {
                try (InputStream in = new FileInputStream(file);
                     InputStreamReader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
                    PROPERTIES.load(reader);
                    return file.getAbsolutePath();
                } catch (IOException e) {
                    System.err.println("[配置容错] 读取 " + file.getName() + " 失败：" + e.getMessage() + "，改用默认配置。");
                }
            }
        }
        // IDE 里把配置文件放在 resources 下也能被读到
        try (InputStream in = ConfigUtil.class.getClassLoader().getResourceAsStream(CONFIG_FILE_NAME)) {
            if (in != null) {
                try (InputStreamReader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
                    PROPERTIES.load(reader);
                    return "classpath:" + CONFIG_FILE_NAME;
                }
            }
        } catch (IOException e) {
            System.err.println("[配置容错] 读取 classpath 配置失败：" + e.getMessage());
        }
        return "未找到配置文件，全部使用默认值（storageType=file）";
    }

    /**
     * 配置来源描述，例如「D:\project\application.properties」或「classpath:application.properties」；
     * 未读到文件时返回一句说明文字，启动日志直接打印即可。
     *
     * @return 配置来源描述
     */
    public static String getConfigSource() {
        return SOURCE;
    }

    /**
     * 配置里的原始 storageType 文本，未经校验，仅用于日志展示。
     *
     * @return 原始文本，缺失时返回默认值 file
     */
    public static String getStorageTypeRaw() {
        return get(KEY_STORAGE_TYPE, StorageType.FILE.getCode());
    }

    /**
     * 校验后的存储类型，取值非法时会降级为 file。
     *
     * @return 存储类型，永不返回 null
     */
    public static StorageType getStorageType() {
        return StorageType.from(getStorageTypeRaw());
    }

    /**
     * @return 数据库驱动类名
     */
    public static String getDbDriver() {
        return get(KEY_DB_DRIVER, DEFAULT_DB_DRIVER);
    }

    /**
     * @return 数据库连接串
     */
    public static String getDbUrl() {
        return get(KEY_DB_URL, DEFAULT_DB_URL);
    }

    /**
     * @return 数据库用户名
     */
    public static String getDbUser() {
        return get(KEY_DB_USER, DEFAULT_DB_USER);
    }

    /**
     * @return 数据库密码
     */
    public static String getDbPassword() {
        return get(KEY_DB_PASSWORD, DEFAULT_DB_PASSWORD);
    }

    /**
     * 取配置值，缺失或空白则回落到默认值。
     *
     * @param key          配置项名
     * @param defaultValue 配置项缺失时的默认值
     * @return 去除首尾空白后的配置值
     */
    public static String get(String key, String defaultValue) {
        String value = PROPERTIES.getProperty(key);
        if (value == null || value.trim().isEmpty()) {
            return defaultValue;
        }
        return value.trim();
    }
}
