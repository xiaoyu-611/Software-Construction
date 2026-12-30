package com.example.javaschoolresourcemanagement.common.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 操作日志注解（任务 15 V4.2 自定义注解）
 * <p>
 * 作用：把「记日志」这个横切关注点从业务方法内部抽离出来。
 * 业务方法只需要标注一行注解，LogAspect 会在运行时通过反射读到它，
 * 自动采集操作人、入参、返回结果与异常信息并持久化，业务代码零侵入。
 * <p>
 * retention = RUNTIME 是必须的：默认的 CLASS 级别在运行时会被擦除，
 * 反射拿不到注解，切面就失效了。
 *
 * @author 12421
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface OperationLog {

    /**
     * 操作描述，例如：「新增校园资源」「提交预约申请」「审核预约通过」。
     *
     * @return 写入日志 operationDesc 字段的中文描述
     */
    String value();
}
