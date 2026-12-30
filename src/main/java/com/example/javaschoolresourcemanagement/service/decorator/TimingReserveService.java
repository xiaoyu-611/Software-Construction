package com.example.javaschoolresourcemanagement.service.decorator;

import com.example.javaschoolresourcemanagement.common.Result;
import com.example.javaschoolresourcemanagement.entity.ReserveRecord;
import com.example.javaschoolresourcemanagement.entity.ResourceStatDTO;
import com.example.javaschoolresourcemanagement.entity.User;
import com.example.javaschoolresourcemanagement.entity.UserStatDTO;
import com.example.javaschoolresourcemanagement.enums.ReserveStatus;
import com.example.javaschoolresourcemanagement.service.ReserveService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 预约服务耗时统计装饰器（任务 18 装饰器模式）
 * <p>
 * 结构：<b>装饰器与真实服务实现同一个接口</b>，内部持有一个被装饰对象，方法里先计时 →
 * 原样调用 → 再计时，返回值一字不改。
 * <p>
 * 价值：
 * <ul>
 *   <li>业务代码零侵入：{@code ReserveServiceImpl} 一行没改，也不需要知道"有人在统计我"；</li>
 *   <li>可自由叠加：想再加缓存、限流，就再包一层装饰器，顺序自己定；</li>
 *   <li>单一职责：本类只做计时，统计数据的累计交给 {@link ServiceCostRecorder}。</li>
 * </ul>
 * 注意：装饰器不改变语义，异常照样向上抛，Result 原样返回。
 *
 * @author 12421
 */
public class TimingReserveService implements ReserveService {

    /** 被装饰的真实服务 */
    private final ReserveService delegate;
    /** 耗时记录器 */
    private final ServiceCostRecorder recorder;

    public TimingReserveService(ReserveService delegate, ServiceCostRecorder recorder) {
        this.delegate = delegate;
        this.recorder = recorder;
    }

    // ==================== 预约业务 ====================

    @Override
    public Result<ReserveRecord> submitReserve(String resourceId, LocalDateTime start, LocalDateTime end,
                                               String remark, User currentUser) {
        long begin = System.nanoTime();
        try {
            return delegate.submitReserve(resourceId, start, end, remark, currentUser);
        } finally {
            recorder.record("submitReserve", System.nanoTime() - begin);
        }
    }

    @Override
    public Result<List<ReserveRecord>> queryMyReservations(User currentUser) {
        long begin = System.nanoTime();
        try {
            return delegate.queryMyReservations(currentUser);
        } finally {
            recorder.record("queryMyReservations", System.nanoTime() - begin);
        }
    }

    @Override
    public Result<Void> cancelReserve(String recordId, User currentUser) {
        long begin = System.nanoTime();
        try {
            return delegate.cancelReserve(recordId, currentUser);
        } finally {
            recorder.record("cancelReserve", System.nanoTime() - begin);
        }
    }

    @Override
    public Result<List<ReserveRecord>> queryAllReservations() {
        long begin = System.nanoTime();
        try {
            return delegate.queryAllReservations();
        } finally {
            recorder.record("queryAllReservations", System.nanoTime() - begin);
        }
    }

    @Override
    public Result<List<ReserveRecord>> queryPendingReservations(User currentUser) {
        long begin = System.nanoTime();
        try {
            return delegate.queryPendingReservations(currentUser);
        } finally {
            recorder.record("queryPendingReservations", System.nanoTime() - begin);
        }
    }

    @Override
    public Result<List<ReserveRecord>> queryReservationsByCondition(String resourceId, String username,
                                                                    String statusStr) {
        long begin = System.nanoTime();
        try {
            return delegate.queryReservationsByCondition(resourceId, username, statusStr);
        } finally {
            recorder.record("queryReservationsByCondition", System.nanoTime() - begin);
        }
    }

    @Override
    public Result<Void> approveReserve(String recordId, User currentUser) {
        long begin = System.nanoTime();
        try {
            return delegate.approveReserve(recordId, currentUser);
        } finally {
            recorder.record("approveReserve", System.nanoTime() - begin);
        }
    }

    @Override
    public Result<Void> rejectReserve(String recordId, String rejectReason, User currentUser) {
        long begin = System.nanoTime();
        try {
            return delegate.rejectReserve(recordId, rejectReason, currentUser);
        } finally {
            recorder.record("rejectReserve", System.nanoTime() - begin);
        }
    }

    // ==================== 统计报表（任务 14，只读） ====================

    @Override
    public Result<List<ResourceStatDTO>> statByResource() {
        long begin = System.nanoTime();
        try {
            return delegate.statByResource();
        } finally {
            recorder.record("statByResource", System.nanoTime() - begin);
        }
    }

    @Override
    public Result<List<ResourceStatDTO>> topHotResources(int topCount) {
        long begin = System.nanoTime();
        try {
            return delegate.topHotResources(topCount);
        } finally {
            recorder.record("topHotResources", System.nanoTime() - begin);
        }
    }

    @Override
    public Result<List<UserStatDTO>> statByUser() {
        long begin = System.nanoTime();
        try {
            return delegate.statByUser();
        } finally {
            recorder.record("statByUser", System.nanoTime() - begin);
        }
    }

    @Override
    public Result<Map<ReserveStatus, Long>> statusSummary() {
        long begin = System.nanoTime();
        try {
            return delegate.statusSummary();
        } finally {
            recorder.record("statusSummary", System.nanoTime() - begin);
        }
    }
}
