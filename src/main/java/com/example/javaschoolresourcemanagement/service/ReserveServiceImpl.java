package com.example.javaschoolresourcemanagement.service;

import com.example.javaschoolresourcemanagement.dao.DaoFactory;
import com.example.javaschoolresourcemanagement.dao.ReserveDao;
import com.example.javaschoolresourcemanagement.dao.ResourceDao;
import com.example.javaschoolresourcemanagement.entity.CampusResource;
import com.example.javaschoolresourcemanagement.entity.ReserveRecord;
import com.example.javaschoolresourcemanagement.entity.ReserveStatus;
import com.example.javaschoolresourcemanagement.entity.ResourceStatus;
import com.example.javaschoolresourcemanagement.entity.Result;
import com.example.javaschoolresourcemanagement.entity.User;
import com.example.javaschoolresourcemanagement.exception.BusinessException;
import com.example.javaschoolresourcemanagement.exception.IllegalReserveStatusException;
import com.example.javaschoolresourcemanagement.exception.NoAuditPermissionException;
import com.example.javaschoolresourcemanagement.exception.ReserveNotCancelableException;
import com.example.javaschoolresourcemanagement.exception.ResourceOccupiedException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 预约业务实现（V3.2 预约状态机版）
 * <p>
 * 状态机：PENDING → PASS / REJECT / CANCEL，PASS → CANCEL，其余流转一律拦截。
 * 联动规则：PASS 占用资源，PASS 被取消释放资源；REJECT / PENDING / CANCEL 不占用资源。
 */
public class ReserveServiceImpl implements ReserveService {

    /** 饿汉式单例：类加载时创建唯一实例 */
    private static final ReserveServiceImpl INSTANCE = new ReserveServiceImpl();

    private final List<ReserveRecord> reserveRecordList = new ArrayList<>();
    private final List<CampusResource> resourceList = new ArrayList<>();
    private final ReserveDao reserveDao = DaoFactory.getReserveRecordDao();
    private final ResourceDao resourceDao = DaoFactory.getResourceDao();

    /** 私有构造，禁止外部 new；DAO 统一由工厂获取 */
    private ReserveServiceImpl() {
        this.reserveRecordList.addAll(reserveDao.loadAll());
        this.resourceList.addAll(resourceDao.loadAll());
    }

    public static ReserveService getInstance() {
        return INSTANCE;
    }

    /**
     * 每次业务操作前重新加载持久化数据。
     * 预约服务与资源服务各自持有内存副本，审核通过后资源状态需要被资源模块立即可见，
     * 因此统一以文件为准刷新，保证「审核通过 → 资源占用」的联动结果一致。
     */
    private void refresh() {
        reserveRecordList.clear();
        reserveRecordList.addAll(reserveDao.loadAll());
        resourceList.clear();
        resourceList.addAll(resourceDao.loadAll());
    }

    private void checkAdmin(User currentUser, String message) {
        if (currentUser == null || !"admin".equals(currentUser.getRole())) {
            throw new NoAuditPermissionException(message);
        }
    }

    private Optional<CampusResource> findResource(String resourceId) {
        return resourceList.stream()
                .filter(r -> r.getId().equals(resourceId))
                .findFirst();
    }

    private Optional<ReserveRecord> findRecord(String recordId) {
        return reserveRecordList.stream()
                .filter(r -> r.getRecordId().equals(recordId))
                .findFirst();
    }

    /**
     * 状态机统一出口：只有合法流转才允许修改状态，非法流转抛出业务异常
     */
    private void changeStatus(ReserveRecord record, ReserveStatus target) {
        ReserveStatus current = record.getStatus();
        if (!current.canTransitTo(target)) {
            throw new IllegalReserveStatusException("预约状态非法变更：【" + current.getLabel()
                    + "】不能变更为【" + target.getLabel() + "】！");
        }
        record.setStatus(target);
    }

