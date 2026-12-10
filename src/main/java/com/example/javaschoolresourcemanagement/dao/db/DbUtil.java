package com.example.javaschoolresourcemanagement.dao.db;

import com.example.javaschoolresourcemanagement.config.ConfigUtil;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * 数据库连接与建表工具（任务 19）
 * <p>
 * 全项目只有这里直接和 JDBC 打交道：加载驱动、拼 URL、取连接、建表。
 * 所有异常都在此处转成「能看懂的一句话」，由调用方决定降级还是提示。
 */
public final class DbUtil {

    private static final String DRIVER = ConfigUtil.getDbDriver();
    private static final String URL = normalizeUrl(ConfigUtil.getDbUrl());
    private static final String USER = ConfigUtil.getDbUser();
    private static final String PASSWORD = ConfigUtil.getDbPassword();

    /** 驱动是否加载成功 */
    private static volatile boolean driverReady;
    /** 最近一次失败的描述，供工厂提示用 */
    private static volatile String lastError = "";
    /** 建表是否已完成，避免每次启动重复执行 DDL */
    private static volatile boolean schemaReady;

    static {
        try {
            // 只有配置为 db 时才需要这个驱动；file 模式下即使缺驱动也不影响启动
            Class.forName(DRIVER);
            driverReady = true;
        } catch (ClassNotFoundException e) {
            driverReady = false;
            lastError = "找不到 JDBC 驱动类 " + DRIVER + "（请把 mysql-connector-j 加入依赖）";
        }
    }

    private DbUtil() {
    }

    /**
     * 给不带参数的 URL 补上常用参数，避免 Connector/J 8 因时区、SSL 报警告甚至连接失败。
     */
    private static String normalizeUrl(String raw) {
        String url = raw == null ? "" : raw.trim();
        if (url.isEmpty()) {
            return "jdbc:mysql://localhost:3306/campus_reserve";
        }
        if (url.contains("?")) {
            return url;
        }
        return url + "?useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true&characterEncoding=utf8";
    }

    /** 数据库连接参数（日志展示用，隐藏密码） */
    public static String describe() {
        return URL + "（用户 " + USER + "）";
    }

    /** 最近一次失败原因 */
    public static String getLastError() {
        return lastError;
    }

    /**
     * 尝试取一次连接，用于启动时判断数据库是否真的可用（防止配置写了 db 但服务没开）。
     */
    public static boolean testConnection() {
        if (!driverReady) {
            return false;
        }
        try {
            return ping();
        } catch (SQLException e) {
            // 库还不存在（错误码 1049）属于「首次部署」，自动建库后重试一次
            if (e.getErrorCode() == 1049) {
                try {
                    createDatabase();
                    return ping();
                } catch (SQLException retryError) {
                    lastError = friendlyMessage(retryError);
                    return false;
                }
            }
            lastError = friendlyMessage(e);
            return false;
        }
    }

    /** 真正取一次连接做可用性探测 */
    private static boolean ping() throws SQLException {
        try (Connection connection = DriverManager.getConnection(URL, USER, PASSWORD)) {
            return connection.isValid(3);
        }
    }

    public static Connection getConnection() throws SQLException {
        if (!driverReady) {
            throw new SQLException(lastError.isEmpty() ? "数据库驱动未就绪" : lastError);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    /**
     * 建库 + 建表：数据库不存在时先创建，表不存在时创建，已存在则跳过。
     * <p>
     * 这样同学拿到项目后不必手工执行 SQL，配置好账号密码就能跑。
     */
    public static synchronized void prepareSchema() throws SQLException {
        if (schemaReady) {
            return;
        }
        try (Connection connection = getConnection(); Statement statement = connection.createStatement()) {
            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS users (
                        username      VARCHAR(64)  NOT NULL PRIMARY KEY,
                        password      VARCHAR(64)  NOT NULL,
                        role          VARCHAR(32)  NOT NULL,
                        register_time DATETIME     NOT NULL
                    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
                    """);
            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS resources (
                        id          VARCHAR(64)  NOT NULL PRIMARY KEY,
                        name        VARCHAR(128) NOT NULL,
                        type        VARCHAR(64),
                        status      VARCHAR(32),
                        location    VARCHAR(128),
                        description VARCHAR(512)
                    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
                    """);
            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS reserves (
                        record_id          VARCHAR(64) NOT NULL PRIMARY KEY,
                        resource_id        VARCHAR(64),
                        applicant_username VARCHAR(64),
                        apply_time         DATETIME,
                        start_time         DATETIME,
                        end_time           DATETIME,
                        status             VARCHAR(32),
                        remark             VARCHAR(512),
                        reject_reason      VARCHAR(512),
                        audit_time         DATETIME NULL
                    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
                    """);
        }
        schemaReady = true;
    }

    /**
     * 连到「不带库名」的服务器地址，把 URL 里声明的库建出来（只建库，不建表）。
     */
    private static void createDatabase() throws SQLException {
        String database = extractDatabaseName(URL);
        if (database.isEmpty()) {
            return;
        }
        String serverUrl = URL.substring(0, URL.indexOf("/", "jdbc:mysql://".length()))
                + "/?useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true";
        try (Connection connection = DriverManager.getConnection(serverUrl, USER, PASSWORD);
             Statement statement = connection.createStatement()) {
            statement.executeUpdate("CREATE DATABASE IF NOT EXISTS `" + database
                    + "` DEFAULT CHARACTER SET utf8mb4");
        }
    }

    /** 从 JDBC URL 中取出库名 */
    private static String extractDatabaseName(String url) {
        String rest = url.substring(url.indexOf("//") + 2);
        int slash = rest.indexOf('/');
        if (slash < 0) {
            return "";
        }
        String database = rest.substring(slash + 1);
        int questionMark = database.indexOf('?');
        if (questionMark >= 0) {
            database = database.substring(0, questionMark);
        }
        return database.trim();
    }

    /** 把 JDBC 异常翻译成用户能看懂的提示 */
    public static String friendlyMessage(SQLException e) {
        String message = e.getMessage() == null ? "" : e.getMessage();
        if (e.getErrorCode() == 1045) {
            return "数据库账号或密码错误，请检查 application.properties 中的 db.user / db.password";
        }
        if (e.getErrorCode() == 1049) {
            return "数据库 campus_reserve 不存在且自动创建失败";
        }
        if (message.contains("Communications link failure") || message.contains("Connection refused")) {
            return "连不上数据库服务（localhost:3306），请确认 MySQL 已启动";
        }
        return "数据库异常：" + message;
    }
}
