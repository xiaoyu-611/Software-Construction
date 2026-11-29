package com.example.javaschoolresourcemanagement.service;

import com.example.javaschoolresourcemanagement.entity.ReserveRecord;
import com.example.javaschoolresourcemanagement.entity.Result;
import com.example.javaschoolresourcemanagement.entity.User;

import java.time.LocalDateTime;
import java.util.List;

public interface ReserveService {
    Result<ReserveRecord> submitReserve(String resourceId, LocalDateTime start, LocalDateTime end,
                                        String remark, User currentUser);

    Result<List<ReserveRecord>> queryMyReservations(User currentUser);

    Result<Void> cancelReserve(String recordId, User currentUser);

    Result<List<ReserveRecord>> queryAllReservations();

    /** 查询全部待审核（PENDING）预约，仅管理员可用 */
    Result<List<ReserveRecord>> queryPendingReservations(User currentUser);

    Result<List<ReserveRecord>> queryReservationsByCondition(String resourceId, String username, String statusStr);

    /** 审核通过：PENDING → PASS，回填审核时间，资源置为 OCCUPIED */
    Result<Void> approveReserve(String recordId, User currentUser);

    /** 审核驳回：PENDING → REJECT，记录驳回原因与审核时间，资源状态不变 */
    Result<Void> rejectReserve(String recordId, String rejectReason, User currentUser);
}
