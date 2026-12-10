package com.example.javaschoolresourcemanagement.common;

/**
 * 统一业务操作返回结果封装（MVC 各层之间传递结果的载体）
 * @param <T> 业务数据类型
 */
public class Result<T> {
    private boolean success;   // 是否成功
    private String msg;        // 提示信息（中文）
    private T data;            // 业务数据（失败时为 null）

    private Result(boolean success, String msg, T data) {
        this.success = success;
        this.msg = msg;
        this.data = data;
    }

    // ---------- 成功静态工厂 ----------
    public static <T> Result<T> success(T data) {
        return new Result<>(true, "操作成功", data);
    }

    public static <T> Result<T> success(String msg) {
        return new Result<>(true, msg, null);
    }

    public static <T> Result<T> success(String msg, T data) {
        return new Result<>(true, msg, data);
    }

    // ---------- 失败静态工厂 ----------
    public static <T> Result<T> fail(String msg) {
        return new Result<>(false, msg, null);
    }

    // ---------- getter ----------
    public boolean isSuccess() { return success; }
    public String getMsg() { return msg; }
    public T getData() { return data; }

    @Override
    public String toString() {
        return "common.Result{" +
                "success=" + success +
                ", msg='" + msg + '\'' +
                ", data=" + data +
                '}';
    }
}
