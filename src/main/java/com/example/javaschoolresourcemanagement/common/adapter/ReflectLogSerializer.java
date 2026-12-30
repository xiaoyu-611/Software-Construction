package com.example.javaschoolresourcemanagement.common.adapter;

import com.example.javaschoolresourcemanagement.common.util.ObjectReflectUtil;

/**
 * 反射序列化适配器（任务 18 适配器模式 —— 对象适配器）
 * @author 12421
 * <p>
 * 把已有的静态工具 {@link ObjectReflectUtil#objectToString(Object)} 适配成 {@link LogSerializer} 接口，
 * 既复用了任务 16 的反射能力，又让切面面向抽象编程。
 */
public class ReflectLogSerializer implements LogSerializer {

    @Override
    public String serialize(Object target) {
        if (target == null) {
            return "";
        }
        // 被适配者：静态工具方法；适配者：本类；目标接口：LogSerializer
        return ObjectReflectUtil.objectToString(target);
    }
}
