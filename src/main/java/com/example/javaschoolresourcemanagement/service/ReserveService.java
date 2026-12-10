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
 */
public interface ReserveService {

    @OperationLog("提交预约申请")
    Result<ReserveRecord> submitReserve(String resourceId, LocalDateTime start, LocalDateTime end,
                                        String remark, User currentUser);

    Result<List<ReserveRecord>> queryMyReservations(User currentUser);

    @OperationLog("取消预约")
    Result<Void> cancelReserve(String recordId, User currentUser);

    Result<List<ReserveRecord>> queryAllReservations();

    /** 查询全部待审核（PENDING）预约，仅管理员可用 */
    Result<List<ReserveRecord>> queryPendingReservations(User currentUser);

    Result<List<ReserveRecord>> queryReservationsByCondition(String resourceId, String username, String statusStr);

    /** 审核通过：PENDING → PASS，回填审核时间，资源置为 OCCUPIED */
    @OperationLog("审核预约通过")
    Result<Void> approveReserve(String recordId, User currentUser);

    /** 审核驳回：PENDING → REJECT，记录驳回原因与审核时间，资源状态不变 */
    @OperationLog("审核预约驳回")
    Result<Void> rejectReserve(String recordId, String rejectReason, User currentUser);

    // ==================== 任务 14：Stream 高阶统计报表 ====================

    /** 统计 1：按资源分组统计预约数据（总申请/通过/驳回/取消/通过率），按通过数降序 */
    Result<List<ResourceStatDTO>> statByResource();

    /** 统计 2：资源热度排行 TopN（热度 = 审核通过预约次数，降序取前 N 条） */
    Result<List<ResourceStatDTO>> topHotResources(int topN);

    /** 统计 3：按申请人分组统计个人预约情况（总提交数/通过数/驳回数） */
    Result<List<UserStatDTO>> statByUser();

    /** 统计 4：全局预约状态汇总（待审核/通过/驳回/取消各自数量） */
    Result<Map<ReserveStatus, Long>> statusSummary();
}
