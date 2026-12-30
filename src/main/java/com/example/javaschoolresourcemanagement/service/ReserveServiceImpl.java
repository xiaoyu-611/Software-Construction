package com.example.javaschoolresourcemanagement.service;

import com.example.javaschoolresourcemanagement.common.BusinessException;
import com.example.javaschoolresourcemanagement.common.Result;
import com.example.javaschoolresourcemanagement.common.annotation.OperationLog;
import com.example.javaschoolresourcemanagement.common.util.ThreadPoolUtil;
import com.example.javaschoolresourcemanagement.dao.DaoFactory;
import com.example.javaschoolresourcemanagement.dao.ReserveDao;
import com.example.javaschoolresourcemanagement.dao.ResourceDao;
import com.example.javaschoolresourcemanagement.entity.CampusResource;
import com.example.javaschoolresourcemanagement.entity.ReserveRecord;
import com.example.javaschoolresourcemanagement.entity.ResourceStatDTO;
import com.example.javaschoolresourcemanagement.entity.User;
import com.example.javaschoolresourcemanagement.entity.UserStatDTO;
import com.example.javaschoolresourcemanagement.enums.ReserveStatus;
import com.example.javaschoolresourcemanagement.enums.ResourceStatus;
import com.example.javaschoolresourcemanagement.exception.IllegalReserveStatusException;
import com.example.javaschoolresourcemanagement.exception.NoAuditPermissionException;
import com.example.javaschoolresourcemanagement.exception.ReserveNotCancelableException;
import com.example.javaschoolresourcemanagement.exception.ResourceOccupiedException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

/**
 * 预约业务实现（V3.2 预约状态机版）
 * <p>
 * 状态机：PENDING → PASS / REJECT / CANCEL，PASS → CANCEL，其余流转一律拦截。
 * 联动规则：PASS 占用资源，PASS 被取消释放资源；REJECT / PENDING / CANCEL 不占用资源。
 *
 * @author 12421
 */
public class ReserveServiceImpl implements ReserveService {

    /** 饿汉式单例：类加载时创建唯一实例 */
    private static final ReserveServiceImpl INSTANCE = new ReserveServiceImpl();

