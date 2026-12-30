package com.example.javaschoolresourcemanagement.service;

import com.example.javaschoolresourcemanagement.common.Result;
import com.example.javaschoolresourcemanagement.common.annotation.OperationLog;
import com.example.javaschoolresourcemanagement.entity.ReserveRecord;
import com.example.javaschoolresourcemanagement.entity.ResourceStatDTO;
import com.example.javaschoolresourcemanagement.entity.User;
import com.example.javaschoolresourcemanagement.entity.UserStatDTO;
import com.example.javaschoolresourcemanagement.enums.ReserveStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 预约业务接口（Model-Service）
 * <p>
 * 任务 18：写操作的 {@code @OperationLog} 注解上移到接口方法上，
 * 实现类与后续套上的装饰器都不需要重复声明注解，切面照样能读到。
 *
 * @author 12421
 */
public interface ReserveService {

    /**
     * 提交预约申请：校验资源状态与时间冲突后生成一条 PENDING 记录。
     *
     * @param resourceId  被预约的资源编号
     * @param start       预约开始时间
     * @param end         预约结束时间
     * @param remark      备注，可为 null
     * @param currentUser 当前登录用户（申请人）
     * @return 成功时携带新建的预约记录
     */
    @SuppressWarnings("unused")
    @OperationLog("提交预约申请")
    Result<ReserveRecord> submitReserve(String resourceId, LocalDateTime start, LocalDateTime end,
                                        String remark, User currentUser);

    /**
     * 查询当前用户自己的预约记录，按申请时间倒序。
     *
     * @param currentUser 当前登录用户
     * @return 该用户的预约记录列表
     */
    Result<List<ReserveRecord>> queryMyReservations(User currentUser);

    /**
     * 取消预约：只允许 PENDING / PASS 状态，取消后已占用的资源恢复为可预约。
     *
     * @param recordId    预约记录编号
     * @param currentUser 当前登录用户
     * @return 成功时不含数据
     */
    @SuppressWarnings("unused")
    @OperationLog("取消预约")
    Result<Void> cancelReserve(String recordId, User currentUser);

    /**
     * 查询全部预约记录（管理员视图）。
     *
     * @return 预约记录列表
     */
    Result<List<ReserveRecord>> queryAllReservations();

    /**
     * 查询全部待审核（PENDING）预约，仅管理员可用。
     *
     * @param currentUser 当前登录用户
     * @return 待审核的预约记录列表
     */
    Result<List<ReserveRecord>> queryPendingReservations(User currentUser);

    /**
     * 按条件组合查询预约记录，三个条件为 null 表示不限制该项。
     *
     * @param resourceId 资源编号
     * @param username   申请人用户名
     * @param statusStr  状态文本（PENDING/PASS/REJECT/CANCEL）
     * @return 符合条件的预约记录列表
     */
    Result<List<ReserveRecord>> queryReservationsByCondition(String resourceId, String username, String statusStr);

    /**
     * 审核通过：PENDING → PASS，回填审核时间，资源置为 OCCUPIED。
     *
     * @param recordId    预约记录编号
     * @param currentUser 当前登录用户（须为管理员）
     * @return 成功时不含数据
     */
    @SuppressWarnings("unused")
    @OperationLog("审核预约通过")
    Result<Void> approveReserve(String recordId, User currentUser);

    /**
     * 审核驳回：PENDING → REJECT，记录驳回原因与审核时间，资源状态不变。
     *
     * @param recordId     预约记录编号
     * @param rejectReason 驳回原因
     * @param currentUser  当前登录用户（须为管理员）
     * @return 成功时不含数据
     */
    @SuppressWarnings("unused")
    @OperationLog("审核预约驳回")
    Result<Void> rejectReserve(String recordId, String rejectReason, User currentUser);

    // ==================== 任务 14：Stream 高阶统计报表 ====================

    /**
     * 统计 1：按资源分组统计预约数据（总申请/通过/驳回/取消/通过率），按通过数降序。
     *
     * @return 每个资源一行的统计列表
     */
    Result<List<ResourceStatDTO>> statByResource();

    /**
     * 统计 2：资源热度排行 TopN（热度 = 审核通过次数，降序取前 N 条）。
     *
     * @param topCount 取前多少条，必须大于 0
     * @return 热度排行列表
     */
    Result<List<ResourceStatDTO>> topHotResources(int topCount);

    /**
     * 统计 3：按申请人分组统计个人预约情况（总提交数/通过数/驳回数）。
     *
     * @return 每个用户一行的统计列表
     */
    Result<List<UserStatDTO>> statByUser();

    /**
     * 统计 4：全局预约状态汇总（待审核/通过/驳回/取消各自数量）。
     *
     * @return 状态到数量的映射，按状态枚举顺序排列
     */
    Result<Map<ReserveStatus, Long>> statusSummary();
}
