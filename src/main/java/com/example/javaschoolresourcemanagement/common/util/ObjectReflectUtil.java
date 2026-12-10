package com.example.javaschoolresourcemanagement.common.util;

import com.example.javaschoolresourcemanagement.common.BusinessException;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 通用对象反射工具（任务 16 V4.3）
 * <p>
 * 目标：用纯 JDK 反射解决「对象转字符串、对象属性拷贝、对象字段判空」这三类在各个实体上
 * 重复出现的样板代码。工具与具体实体解耦，新增实体（User、CampusResource、ReserveRecord、
 * OperationLogRecord、各种 DTO）无须改一行工具代码即可直接使用。
 * <p>
 * 设计约定：
 * <ul>
 *   <li>静态工具类：私有构造，禁止实例化；</li>
 *   <li>只处理常规私有字段 + 标准 get/set，跳过静态字段与编译器合成字段；</li>
 *   <li>反射异常一律安全降级，不把底层堆栈抛给上层。</li>
 * </ul>
 */
public final class ObjectReflectUtil {

    /** 敏感字段关键字：命中则不输出真实值，避免密码等写入日志 */
    private static final String SENSITIVE_KEYWORD = "password";

    private ObjectReflectUtil() {
    }

    // ==================== 方法 1：对象转可读字符串 ====================

    /**
     * 反射遍历对象所有 getter，拼成 {@code 类名{字段=值, ...}} 形式的可读字符串。
     * <p>
     * 空对象返回 ""；字段值为 null 输出 null；字符串带单引号；集合/映射只输出类型与规模，
     * 避免把整份列表展开；password 类字段统一脱敏。
     * <p>
     * 用途：日志切面把入参与 Result 数据序列化后写入 operation_log.txt。
     */
    public static String objectToString(Object obj) {
        if (obj == null) {
            return "";
        }
        // 基础类型、字符串、时间、枚举不必走反射，直接给值
        if (obj instanceof CharSequence || obj instanceof Number || obj instanceof Boolean
                || obj instanceof Character || obj instanceof Enum
                || obj instanceof java.time.temporal.Temporal) {
            return String.valueOf(obj);
        }
        // 集合与映射只看规模，不逐个展开
        if (obj instanceof Collection) {
            return obj.getClass().getSimpleName() + "(size=" + ((Collection<?>) obj).size() + ")";
        }
        if (obj instanceof Map) {
            return obj.getClass().getSimpleName() + "(size=" + ((Map<?, ?>) obj).size() + ")";
        }
        try {
            List<String> parts = new ArrayList<>();
            for (Method getter : obj.getClass().getMethods()) {
                if (!isGetter(getter)) {
                    continue;
                }
                String field = resolveFieldName(getter);
                parts.add(field + "=" + formatValue(field, readByGetter(getter, obj)));
            }
            if (parts.isEmpty()) {
                // 没有任何 getter 的类，退化为它自己的 toString
                return String.valueOf(obj);
            }
            // 按字段名排序，保证同一对象多次输出顺序一致（getMethods 顺序由 JVM 决定，不可依赖）
            parts.sort(Comparator.naturalOrder());
            return obj.getClass().getSimpleName() + "{" + String.join(", ", parts) + "}";
        } catch (RuntimeException e) {
            // 反射失败安全降级为默认 toString，不中断业务流程
            return String.valueOf(obj);
        }
    }

    // ==================== 方法 2：通用属性拷贝 ====================

    /**
     * 通用对象属性拷贝：把 source 中与 targetCls 同名、同类型（含自动装箱）的属性复制过去。
     * <p>
     * 目标类缺少该字段、类型不兼容、setter 缺失，统统跳过且不报错；
     * 只有「目标类无法实例化」这类结构性错误才包装成业务异常提示。
     */
    public static <T> T copyProperties(Object source, Class<T> targetCls) {
        if (source == null || targetCls == null) {
            return null;
        }
        T target;
        try {
            target = targetCls.getDeclaredConstructor().newInstance();
        } catch (ReflectiveOperationException e) {
            throw new BusinessException("对象拷贝失败：" + targetCls.getSimpleName() + " 缺少可访问的无参构造方法", e);
        }

        Map<String, Method> setters = collectSetters(targetCls);
        for (Method getter : source.getClass().getMethods()) {
            if (!isGetter(getter)) {
                continue;
            }
            Method setter = setters.get(resolveFieldName(getter));
            if (setter == null) {
                continue;
            }
            // 按声明类型判断兼容性（而不是运行时的值），这样 null 字段也能安全拷贝
            Class<?> targetType = wrap(setter.getParameterTypes()[0]);
            Class<?> sourceType = wrap(getter.getReturnType());
            if (!targetType.isAssignableFrom(sourceType)) {
                continue;
            }
            try {
                setter.invoke(target, getter.invoke(source));
            } catch (IllegalAccessException | InvocationTargetException e) {
                // 单字段失败只跳过，不影响其他字段拷贝
            }
        }
        return target;
    }

