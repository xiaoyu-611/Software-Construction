package com.example.javaschoolresourcemanagement.entity;

import java.time.LocalDateTime;

/**
 * 用户实体类，仅承载数据，无业务逻辑
 * <p>
 * role 取值为 admin / student；password 在 toString 中已做脱敏，避免写日志时泄露明文。
 * <p>
 * 纯数据载体：getter/setter 按 JavaBean 规范全量保留（供反射工具、JSP EL 使用），
 * 主流程未必逐个调用，因此整体抑制“未使用”提示。
 *
 * @author 12421
 */
@SuppressWarnings("unused")
public class User {

    /** 管理员角色标识，role 字段的两个合法取值之一（另一个是 student） */
    public static final String ROLE_ADMIN = "admin";

    /** 登录账号，同时作为业务主键 */
    private String username;

    /** 登录密码（演示项目明文存储，正式项目应加密后保存） */
    private String password;

    /** 角色：admin 管理员 / student 学生 */
    private String role;

    /** 注册时间 */
    private LocalDateTime registerTime;

    /** 无参构造，供 DAO 反射创建空对象 */
    public User() {
    }

    /**
     * 全参构造。
     *
     * @param username     登录账号
     * @param password     登录密码
     * @param role         角色（admin / student）
     * @param registerTime 注册时间
     */
    public User(String username, String password, String role, LocalDateTime registerTime) {
        this.username = username;
        this.password = password;
        this.role = role;
        this.registerTime = registerTime;
    }

    /**
     * @return 登录账号
     */
    public String getUsername() {
        return username;
    }

    /**
     * @param username 登录账号
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * @return 登录密码
     */
    public String getPassword() {
        return password;
    }

    /**
     * @param password 登录密码
     */
    public void setPassword(String password) {
        this.password = password;
    }

    /**
     * @return 角色（admin / student）
     */
    public String getRole() {
        return role;
    }

    /**
     * @param role 角色（admin / student）
     */
    public void setRole(String role) {
        this.role = role;
    }

    /**
     * @return 注册时间
     */
    public LocalDateTime getRegisterTime() {
        return registerTime;
    }

    /**
     * @param registerTime 注册时间
     */
    public void setRegisterTime(LocalDateTime registerTime) {
        this.registerTime = registerTime;
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "{"
                + "username='" + username + '\''
                + ", password='******'"
                + ", role='" + role + '\''
                + ", registerTime=" + registerTime
                + '}';
    }
}
