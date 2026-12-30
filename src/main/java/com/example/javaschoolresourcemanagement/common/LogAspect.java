package com.example.javaschoolresourcemanagement.common;

import com.example.javaschoolresourcemanagement.common.adapter.LogSerializer;
import com.example.javaschoolresourcemanagement.common.adapter.PlainToStringSerializer;
import com.example.javaschoolresourcemanagement.common.adapter.ReflectLogSerializer;
import com.example.javaschoolresourcemanagement.common.annotation.OperationLog;
import com.example.javaschoolresourcemanagement.dao.DaoFactory;
import com.example.javaschoolresourcemanagement.dao.OperationLogDao;
import com.example.javaschoolresourcemanagement.entity.OperationLogRecord;
import com.example.javaschoolresourcemanagement.entity.User;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * 日志切面（任务 15 V4.2：自定义注解 + 反射手写简易 AOP）
 * <p>
 * 定位：业务方法之外的"横切关注点"。Controller 不再直接调用 Service 方法，
 * 而是统一交给本类 {@link #invoke} 执行，由它负责：
 * <ol>
 *   <li>反射读取目标方法上的 {@link OperationLog} 注解（没有注解则原样放行，不写日志）；</li>
 *   <li>反射执行目标业务方法，拿到返回的 Result；</li>
 *   <li>成功或抛异常都组装 {@link OperationLogRecord}（操作人、时间、方法全限定名、
 *       入参、返回值/异常信息），交给 OperationLogDao 落库；</li>
 *   <li>把业务方法的 Result 原样返回，绝不修改返回值，也不吞掉业务语义。</li>
 * </ol>
 * 约束：纯 JDK 反射实现，不引入 Spring / AspectJ；业务 Service 内部无一行日志代码。
 *
 * @author 12421
 */
public final class LogAspect {

    /** 日志 DAO（单例），构造时已把 operation_log.txt 历史日志读入内存 */
    private static final OperationLogDao LOG_DAO = DaoFactory.getOperationLogDao();

    /** 系统属性名：启动加 -Dlog.serializer=plain 时把序列化实现换成 toString 版（仅供排障） */
    private static final String SERIALIZER_PROPERTY = "log.serializer";

    /** 属性取值：使用纯 toString 序列化实现 */
    private static final String SERIALIZER_PLAIN = "plain";

    /**
     * 对象序列化器：默认用反射适配器。
     * 任务 18 起切面面向 {@link LogSerializer} 抽象编程，换成 JSON / toString 实现无需改切面。
     */
    private static volatile LogSerializer logSerializer = new ReflectLogSerializer();

    /** 工具类，禁止实例化 */
    private LogAspect() {
    }

    /** 替换日志序列化实现（演示适配器可插拔，不影响任何业务代码） */
    public static void setLogSerializer(LogSerializer serializer) {
        if (serializer != null) {
            logSerializer = serializer;
        }
    }

    /*
     * 适配器可插拔的实战入口：默认保持反射实现（对 password 脱敏），
     * 启动时加 -Dlog.serializer=plain 才切成纯 toString 实现。切面与业务代码都不动。
     */
    static {
        if (SERIALIZER_PLAIN.equalsIgnoreCase(System.getProperty(SERIALIZER_PROPERTY))) {
            setLogSerializer(new PlainToStringSerializer());
        }
    }

    // ==================== 对外入口 ====================

    /**
     * 按方法名调用目标对象的方法（Controller 的常用入口）。
     * 方法按"名称 + 参数个数 + 参数类型"匹配，参数为 null 时按个数与其余参数推断。
     *
     * @param target     目标对象，通常是 Service 单例
     * @param methodName 目标方法名
     * @param args       方法入参（可为 null 表示无参）
     * @param currentUser 当前登录用户，仅用于日志记录操作人，可为 null
     */
    public static <T> Result<T> invoke(Object target, String methodName, Object[] args, User currentUser) {
        if (target == null) {
            throw new BusinessException("切面目标对象不能为空！");
        }
        Method method = resolveMethod(target.getClass(), methodName, args);
        return execute(target, method, args, currentUser);
    }

    /**
     * 直接按 Method 调用（底层入口，便于扩展与单测）。
     */
    public static <T> Result<T> execute(Object target, Method method, Object[] args, User currentUser) {
        LocalDateTime operateTime = LocalDateTime.now();
        Object returnValue = null;
        Throwable error = null;

        // 1. 执行目标业务方法，异常不外抛，先记下来
        try {
            method.setAccessible(true);
            returnValue = method.invoke(target, args);
        } catch (InvocationTargetException e) {
            // 反射包装异常，真正的业务异常在 target 里
            error = e.getTargetException();
        } catch (Exception e) {
            error = e;
        }

        // 2. 只有被 @OperationLog 标记的方法才记录日志
        OperationLog annotation = findAnnotation(method);
        if (annotation != null) {
            saveLogQuietly(target, method, args, currentUser, annotation, operateTime, returnValue, error);
        }

        // 3. 异常友好返回（堆栈已写入日志文件，不打印到控制台）
        if (error != null) {
            String reason = error.getMessage() == null ? error.getClass().getSimpleName() : error.getMessage();
            return Result.fail("操作异常：" + reason);
        }
        return asResult(returnValue);
    }

    // ==================== 日志组装与持久化 ====================

    private static void saveLogQuietly(Object target, Method method, Object[] args, User currentUser,
                                       OperationLog annotation, LocalDateTime operateTime,
                                       Object returnValue, Throwable error) {
        try {
            OperationLogRecord record = new OperationLogRecord();
            record.setLogId("LOG-" + UUID.randomUUID());
            record.setUsername(resolveOperator(currentUser, args));
            record.setOperateTime(operateTime);
            record.setMethodFullName(target.getClass().getSimpleName() + "." + method.getName());
            record.setOperationDesc(annotation.value());
            record.setParams(formatArgs(method, args));
            record.setResultInfo(error == null ? describeResult(returnValue) : "执行失败（异常中断）");
            record.setExceptionMsg(error == null ? "" : stackTraceSummary(error));
            LOG_DAO.append(record);
        } catch (RuntimeException e) {
            // 日志写失败不能影响业务结果，只提示一句，不打印堆栈
            System.err.println("操作日志记录失败：" + e.getMessage());
        }
    }

    /**
     * 操作人：优先取当前登录用户；未登录场景（例如登录失败、注册）退化为首个字符串入参，
     * 例如 login("12421", "123456") 记为 username=12421。
     */
    private static String resolveOperator(User currentUser, Object[] args) {
        if (currentUser != null && currentUser.getUsername() != null) {
            return currentUser.getUsername();
        }
        if (args != null) {
            return Arrays.stream(args)
                    .filter(arg -> arg instanceof String && !((String) arg).trim().isEmpty())
                    .map(String.class::cast)
                    .findFirst()
                    .orElse("未知用户");
        }
        return "未知用户";
    }

    /**
     * 入参序列化：任务 16 起统一交给
     * {@link com.example.javaschoolresourcemanagement.common.util.ObjectReflectUtil#objectToString(Object)}
     * 反射生成，不再为每个实体手写拼接；密码参数仍在切面层脱敏。
     */
    private static String formatArgs(Method method, Object[] args) {
        if (args == null || args.length == 0) {
            return "无";
        }
        String body = IntStream.range(0, args.length)
                .mapToObj(i -> isPasswordArg(method.getName(), i) ? "******" : describeArg(args[i]))
                .collect(Collectors.joining(", "));
        return "(" + body + ")";
    }

    /** 单个入参描述：字符串加引号，其余对象交给序列化适配器 */
    private static String describeArg(Object arg) {
        if (arg == null) {
            return "null";
        }
        if (arg instanceof String) {
            return "'" + arg + "'";
        }
        return logSerializer.serialize(arg);
    }

    /** 登录、注册方法的第 2 个参数（下标 1）是密码，日志中必须脱敏 */
    private static boolean isPasswordArg(String methodName, int index) {
        return index == 1 && ("login".equals(methodName) || "register".equals(methodName));
    }

    /** 结果信息：只记成功标志、提示语与数据概要，数据部分由反射工具序列化 */
    private static String describeResult(Object returnValue) {
        if (!(returnValue instanceof Result<?> result)) {
            return "返回值为空或非 Result 类型";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("success=").append(result.isSuccess())
                .append("，msg=").append(result.getMsg());
        if (result.getData() != null) {
            sb.append("，data=").append(logSerializer.serialize(result.getData()));
        }
        return sb.toString();
    }

    /** 异常摘要：保留前 3 帧，足够定位问题且不把整份堆栈塞进一行文本 */
    private static String stackTraceSummary(Throwable error) {
        StringWriter writer = new StringWriter();
        error.printStackTrace(new PrintWriter(writer));
        String trace = writer.toString().replace("\r", "");
        return Arrays.stream(trace.split("\n"))
                .filter(line -> !line.trim().isEmpty())
                .limit(3)
                .collect(Collectors.joining(" <- "));
    }

    // ==================== 方法解析与注解读取 ====================

    /** 按名称 + 参数个数 + 参数类型匹配目标方法；多个同名候选时优先带注解的那个 */
    private static Method resolveMethod(Class<?> clazz, String methodName, Object[] args) {
        Object[] safeArgs = args == null ? new Object[0] : args;
        return Arrays.stream(clazz.getMethods())
                .filter(m -> m.getName().equals(methodName))
                .filter(m -> m.getParameterCount() == safeArgs.length)
                .filter(m -> isTypeMatched(m.getParameterTypes(), safeArgs))
                .min(Comparator.comparing(m -> findAnnotation(m) == null))
                .orElseThrow(() -> new BusinessException(
                        "未找到方法：" + clazz.getSimpleName() + "." + methodName
                                + "，参数个数=" + safeArgs.length));
    }

    private static boolean isTypeMatched(Class<?>[] parameterTypes, Object[] args) {
        return IntStream.range(0, parameterTypes.length)
                .allMatch(i -> args[i] == null
                        || parameterTypes[i].isPrimitive()
                        || parameterTypes[i].isInstance(args[i]));
    }

    /**
     * 读取方法上的 @OperationLog：先看实现类方法，再回退到接口声明的同签名方法，
     * 这样注解写在接口或实现类任一处都能被识别。
     */
    private static OperationLog findAnnotation(Method method) {
        OperationLog annotation = method.getAnnotation(OperationLog.class);
        if (annotation != null) {
            return annotation;
        }
        return Arrays.stream(method.getDeclaringClass().getInterfaces())
                .map(face -> declaredMethodOrNull(face, method))
                .filter(Optional::isPresent)
                .map(Optional::get)
                .map(m -> m.getAnnotation(OperationLog.class))
                .filter(java.util.Objects::nonNull)
                .findFirst()
                .orElse(null);
    }

    private static Optional<Method> declaredMethodOrNull(Class<?> face, Method method) {
        try {
            return Optional.of(face.getMethod(method.getName(), method.getParameterTypes()));
        } catch (NoSuchMethodException e) {
            return Optional.empty();
        }
    }

    /** 把业务方法返回值统一转型为 Result，保证上层拿到的东西和直接调用 Service 完全一致 */
    @SuppressWarnings("unchecked")
    private static <T> Result<T> asResult(Object returnValue) {
        if (returnValue instanceof Result) {
            return (Result<T>) returnValue;
        }
        return Result.fail("业务方法返回值不是 Result 类型，切面无法返回：" + returnValue);
    }
}
