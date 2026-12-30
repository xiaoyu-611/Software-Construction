package com.example.javaschoolresourcemanagement.common;

/**
 * 统一业务操作返回结果封装（MVC 各层之间传递结果的载体）
 * <p>
 * 成功用 {@code success(String)} 或 {@code success(String, T)} 构造，失败一律用 {@code fail(String)}；
 * 构造器私有，保证对象只能由工厂方法产生，不会出现「success=true 却带着错误消息」这种自相矛盾的状态。
 *
 * @param <T> 业务数据类型
 * @author 12421
 */
public class Result<T> {

    /** 是否成功 */
    private final boolean success;

    /** 提示信息（中文，直接展示给用户） */
    private final String msg;

    /** 业务数据（失败时为 null） */
    private final T data;

    /**
     * 唯一构造入口，只允许本类的静态工厂方法调用。
     *
     * @param success 是否成功
     * @param msg     提示信息
     * @param data    业务数据，可为 null
     */
    private Result(boolean success, String msg, T data) {
        this.success = success;
        this.msg = msg;
        this.data = data;
    }

    /**
     * 成功并携带业务数据（最常用的完整形式）。
     *
     * @param msg  提示信息
     * @param data 业务数据，可为 null
     * @param <T>  业务数据类型
     * @return 成功的结果对象
     */
    public static <T> Result<T> success(String msg, T data) {
        return new Result<>(true, msg, data);
    }

    /**
     * 只需要提示语的成功（业务数据为 null）。
     *
     * @param msg 提示信息
     * @param <T> 业务数据类型
     * @return 成功的结果对象
     */
    public static <T> Result<T> success(String msg) {
        return new Result<>(true, msg, null);
    }

    /**
     * 失败结果，业务数据固定为 null。
     *
     * @param msg 失败原因
     * @param <T> 业务数据类型
     * @return 失败的结果对象
     */
    public static <T> Result<T> fail(String msg) {
        return new Result<>(false, msg, null);
    }

    /**
     * 判断本次操作是否成功。
     *
     * @return true 表示成功
     */
    public boolean isSuccess() {
        return success;
    }

    /**
     * 取提示信息。
     *
     * @return 提示信息
     */
    public String getMsg() {
        return msg;
    }

    /**
     * 取业务数据。
     *
     * @return 业务数据，失败时为 null
     */
    public T getData() {
        return data;
    }

    @Override
    public String toString() {
        return getClass().getSimpleName()
                + "{success=" + success
                + ", msg='" + msg + '\''
                + ", data=" + data
                + '}';
    }
}
