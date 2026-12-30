package com.example.javaschoolresourcemanagement.service;

import com.example.javaschoolresourcemanagement.common.BusinessException;
import com.example.javaschoolresourcemanagement.common.Result;
import com.example.javaschoolresourcemanagement.common.annotation.OperationLog;
import com.example.javaschoolresourcemanagement.dao.DaoFactory;
import com.example.javaschoolresourcemanagement.dao.ReserveDao;
import com.example.javaschoolresourcemanagement.dao.ResourceDao;
import com.example.javaschoolresourcemanagement.entity.CampusResource;
import com.example.javaschoolresourcemanagement.entity.ReserveRecord;
import com.example.javaschoolresourcemanagement.entity.User;
import com.example.javaschoolresourcemanagement.enums.ReserveStatus;
import com.example.javaschoolresourcemanagement.enums.ResourceStatus;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

/**
 * 校园资源业务实现（饿汉式单例，任务 12 起由 ServiceFactory 统一分发）
 * <p>
 * 负责资源的增删改查与状态流转；删除前会检查是否存在已通过的预约，避免产生悬挂数据。
 *
 * @author 12421
 */
public class ResourceServiceImpl implements ResourceService {

    /** 饿汉式单例：类加载时创建唯一实例 */
    private static final ResourceServiceImpl INSTANCE = new ResourceServiceImpl();

    /** 任务 17：写时复制列表，多线程读写安全 */
    private final List<CampusResource> resourceList = new CopyOnWriteArrayList<>();
    private final ResourceDao resourceDao = DaoFactory.getResourceDao();
    private final ReserveDao reserveDao = DaoFactory.getReserveRecordDao();

    /** 私有构造，禁止外部 new；DAO 统一由工厂获取 */
    private ResourceServiceImpl() {
        this.resourceList.addAll(resourceDao.loadAll());
    }

    public static ResourceService getInstance() {
        return INSTANCE;
    }

    /**
     * 以文件为准刷新内存副本：预约审核会修改资源状态（占用/释放），
     * 刷新后可保证资源模块展示到最新的联动状态。
     */
    private void refresh() {
        resourceList.clear();
        resourceList.addAll(resourceDao.loadAll());
    }

    private void checkAdmin(User currentUser) {
        if (currentUser == null || !User.ROLE_ADMIN.equals(currentUser.getRole())) {
            throw new BusinessException("无权限执行该操作！");
        }
    }

    @OperationLog("新增校园资源")
    @Override
    public synchronized Result<CampusResource> addResource(String name, String type, String location,
                                              String description, User currentUser) {
        try {
            checkAdmin(currentUser);
            refresh();
            if (name == null || name.trim().isEmpty()) {
                return Result.fail("资源名称不能为空！");
            }
            String id = "R-" + UUID.randomUUID();
            CampusResource resource = new CampusResource(id, name, type,
                    ResourceStatus.AVAILABLE, location, description);
            resourceList.add(resource);
            resourceDao.append(resource);
            return Result.success("资源新增成功！", resource);
        } catch (BusinessException e) {
            return Result.fail(e.getMessage());
        }
    }

    @Override
    public synchronized Result<List<CampusResource>> findAll(User currentUser) {
        try {
            checkAdmin(currentUser);
            refresh();
            if (resourceList.isEmpty()) {
                return Result.fail("当前没有任何资源。");
            }
            List<CampusResource> sorted = resourceList.stream()
                    .sorted(Comparator.comparing(CampusResource::getId))
                    .collect(Collectors.toList());
            return Result.success("查询成功", sorted);
        } catch (BusinessException e) {
            return Result.fail(e.getMessage());
        }
    }

    @Override
    public synchronized Result<List<CampusResource>> findAvailable() {
        refresh();
        List<CampusResource> avail = resourceList.stream()
                .filter(r -> r.getStatus() == ResourceStatus.AVAILABLE)
                .sorted(Comparator.comparing(CampusResource::getId))
                .collect(Collectors.toList());
        if (avail.isEmpty()) {
            return Result.fail("暂无可预约资源。");
        }
        return Result.success("查询成功", avail);
    }