    @Override
    public Result<ReserveRecord> submitReserve(String resourceId, LocalDateTime start, LocalDateTime end,
                                               String remark, User currentUser) {
        try {
            refresh();
            if (currentUser == null) {
                throw new BusinessException("未登录，请先登录！");
            }
            if (resourceId == null || resourceId.trim().isEmpty()) {
                throw new BusinessException("资源ID不能为空！");
            }
            Optional<CampusResource> resOpt = findResource(resourceId.trim());
            if (!resOpt.isPresent()) {
                throw new BusinessException("未找到该ID对应的资源！");
            }
            CampusResource resource = resOpt.get();
            if (resource.getStatus() == ResourceStatus.OCCUPIED) {
                throw new ResourceOccupiedException("该资源已被占用，暂不可预约！");
            }
            if (resource.getStatus() != ResourceStatus.AVAILABLE) {
                throw new BusinessException("该资源已停用，暂不可预约！");
            }
            if (start == null || end == null) {
                throw new BusinessException("预约起止时间不能为空！");
            }
            if (!start.isBefore(end)) {
                throw new BusinessException("预约开始时间必须早于结束时间！");
            }
            if (end.isBefore(LocalDateTime.now())) {
                throw new BusinessException("预约结束时间不能早于当前时间！");
            }

            boolean conflict = reserveRecordList.stream()
                    .filter(r -> r.getResourceId().equals(resourceId.trim()))
                    .filter(r -> r.getStatus() == ReserveStatus.PASS)
                    .anyMatch(r -> start.isBefore(r.getReserveEndTime()) && end.isAfter(r.getReserveStartTime()));
            if (conflict) {
                throw new BusinessException("该时间段与已通过的预约冲突，请选择其他时间！");
            }

            String recordId = "RR-" + UUID.randomUUID();
            ReserveRecord record = new ReserveRecord(recordId, resourceId.trim(), currentUser.getUsername(),
                    LocalDateTime.now(), start, end, ReserveStatus.PENDING, remark, "", null);
            reserveRecordList.add(record);
            reserveDao.append(record);
            return Result.success("预约申请提交成功，等待管理员审核！", record);
        } catch (BusinessException e) {
            return Result.fail(e.getMessage());
        }
    }

    @Override
    public Result<List<ReserveRecord>> queryMyReservations(User currentUser) {
        try {
            refresh();
            if (currentUser == null) {
                throw new BusinessException("未登录，请先登录！");
            }
            List<ReserveRecord> list = reserveRecordList.stream()
                    .filter(r -> r.getApplicantUsername().equals(currentUser.getUsername()))
                    .sorted(Comparator.comparing(ReserveRecord::getApplyTime).reversed())
                    .collect(Collectors.toList());
            if (list.isEmpty()) {
                throw new BusinessException("您暂无预约记录。");
            }
            return Result.success("查询成功，共 " + list.size() + " 条预约记录", list);
        } catch (BusinessException e) {
            return Result.fail(e.getMessage());
        }
    }

    @Override
    public Result<Void> cancelReserve(String recordId, User currentUser) {
        try {
            refresh();
            if (currentUser == null) {
                throw new BusinessException("未登录，请先登录！");
            }
            if (recordId == null || recordId.trim().isEmpty()) {
                throw new BusinessException("预约记录ID不能为空！");
            }
            Optional<ReserveRecord> opt = reserveRecordList.stream()
                    .filter(r -> r.getRecordId().equals(recordId.trim()))
                    .filter(r -> r.getApplicantUsername().equals(currentUser.getUsername()))
                    .findFirst();
            if (!opt.isPresent()) {
                throw new BusinessException("未找到您的预约记录！");
            }
            ReserveRecord record = opt.get();
            ReserveStatus current = record.getStatus();
            if (!current.isCancelable()) {
                throw new ReserveNotCancelableException("当前预约状态为【" + current.getLabel()
                        + "】，该状态不允许取消！");
            }

            boolean wasPass = current == ReserveStatus.PASS;
            changeStatus(record, ReserveStatus.CANCEL);

            if (wasPass) {
                // 已通过的预约取消后，资源从占用恢复为可预约
                findResource(record.getResourceId()).ifPresent(res -> {
                    if (res.getStatus() == ResourceStatus.OCCUPIED) {
                        res.setStatus(ResourceStatus.AVAILABLE);
                        resourceDao.saveAll(resourceList);
                    }
                });
            }
            reserveDao.saveAll(reserveRecordList);
            return Result.success(wasPass
                    ? "已通过的预约取消成功，资源已恢复为可预约！"
                    : "待审核预约取消成功！");
        } catch (BusinessException e) {
            return Result.fail(e.getMessage());
        }
    }

    @Override
    public Result<List<ReserveRecord>> queryAllReservations() {
        try {
            refresh();
            if (reserveRecordList.isEmpty()) {
                throw new BusinessException("暂无预约记录。");
            }
            List<ReserveRecord> sorted = reserveRecordList.stream()
                    .sorted(Comparator.comparing(ReserveRecord::getApplyTime).reversed())
                    .collect(Collectors.toList());
            return Result.success("查询成功，共 " + sorted.size() + " 条预约记录", sorted);
        } catch (BusinessException e) {
            return Result.fail(e.getMessage());
        }
    }

