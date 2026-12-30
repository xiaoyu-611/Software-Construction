package com.example.javaschoolresourcemanagement.service;

import com.example.javaschoolresourcemanagement.common.Result;
import com.example.javaschoolresourcemanagement.common.annotation.OperationLog;
import com.example.javaschoolresourcemanagement.entity.CampusResource;
import com.example.javaschoolresourcemanagement.entity.User;

import java.util.List;
import java.util.Map;

/**
 * 校园资源服务接口
 * <p>
 * 任务 18：写操作的 {@code @OperationLog} 注解上移到接口方法上，
 * 实现类与装饰器都无需重复声明，切面统一在接口层识别。
 * <p>
 * 注意：写操作由 Controller 交给 {@code LogAspect.invoke(service, "方法名", ...)} 反射派发，
 * 静态分析看不到方法名与方法体的关联，因此这三个方法标注 {@code @SuppressWarnings("unused")}
 * 说明"确实有人调用"，并非真的死代码。
 *
 * @author 12421
 */
public interface ResourceService {

    /**
     * 新增校园资源（仅管理员）。
     *
     * @param name        资源名称
     * @param type        资源类型（教室/实验室/设备/场地）
     * @param location    位置描述
     * @param description 简要描述
     * @param currentUser 当前登录用户，用于权限校验与日志记录
     * @return 成功时携带新增后的资源
     */
    @SuppressWarnings("unused")
    @OperationLog("新增校园资源")
    Result<CampusResource> addResource(String name, String type, String location,
                                       String description, User currentUser);

    /**
     * 查询全部资源（管理员视图）。
     *
     * @param currentUser 当前登录用户，用于权限校验
     * @return 资源列表
     */
    Result<List<CampusResource>> findAll(User currentUser);

    /**
     * 查询当前可预约的资源（学生视图）。
     *
     * @return 状态为 AVAILABLE 的资源列表
     */
    Result<List<CampusResource>> findAvailable();

    /**
     * 查询全部资源的「资源编号 → 资源名称」映射，供预约列表展示资源名称使用。
     * <p>
     * 只读查询，不做管理员权限校验（仅返回编号与名称两个展示字段）。
     *
     * @return 成功时携带 资源编号 → 资源名称 映射，无资源时为空 Map
     */
    Result<Map<String, String>> findNameMap();

    /**
     * 按编号查询单个资源。
     *
     * @param id 资源编号
     * @return 成功时携带资源对象
     */
    Result<CampusResource> findById(String id);

    /**
     * 修改资源信息（仅管理员）。
     *
     * @param id          资源编号
     * @param name        新的资源名称
     * @param type        新的资源类型
     * @param location    新的位置描述
     * @param description 新的简要描述
     * @param statusStr   新的状态文本（AVAILABLE/OCCUPIED/DISABLED），为 null 表示不修改
     * @param currentUser 当前登录用户
     * @return 成功时不含数据
     */
    @SuppressWarnings("unused")
    @OperationLog("修改校园资源")
    Result<Void> updateResource(String id, String name, String type, String location,
                                String description, String statusStr, User currentUser);

    /**
     * 删除资源（仅管理员，且要求该资源不存在已通过的预约）。
     *
     * @param id          资源编号
     * @param currentUser 当前登录用户
     * @return 成功时不含数据
     */
    @SuppressWarnings("unused")
    @OperationLog("删除校园资源")
    Result<Void> deleteResource(String id, User currentUser);

    /**
     * 按名称关键字模糊查询。
     *
     * @param keyword 关键词，不能为空
     * @return 名称包含关键词的资源列表
     */
    Result<List<CampusResource>> searchByName(String keyword);
}
