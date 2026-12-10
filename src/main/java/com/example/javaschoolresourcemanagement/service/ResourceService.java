package com.example.javaschoolresourcemanagement.service;

import com.example.javaschoolresourcemanagement.common.Result;
import com.example.javaschoolresourcemanagement.common.annotation.OperationLog;
import com.example.javaschoolresourcemanagement.entity.CampusResource;
import com.example.javaschoolresourcemanagement.entity.User;

import java.util.List;

/**
 * 校园资源服务接口
 * <p>
 * 任务 18：写操作的 {@code @OperationLog} 注解上移到接口方法上，
 * 实现类与装饰器都无需重复声明，切面统一在接口层识别。
 */
public interface ResourceService {

    @OperationLog("新增校园资源")
    Result<CampusResource> addResource(String name, String type, String location,
                                       String description, User currentUser);

    Result<List<CampusResource>> findAll(User currentUser);

    Result<List<CampusResource>> findAvailable();

    Result<CampusResource> findById(String id);

    @OperationLog("修改校园资源")
    Result<Void> updateResource(String id, String name, String type, String location,
                                String description, String statusStr, User currentUser);

    @OperationLog("删除校园资源")
    Result<Void> deleteResource(String id, User currentUser);

    Result<List<CampusResource>> searchByName(String keyword);
}
