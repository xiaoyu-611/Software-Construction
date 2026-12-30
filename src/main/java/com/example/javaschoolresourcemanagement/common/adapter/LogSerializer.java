package com.example.javaschoolresourcemanagement.common.adapter;

/**
 * 日志序列化适配器接口（任务 18 适配器模式）
 * <p>
 * @author 12421
 * 背景：任务 16 的 {@code ObjectReflectUtil.objectToString} 是一个静态方法工具，
 * 它很难被替换、也不好做单元测试替身。这里用一个「对象适配器」把它适配成接口：
 * <ul>
 *   <li>切面只依赖 {@code LogSerializer} 这个抽象，不直接引用具体实现；</li>
 *   <li>想换成 JSON 序列化、或退化成直接用 toString，只要再写一个实现类，
 *       切面、业务代码一行都不用改（对扩展开放，对修改关闭）。</li>
 * </ul>
 */
public interface LogSerializer {

    /**
     * 把任意对象序列化成可写入日志的字符串；null 由实现自行决定返回空串还是 "null"。
     *
     * @param target 待序列化的对象
     * @return 序列化后的字符串
     */
    String serialize(Object target);
}
