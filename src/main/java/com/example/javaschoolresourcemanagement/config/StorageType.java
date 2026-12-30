package com.example.javaschoolresourcemanagement.config;

/**
 * 存储类型枚举（任务 19）
 * <p>
 * 配置文件中 storageType 的合法取值只有 file / db 两种；
 * 任何空值、拼写错误、非法值都统一降级为 {@link #FILE}，保证系统永远能启动。
 *
 * @author 12421
 */
public enum StorageType {

    /** 序列化文件存储（基础版） */
    FILE("file", "文件存储"),

    /** JDBC 数据库存储（加分拓展） */
    DB("db", "数据库存储");

    private final String code;
    private final String label;

    StorageType(String code, String label) {
        this.code = code;
        this.label = label;
    }

    public String getCode() {
        return code;
    }

    public String getLabel() {
        return label;
    }

    /**
     * 解析配置值，非法值一律降级为 FILE。
     *
     * @param raw 配置原文，可能为 null / 空 / 大小写混写 / 乱写
     * @return 永远返回一个可用值
     */
    public static StorageType from(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return FILE;
        }
        String value = raw.trim().toLowerCase();
        for (StorageType type : values()) {
            if (type.code.equals(value)) {
                return type;
            }
        }
        System.err.println("[配置容错] storageType=\"" + raw + "\" 不是合法值（只支持 file / db），已自动降级为 file。");
        return FILE;
    }
}
