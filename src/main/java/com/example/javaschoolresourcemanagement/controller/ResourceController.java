package com.example.javaschoolresourcemanagement.controller;

import com.example.javaschoolresourcemanagement.common.BusinessException;
import com.example.javaschoolresourcemanagement.common.LogAspect;
import com.example.javaschoolresourcemanagement.common.Result;
import com.example.javaschoolresourcemanagement.entity.CampusResource;
import com.example.javaschoolresourcemanagement.entity.User;
import com.example.javaschoolresourcemanagement.service.ResourceService;
import com.example.javaschoolresourcemanagement.service.ServiceFactory;

import java.util.List;
import java.util.Map;

/**
 * 资源控制器（MVC-Controller）
 * <p>
 * 职责：接收 AdminView / StudentView 传入的表单参数，做简单非空校验，
 * 调用 ResourceService 完成业务，返回 Result；不直接操作 Dao，也不打印任何内容。
 *
 * @author 12421
 */
public class ResourceController {

    /** 通过服务工厂获取业务服务 */
    private final ResourceService resourceService = ServiceFactory.getResourceService();

    /** 新增资源（管理员） */
    public Result<CampusResource> addResource(String name, String type, String location,
                                              String description, User currentUser) {
        try {
            if (isBlank(name)) {
                return Result.fail("资源名称不能为空！");
            }
            return LogAspect.invoke(resourceService, "addResource",
                    new Object[]{name.trim(), type.trim(), location.trim(), description.trim(), currentUser},
                    currentUser);
        } catch (BusinessException e) {
            return Result.fail(e.getMessage());
        }
    }

    /** 查看全部资源（管理员） */
    public Result<List<CampusResource>> listAll(User currentUser) {
        try {
            return resourceService.findAll(currentUser);
        } catch (BusinessException e) {
            return Result.fail(e.getMessage());
        }
    }

    /** 查看可预约资源（学生） */
    public Result<List<CampusResource>> listAvailable() {
        try {
            return resourceService.findAvailable();
        } catch (BusinessException e) {
            return Result.fail(e.getMessage());
        }
    }

    /**
     * 查看全部资源的编号 → 名称映射，供预约列表展示资源名称（只读）
     */
    public Result<Map<String, String>> resourceNameMap() {
        try {
            return resourceService.findNameMap();
        } catch (BusinessException e) {
            return Result.fail(e.getMessage());
        }
    }

    /** 按 ID 查询单个资源 */
    public Result<CampusResource> findById(String id) {
        try {
            if (isBlank(id)) {
                return Result.fail("资源ID不能为空！");
            }
            return resourceService.findById(id.trim());
        } catch (BusinessException e) {
            return Result.fail(e.getMessage());
        }
    }

    /** 修改资源（管理员），空字符串表示该字段不修改 */
    public Result<Void> updateResource(String id, String name, String type, String location,
                                       String description, String statusStr, User currentUser) {
        try {
            if (isBlank(id)) {
                return Result.fail("资源ID不能为空！");
            }
            return LogAspect.invoke(resourceService, "updateResource",
                    new Object[]{id.trim(), name, type, location, description, statusStr, currentUser},
                    currentUser);
        } catch (BusinessException e) {
            return Result.fail(e.getMessage());
        }
    }

    /** 删除资源（管理员） */
    public Result<Void> deleteResource(String id, User currentUser) {
        try {
            if (isBlank(id)) {
                return Result.fail("资源ID不能为空！");
            }
            return LogAspect.invoke(resourceService, "deleteResource",
                    new Object[]{id.trim(), currentUser}, currentUser);
        } catch (BusinessException e) {
            return Result.fail(e.getMessage());
        }
    }

    /** 按名称模糊查询资源 */
    public Result<List<CampusResource>> searchByName(String keyword) {
        try {
            if (isBlank(keyword)) {
                return Result.fail("搜索关键词不能为空！");
            }
            return resourceService.searchByName(keyword.trim());
        } catch (BusinessException e) {
            return Result.fail(e.getMessage());
        }
    }

    private boolean isBlank(String text) {
        return text == null || text.trim().isEmpty();
    }
}
