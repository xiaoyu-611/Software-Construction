package com.example.javaschoolresourcemanagement.common.adapter;

/**
 * 朴素字符串序列化适配器（任务 18）
 * @author 12421
 * <p>
 * 直接使用对象自己的 toString。它是可替换实现的示例：
 * 想让日志更紧凑、或排查反射工具的问题时，把切面的序列化器切成本类即可，
 * 不需要改动 LogAspect 与任何业务代码。
 * <p>
 * 注意：{@code User.toString()} 含明文密码，正式环境请保持默认的
 * {@code ReflectLogSerializer}（它对 password 字段做了脱敏），本类仅作对比演示。
 *
 * @author 12421
 */
public class PlainToStringSerializer implements LogSerializer {

    @Override
    public String serialize(Object target) {
        return target == null ? "" : String.valueOf(target);
    }
}