    // ==================== 方法 3：字段是否全空 ====================

    /**
     * 反射判断对象的所有成员字段是否全部为 null（含父类字段，忽略静态字段）。
     * <p>
     * null 对象视为"全空"；用于入参对象的快速空校验。
     */
    public static boolean isAllFieldNull(Object obj) {
        if (obj == null) {
            return true;
        }
        for (Class<?> clazz = obj.getClass(); clazz != null && clazz != Object.class; clazz = clazz.getSuperclass()) {
            for (Field field : clazz.getDeclaredFields()) {
                if (field.isSynthetic() || Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    if (field.get(obj) != null) {
                        return false;
                    }
                } catch (IllegalAccessException e) {
                    // 单个字段读不到就当未知，继续判断其余字段
                }
            }
        }
        return true;
    }

    // ==================== 内部辅助 ====================

    /** 标准 getter：getXxx() 无参，或 boolean 的 isXxx() 无参；排除 getClass() */
    private static boolean isGetter(Method method) {
        if (method.getParameterCount() != 0 || method.getReturnType() == void.class) {
            return false;
        }
        String name = method.getName();
        if ("getClass".equals(name)) {
            return false;
        }
        if (name.startsWith("get") && name.length() > 3) {
            return true;
        }
        return name.startsWith("is") && name.length() > 2 && method.getReturnType() == boolean.class;
    }

    /** getUsername → username，getURL → URL（遵循 JavaBeans 首字母缩写规则） */
    private static String resolveFieldName(Method getter) {
        String name = getter.getName();
        String raw = name.startsWith("get") ? name.substring(3) : name.substring(2);
        if (raw.length() > 1 && Character.isUpperCase(raw.charAt(1)) && Character.isUpperCase(raw.charAt(0))) {
            return raw;
        }
        return Character.toLowerCase(raw.charAt(0)) + raw.substring(1);
    }

    /** 收集目标类的 setter：字段名 → setter 方法 */
    private static Map<String, Method> collectSetters(Class<?> targetCls) {
        Map<String, Method> setters = new HashMap<>();
        for (Method method : targetCls.getMethods()) {
            if (!method.getName().startsWith("set") || method.getName().length() <= 3
                    || method.getParameterCount() != 1) {
                continue;
            }
            String raw = method.getName().substring(3);
            String field = raw.length() > 1 && Character.isUpperCase(raw.charAt(1)) && Character.isUpperCase(raw.charAt(0))
                    ? raw
                    : Character.toLowerCase(raw.charAt(0)) + raw.substring(1);
            setters.putIfAbsent(field, method);
        }
        return setters;
    }

    private static Object readByGetter(Method getter, Object obj) {
        try {
            return getter.invoke(obj);
        } catch (IllegalAccessException | InvocationTargetException e) {
            return null;
        }
    }

    /** 字段值格式化：敏感字段脱敏，字符串加引号，null 显式输出 null */
    private static String formatValue(String fieldName, Object value) {
        if (fieldName.toLowerCase().contains(SENSITIVE_KEYWORD)) {
            return "******";
        }
        if (value == null) {
            return "null";
        }
        if (value instanceof CharSequence) {
            return "'" + value + "'";
        }
        if (value instanceof Collection) {
            return value.getClass().getSimpleName() + "(size=" + ((Collection<?>) value).size() + ")";
        }
        return String.valueOf(value);
    }

    /** 基本类型归一为包装类型，便于 isAssignableFrom 判断（类加载时构建一次） */
    private static final Map<Class<?>, Class<?>> PRIMITIVE_WRAPPER = new HashMap<>();

    static {
        PRIMITIVE_WRAPPER.put(int.class, Integer.class);
        PRIMITIVE_WRAPPER.put(long.class, Long.class);
        PRIMITIVE_WRAPPER.put(double.class, Double.class);
        PRIMITIVE_WRAPPER.put(float.class, Float.class);
        PRIMITIVE_WRAPPER.put(short.class, Short.class);
        PRIMITIVE_WRAPPER.put(byte.class, Byte.class);
        PRIMITIVE_WRAPPER.put(char.class, Character.class);
        PRIMITIVE_WRAPPER.put(boolean.class, Boolean.class);
    }

    private static Class<?> wrap(Class<?> type) {
        return type.isPrimitive() ? PRIMITIVE_WRAPPER.getOrDefault(type, type) : type;
    }
}