    @Override
    public Result<List<ReserveRecord>> queryPendingReservations(User currentUser) {
        try {
            refresh();
            checkAdmin(currentUser, "仅管理员可查看待审核预约！");
            List<ReserveRecord> pending = reserveRecordList.stream()
                    .filter(r -> r.getStatus() == ReserveStatus.PENDING)
                    .sorted(Comparator.comparing(ReserveRecord::getApplyTime))
                    .collect(Collectors.toList());
            if (pending.isEmpty()) {
                throw new BusinessException("当前没有待审核的预约记录。");
            }
            return Result.success("查询成功，共 " + pending.size() + " 条待审核记录", pending);
        } catch (BusinessException e) {
            return Result.fail(e.getMessage());
        }
    }

    @Override
    public Result<List<ReserveRecord>> queryReservationsByCondition(String resourceId, String username, String statusStr) {
        try {
            refresh();
            ReserveStatus status = null;
            if (statusStr != null && !statusStr.trim().isEmpty()) {
                try {
                    status = ReserveStatus.valueOf(statusStr.trim().toUpperCase());
                } catch (IllegalArgumentException e) {
                    throw new BusinessException("状态值非法，只能是PENDING、PASS、REJECT或CANCEL！");
                }
            }
            final ReserveStatus filterStatus = status;
            List<ReserveRecord> result = reserveRecordList.stream()
                    .filter(r -> resourceId == null || resourceId.trim().isEmpty()
                            || r.getResourceId().equals(resourceId.trim()))
                    .filter(r -> username == null || username.trim().isEmpty()
                            || r.getApplicantUsername().equals(username.trim()))
                    .filter(r -> filterStatus == null || r.getStatus() == filterStatus)
                    .sorted(Comparator.comparing(ReserveRecord::getApplyTime).reversed())
                    .collect(Collectors.toList());
            if (result.isEmpty()) {
                throw new BusinessException("未找到符合条件的预约记录。");
            }
            return Result.success("查询成功，共 " + result.size() + " 条记录", result);
        } catch (BusinessException e) {
            return Result.fail(e.getMessage());
        }
    }

    @Override
    public Result<Void> approveReserve(String recordId, User currentUser) {
        try {
            refresh();
            checkAdmin(currentUser, "无审核权限，仅管理员可审核预约！");
            if (recordId == null || recordId.trim().isEmpty()) {
                throw new BusinessException("预约记录ID不能为空！");
            }
            ReserveRecord record = findRecord(recordId.trim())
                    .orElseThrow(() -> new BusinessException("未找到该预约记录！"));

            changeStatus(record, ReserveStatus.PASS);
            record.setAuditTime(LocalDateTime.now());

            CampusResource resource = findResource(record.getResourceId())
                    .orElseThrow(() -> new BusinessException("关联资源不存在，无法审核通过！"));
            resource.setStatus(ResourceStatus.OCCUPIED);

            resourceDao.saveAll(resourceList);
            reserveDao.saveAll(reserveRecordList);
            return Result.success("审核通过！资源状态已更新为【占用】。");
        } catch (BusinessException e) {
            return Result.fail(e.getMessage());
        }
    }

    @Override
    public Result<Void> rejectReserve(String recordId, String rejectReason, User currentUser) {
        try {
            refresh();
            checkAdmin(currentUser, "无审核权限，仅管理员可审核预约！");
            if (recordId == null || recordId.trim().isEmpty()) {
                throw new BusinessException("预约记录ID不能为空！");
            }
            if (rejectReason == null || rejectReason.trim().isEmpty()) {
                throw new BusinessException("驳回原因不能为空！");
            }
            ReserveRecord record = findRecord(recordId.trim())
                    .orElseThrow(() -> new BusinessException("未找到该预约记录！"));

            changeStatus(record, ReserveStatus.REJECT);
            record.setRejectReason(rejectReason.trim());
            record.setAuditTime(LocalDateTime.now());

            // 驳回不占用资源，资源状态保持不变，仅持久化预约记录
            reserveDao.saveAll(reserveRecordList);
            return Result.success("审核驳回完成，已记录驳回原因。");
        } catch (BusinessException e) {
            return Result.fail(e.getMessage());
        }
    }
}
