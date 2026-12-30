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
 *
 * @author 12421
 */
public final class DbUtil {

    /** 默认库名：配置缺失时使用 */
    private static final String DEFAULT_DATABASE = "campus_reserve";

    /** JDBC URL 前缀 */
    private static final String MYSQL_URL_PREFIX = "jdbc:mysql://";

    /** 默认连接地址：配置缺失时使用 */
    private static final String DEFAULT_URL = MYSQL_URL_PREFIX + "localhost:3306/" + DEFAULT_DATABASE;

    /** 连接参数起始标记：URL 里已经有参数就不再追加 */
    private static final String PARAM_MARKER = "?";

    /** 默认连接参数：关闭 SSL、指定时区，避免 Connector/J 8 的连接告警 */
    private static final String CONNECTION_PARAMS =
            "?useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true&characterEncoding=utf8";

    /** 建库时连到服务器（不带库名）所需的最小参数集 */
    private static final String SERVER_CONNECTION_PARAMS =
            "/?useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true";

    /** 连接有效性检测的超时秒数 */
    private static final int VALIDATION_TIMEOUT_SECONDS = 3;

    /** MySQL 错误码：库不存在（首次部署时属于正常情况） */
    private static final int ERROR_CODE_UNKNOWN_DATABASE = 1049;

    /** MySQL 错误码：账号或密码错误 */
    private static final int ERROR_CODE_ACCESS_DENIED = 1045;

    /** 网络异常关键字：连接被中间链路断开 */
    private static final String NETWORK_ERROR_LINK_FAILURE = "Communications link failure";

    /** 网络异常关键字：目标端口拒绝连接 */
    private static final String NETWORK_ERROR_CONNECTION_REFUSED = "Connection refused";

    /** 空串常量：插件把裸写的 "" 视作魔法值，同时它在这里表达「没有任何内容」的语义 */
    private static final String EMPTY_TEXT = "";

    /** JDBC 驱动类名（来自配置，缺失时用默认值） */
    private static final String DRIVER = ConfigUtil.getDbDriver();

    /** 补全后的连接串 */
    private static final String URL = normalizeUrl(ConfigUtil.getDbUrl());

    /** 数据库用户名 */
    private static final String USER = ConfigUtil.getDbUser();

    /** 数据库密码 */
    private static final String PASSWORD = ConfigUtil.getDbPassword();

    /** 驱动是否加载成功 */
    private static volatile boolean driverReady;

    /** 最近一次失败的描述，供工厂提示用 */
    private static volatile String lastError = EMPTY_TEXT;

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
     *
     * @param raw 配置里读到的原始 URL，可为 null
     * @return 补全后的 URL；原始值为空时返回默认地址
     */
    private static String normalizeUrl(String raw) {
        String url = raw == null ? EMPTY_TEXT : raw.trim();
        if (url.isEmpty()) {
            return DEFAULT_URL;
        }
        if (url.contains(PARAM_MARKER)) {
            return url;
        }
        return url + CONNECTION_PARAMS;
    }

    /**
     * 数据库连接参数（日志展示用，隐藏密码）。
     *
     * @return 便于阅读的连接说明
     */
    public static String describe() {
        return URL + "（用户 " + USER + "）";
    }

    /**
     * 最近一次失败原因。
     *
     * @return 失败描述，成功时为空串
     */
    public static String getLastError() {
        return lastError;
    }

    /**
     * 尝试取一次连接，用于启动时判断数据库是否真的可用（防止配置写了 db 但服务没开）。
     *
     * @return true 表示数据库可用
     */
    public static boolean testConnection() {
        if (!driverReady) {
            return false;
        }
        try {
            return ping();
        } catch (SQLException e) {
            // 库还不存在属于「首次部署」，自动建库后重试一次
            if (e.getErrorCode() == ERROR_CODE_UNKNOWN_DATABASE) {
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

    /**
     * 真正取一次连接做可用性探测。
     *
     * @return 连接有效返回 true
     * @throws SQLException 连接失败时抛出，由调用方翻译提示
     */
    private static boolean ping() throws SQLException {
        try (Connection connection = DriverManager.getConnection(URL, USER, PASSWORD)) {
            return connection.isValid(VALIDATION_TIMEOUT_SECONDS);
        }
    }

    /**
     * 取一个可用连接，供 DAO 执行 SQL。
     *
     * @return 数据库连接，调用方负责关闭
     * @throws SQLException 驱动未就绪或连接失败
     */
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
     *
     * @throws SQLException 建表失败时抛出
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
     *
     * @throws SQLException 建库失败时抛出
     */
    private static void createDatabase() throws SQLException {
        String database = extractDatabaseName(URL);
        if (database.isEmpty()) {
            return;
        }
        int hostEnd = URL.indexOf("/", MYSQL_URL_PREFIX.length());
        String serverUrl = URL.substring(0, hostEnd) + SERVER_CONNECTION_PARAMS;
        try (Connection connection = DriverManager.getConnection(serverUrl, USER, PASSWORD);
             Statement statement = connection.createStatement()) {
            statement.executeUpdate("CREATE DATABASE IF NOT EXISTS `" + database
                    + "` DEFAULT CHARACTER SET utf8mb4");
        }
    }

    /**
     * 从 JDBC URL 中取出库名。
     *
     * @param url 完整 JDBC URL
     * @return 库名；URL 里没有库名时返回空串
     */
    private static String extractDatabaseName(String url) {
        String rest = url.substring(url.indexOf("//") + 2);
        int slash = rest.indexOf('/');
        if (slash < 0) {
            return EMPTY_TEXT;
        }
        String database = rest.substring(slash + 1);
        int questionMark = database.indexOf(PARAM_MARKER);
        if (questionMark >= 0) {
            database = database.substring(0, questionMark);
        }
        return database.trim();
    }

    /**
     * 把 JDBC 异常翻译成用户能看懂的提示。
     *
     * @param e 数据库异常
     * @return 中文提示
     */
    public static String friendlyMessage(SQLException e) {
        String message = e.getMessage() == null ? EMPTY_TEXT : e.getMessage();
        if (e.getErrorCode() == ERROR_CODE_ACCESS_DENIED) {
            return "数据库账号或密码错误，请检查 application.properties 中的 db.user / db.password";
        }
        if (e.getErrorCode() == ERROR_CODE_UNKNOWN_DATABASE) {
            return "数据库 campus_reserve 不存在且自动创建失败";
        }
        if (message.contains(NETWORK_ERROR_LINK_FAILURE) || message.contains(NETWORK_ERROR_CONNECTION_REFUSED)) {
            return "连不上数据库服务（localhost:3306），请确认 MySQL 已启动";
        }
        return "数据库异常：" + message;
    }
}