    /** 任务 17：写时复制列表，多线程读写安全 */
    private final List<ReserveRecord> reserveRecordList = new CopyOnWriteArrayList<>();
    private final List<CampusResource> resourceList = new CopyOnWriteArrayList<>();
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
    /**
        *检查用户是否为管理员
        *@param currentUser 当前登录用户
        *@param message 异常提示
        *@throws NoAuditPermissionException 如果用户不是管理员
        *@author 12421

     **/
    private void checkAdmin(User currentUser, String message) {
        if (currentUser == null || !User.ROLE_ADMIN.equals(currentUser.getRole())) {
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

    @OperationLog("提交预约申请")
    @Override
    public synchronized Result<ReserveRecord> submitReserve(String resourceId, LocalDateTime start, LocalDateTime end,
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
            if (resOpt.isEmpty()) {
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

            // 允许同一资源同一时段存在多条待审核预约（学生可同时提交）；
            // 这里只拦截已经审核通过（PASS）的重叠时段，最终由管理员审核时只能通过一条
            boolean conflict = reserveRecordList.stream()
                    .filter(r -> r.getResourceId().equals(resourceId.trim()))
                    .filter(r -> r.getStatus() == ReserveStatus.PASS)
                    .anyMatch(r -> start.isBefore(r.getReserveEndTime()) && end.isAfter(r.getReserveStartTime()));
            if (conflict) {
                throw new BusinessException("该资源在该时间段已有通过的预约，请选择其他时间！");
            }

            // 同一用户对同一资源同一时段只能提交一条有效预约（待审核或已通过），防止自己重复预约同一时段
            String applicantUsername = currentUser.getUsername();
            boolean duplicated = reserveRecordList.stream()
                    .filter(r -> r.getResourceId().equals(resourceId.trim()))
                    .filter(r -> applicantUsername.equals(r.getApplicantUsername()))
                    .filter(r -> r.getStatus() == ReserveStatus.PENDING || r.getStatus() == ReserveStatus.PASS)
                    .anyMatch(r -> start.isBefore(r.getReserveEndTime()) && end.isAfter(r.getReserveStartTime()));
            if (duplicated) {
                throw new BusinessException("您在该时间段已预约过该资源，请勿重复提交！");
            }

            String recordId = "R-" + UUID.randomUUID();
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
    public synchronized Result<List<ReserveRecord>> queryMyReservations(User currentUser) {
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

    @OperationLog("取消预约")
    @Override
    public synchronized Result<Void> cancelReserve(String recordId, User currentUser) {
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
            if (opt.isEmpty()) {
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
    public synchronized Result<List<ReserveRecord>> queryAllReservations() {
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
    public synchronized Result<List<ReserveRecord>> queryPendingReservations(User currentUser) {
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
    public synchronized Result<List<ReserveRecord>> queryReservationsByCondition(String resourceId, String username, String statusStr) {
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

    @OperationLog("审核预约通过")
    @Override
    public synchronized Result<Void> approveReserve(String recordId, User currentUser) {
        try {
            refresh();
            checkAdmin(currentUser, "无审核权限，仅管理员可审核预约！");
            if (recordId == null || recordId.trim().isEmpty()) {
                throw new BusinessException("预约记录ID不能为空！");
            }
            ReserveRecord record = findRecord(recordId.trim())
                    .orElseThrow(() -> new BusinessException("未找到该预约记录！"));

            // 审核通过前再次校验：同一资源同一时间段不允许出现第二条已通过的预约（防止历史待审核数据重复通过）
            boolean conflict = reserveRecordList.stream()
                    .filter(r -> !r.getRecordId().equals(record.getRecordId()))
                    .filter(r -> r.getResourceId().equals(record.getResourceId()))
                    .filter(r -> r.getStatus() == ReserveStatus.PASS)
                    .anyMatch(r -> record.getReserveStartTime().isBefore(r.getReserveEndTime())
                            && record.getReserveEndTime().isAfter(r.getReserveStartTime()));
            if (conflict) {
                throw new BusinessException("该资源在该时间段已有通过的预约，无法重复通过！");
            }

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

    @OperationLog("审核预约驳回")
    @Override
    public synchronized Result<Void> rejectReserve(String recordId, String rejectReason, User currentUser) {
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

    // ==================================================================
    // 任务 14：Stream 高阶 API 统计（不使用 for 循环手动计数、不手动累加 Map）
    // 任务 17：聚合提交线程池异步执行，主线程带超时等待
    // ==================================================================

    /** 统计任务等待上限（秒） */
    private static final long STAT_TIMEOUT_SECONDS = 5L;

    /**
     * 统计 1：按资源分组统计预约数据
     * <p>
     * 分组 → 各状态计数 → 计算通过率 → 组装 DTO → 按通过数降序。
     */
    @Override
    public synchronized Result<List<ResourceStatDTO>> statByResource() {
        try {
            refresh();
            if (reserveRecordList.isEmpty()) {
                throw new BusinessException("暂无预约记录，无法生成资源统计报表。");
            }
            // 锁内取快照，后台线程只读自己的副本
            List<ReserveRecord> records = new ArrayList<>(reserveRecordList);
            List<CampusResource> resources = new ArrayList<>(resourceList);
            List<ResourceStatDTO> statList = ThreadPoolUtil.submitAndWait(
                    () -> buildResourceStatList(records, resources), STAT_TIMEOUT_SECONDS);
            return Result.success("统计完成：共 " + statList.size() + " 个资源产生过预约", statList);
        } catch (BusinessException e) {
            return Result.fail(e.getMessage());
        }
    }

    /**
     * 统计 2：资源热度排行 TopN
     * <p>
     * 热度定义：审核通过预约次数越高越热门；结果已按通过数降序，再 limit(n) 截断。
     */
    @Override
    public synchronized Result<List<ResourceStatDTO>> topHotResources(int topCount) {
        try {
            refresh();
            if (topCount <= 0) {
                throw new BusinessException("展示条数必须大于 0！");
            }
            if (reserveRecordList.isEmpty()) {
                throw new BusinessException("暂无预约记录，无法生成热度排行。");
            }
            List<ReserveRecord> records = new ArrayList<>(reserveRecordList);
            List<CampusResource> resources = new ArrayList<>(resourceList);
            List<ResourceStatDTO> top = ThreadPoolUtil.submitAndWait(() -> {
                List<ResourceStatDTO> sorted = buildResourceStatList(records, resources);
                return sorted.stream()
                        .limit(Math.min(topCount, sorted.size()))
                        .collect(Collectors.toList());
            }, STAT_TIMEOUT_SECONDS);
            return Result.success("热门资源 TOP " + top.size() + "（按审核通过次数降序）", top);
        } catch (BusinessException e) {
            return Result.fail(e.getMessage());
        }
    }

    /**
     * 统计 3：按申请人分组统计个人预约情况
     */
    @Override
    public synchronized Result<List<UserStatDTO>> statByUser() {
        try {
            refresh();
            if (reserveRecordList.isEmpty()) {
                throw new BusinessException("暂无预约记录，无法生成用户统计报表。");
            }
            List<ReserveRecord> records = new ArrayList<>(reserveRecordList);
            List<UserStatDTO> userStats = ThreadPoolUtil.submitAndWait(
                    () -> buildUserStatList(records), STAT_TIMEOUT_SECONDS);
            return Result.success("统计完成：共 " + userStats.size() + " 位用户提交过预约", userStats);
        } catch (BusinessException e) {
            return Result.fail(e.getMessage());
        }
    }

    /**
     * 统计 4：全局预约状态汇总
     * <p>
     * groupingBy + counting 得到各状态数量；再用一次流把没有出现的状态补 0，
     * 保证报表四行齐全（全程无 for 循环累加）。
     */
    @Override
    public synchronized Result<Map<ReserveStatus, Long>> statusSummary() {
        try {
            refresh();
            if (reserveRecordList.isEmpty()) {
                throw new BusinessException("暂无预约记录，无法生成状态汇总。");
            }
            List<ReserveRecord> records = new ArrayList<>(reserveRecordList);
            Map<ReserveStatus, Long> summary = ThreadPoolUtil.submitAndWait(
                    () -> buildStatusSummary(records), STAT_TIMEOUT_SECONDS);
            return Result.success("统计完成：共 " + records.size() + " 条预约记录", summary);
        } catch (BusinessException e) {
            return Result.fail(e.getMessage());
        }
    }

    /**
     * 资源统计的流式管道：供「资源报表」与「热度排行」共用，避免重复聚合逻辑。
     * 分组 → 状态计数 → 通过率 → 查资源名（缺失填「资源已删除」）→ 按通过数降序。
     * <p>
     * 入参是主线程取好的快照，方法本身不碰共享集合，可被后台线程安全调用。
     */
    private List<ResourceStatDTO> buildResourceStatList(List<ReserveRecord> records,
                                                        List<CampusResource> resources) {
        Map<String, String> resourceNameMap = resources.stream()
                .collect(Collectors.toMap(CampusResource::getId, CampusResource::getName, (a, b) -> a));

        return records.stream()
                .collect(Collectors.groupingBy(ReserveRecord::getResourceId))
                .entrySet().stream()
                .map(entry -> {
                    String resourceId = entry.getKey();
                    List<ReserveRecord> group = entry.getValue();
                    long total = group.size();
                    Map<ReserveStatus, Long> statusCount = countByStatus(group);
                    long pass = statusCount.getOrDefault(ReserveStatus.PASS, 0L);
                    long reject = statusCount.getOrDefault(ReserveStatus.REJECT, 0L);
                    long cancel = statusCount.getOrDefault(ReserveStatus.CANCEL, 0L);
                    double rate = total == 0 ? 0.0 : (double) pass / total;
                    String resourceName = resourceNameMap.getOrDefault(resourceId, "资源已删除");
                    return new ResourceStatDTO(resourceId, resourceName, total, pass, reject, cancel, rate);
                })
                .sorted(Comparator.comparingLong(ResourceStatDTO::getPassCount).reversed()
                        .thenComparing(ResourceStatDTO::getResourceId))
                .collect(Collectors.toList());
    }

    /** 用户统计的流式管道：按申请人分组，统计总提交/通过/驳回 */
    private List<UserStatDTO> buildUserStatList(List<ReserveRecord> records) {
        return records.stream()
                .collect(Collectors.groupingBy(ReserveRecord::getApplicantUsername))
                .entrySet().stream()
                .map(entry -> {
                    List<ReserveRecord> group = entry.getValue();
                    Map<ReserveStatus, Long> statusCount = countByStatus(group);
                    return new UserStatDTO(entry.getKey(), group.size(),
                            statusCount.getOrDefault(ReserveStatus.PASS, 0L),
                            statusCount.getOrDefault(ReserveStatus.REJECT, 0L));
                })
                .sorted(Comparator.comparingLong(UserStatDTO::getTotalApplyCount).reversed()
                        .thenComparing(UserStatDTO::getApplicantUsername))
                .collect(Collectors.toList());
    }

    /** 全局状态汇总：计数后把没出现的状态补 0，保证四行齐全 */
    private Map<ReserveStatus, Long> buildStatusSummary(List<ReserveRecord> records) {
        Map<ReserveStatus, Long> counted = countByStatus(records);
        return Arrays.stream(ReserveStatus.values())
                .collect(Collectors.toMap(status -> status,
                        status -> counted.getOrDefault(status, 0L),
                        (left, right) -> left,
                        () -> new EnumMap<>(ReserveStatus.class)));
    }

    /** 按状态分组计数：groupingBy + counting，替代手动 Map 累加 */
    private Map<ReserveStatus, Long> countByStatus(List<ReserveRecord> records) {
        return records.stream()
                .collect(Collectors.groupingBy(ReserveRecord::getStatus, Collectors.counting()));
    }
}