    @Override
    public synchronized Result<Map<String, String>> findNameMap() {
        refresh();
        Map<String, String> nameMap = resourceList.stream()
                .collect(Collectors.toMap(CampusResource::getId,
                        r -> r.getName() == null ? r.getId() : r.getName(), (first, second) -> first));
        return Result.success("查询成功", nameMap);
    }

    @Override
    public synchronized Result<CampusResource> findById(String id) {
        refresh();
        Optional<CampusResource> opt = resourceList.stream()
                .filter(r -> r.getId().equals(id))
                .findFirst();
        return opt.map(r -> Result.success("查询成功", r))
                .orElse(Result.fail("未找到该ID对应的资源！"));
    }

    @OperationLog("修改校园资源")
    @Override
    public synchronized Result<Void> updateResource(String id, String name, String type, String location,
                                       String description, String statusStr, User currentUser) {
        try {
            checkAdmin(currentUser);
            refresh();
            Result<CampusResource> findResult = findById(id);
            if (!findResult.isSuccess()) {
                return Result.fail(findResult.getMsg());
            }
            CampusResource res = findResult.getData();

            // 只覆盖"传了值"的字段，空串/未传视为保持原值（前端表单允许部分修改）
            if (name != null && !name.trim().isEmpty()) {
                res.setName(name);
            }
            if (type != null && !type.trim().isEmpty()) {
                res.setType(type);
            }
            if (location != null && !location.trim().isEmpty()) {
                res.setLocation(location);
            }
            if (description != null && !description.trim().isEmpty()) {
                res.setDescription(description);
            }

            if (statusStr != null && !statusStr.trim().isEmpty()) {
                try {
                    ResourceStatus newStatus = ResourceStatus.valueOf(statusStr.trim().toUpperCase());
                    res.setStatus(newStatus);
                } catch (IllegalArgumentException e) {
                    return Result.fail("状态值非法，只能是AVAILABLE、OCCUPIED或DISABLED！");
                }
            }

            resourceDao.saveAll(resourceList);
            return Result.success("资源修改成功！");
        } catch (BusinessException e) {
            return Result.fail(e.getMessage());
        }
    }

    @OperationLog("删除校园资源")
    @Override
    public synchronized Result<Void> deleteResource(String id, User currentUser) {
        try {
            checkAdmin(currentUser);
            refresh();
            Result<CampusResource> findResult = findById(id);
            if (!findResult.isSuccess()) {
                return Result.fail(findResult.getMsg());
            }

            List<ReserveRecord> records = reserveDao.loadAll();
            boolean hasPass = records.stream()
                    .anyMatch(r -> r.getResourceId().equals(id) && r.getStatus() == ReserveStatus.PASS);
            if (hasPass) {
                return Result.fail("该资源存在已通过的预约记录，禁止删除！");
            }

            resourceList.remove(findResult.getData());
            resourceDao.saveAll(resourceList);
            return Result.success("资源删除成功！");
        } catch (BusinessException e) {
            return Result.fail(e.getMessage());
        }
    }

    @Override
    public synchronized Result<List<CampusResource>> searchByName(String keyword) {
        refresh();
        if (keyword == null || keyword.trim().isEmpty()) {
            return Result.fail("搜索关键词不能为空！");
        }
        List<CampusResource> result = resourceList.stream()
                .filter(r -> r.getName() != null && r.getName().toLowerCase().contains(keyword.toLowerCase()))
                .sorted(Comparator.comparing(CampusResource::getId))
                .collect(Collectors.toList());
        if (result.isEmpty()) {
            return Result.fail("未找到名称包含 \"" + keyword + "\" 的资源。");
        }
        return Result.success("查询成功，共 " + result.size() + " 条记录", result);
    }
}
