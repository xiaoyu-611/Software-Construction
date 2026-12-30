package com.example.javaschoolresourcemanagement.controller;

import com.example.javaschoolresourcemanagement.common.BusinessException;
import com.example.javaschoolresourcemanagement.common.LogAspect;
import com.example.javaschoolresourcemanagement.common.Result;
import com.example.javaschoolresourcemanagement.entity.ReserveRecord;
import com.example.javaschoolresourcemanagement.entity.ResourceStatDTO;
import com.example.javaschoolresourcemanagement.entity.User;
import com.example.javaschoolresourcemanagement.entity.UserStatDTO;
import com.example.javaschoolresourcemanagement.enums.ReserveStatus;
import com.example.javaschoolresourcemanagement.service.ReserveService;
import com.example.javaschoolresourcemanagement.service.ServiceFactory;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;

/**
 * 预约控制器（MVC-Controller）
 * <p>
 * 职责：把 View 收集到的字符串参数转换为业务层需要的类型，做简单校验后转发给
 * ReserveService，返回 Result；状态机流转、时间冲突判断等规则仍由 Service 负责。
 *
 * @author 12421
 */
public class ReserveController {

    /**
     * 通过 ServiceFactory 获取业务服务：拿到的是「耗时统计装饰器 + 真实实现」的组合对象，
     * Controller 只认 ReserveService 接口，感知不到装饰器的存在。
     */
    private final ReserveService reserveService = ServiceFactory.getReserveService();

    /**
     * 提交预约申请（学生）
     *
     * @param startText 开始时间文本，格式 yyyy-MM-ddTHH:mm
     * @param endText   结束时间文本，格式 yyyy-MM-ddTHH:mm
     */
    public Result<ReserveRecord> submitReserve(String resourceId, String startText, String endText,
                                               String remark, User currentUser) {
        try {
            if (currentUser == null) {
                return Result.fail("未登录，请先登录！");
            }
            if (isBlank(resourceId)) {
                return Result.fail("资源ID不能为空！");
            }
            if (isBlank(startText) || isBlank(endText)) {
                return Result.fail("预约起止时间不能为空！");
            }
            LocalDateTime start = parseTime(startText);
            LocalDateTime end = parseTime(endText);
            if (start == null || end == null) {
                return Result.fail("时间格式错误，请使用 yyyy-MM-ddTHH:mm 格式");
            }
            return LogAspect.invoke(reserveService, "submitReserve",
                    new Object[]{resourceId.trim(), start, end,
                            remark == null ? "" : remark.trim(), currentUser},
                    currentUser);
        } catch (BusinessException e) {
            return Result.fail(e.getMessage());
        }
    }

    /** 查询我的预约（学生） */
    public Result<List<ReserveRecord>> queryMyReservations(User currentUser) {
        try {
            return reserveService.queryMyReservations(currentUser);
        } catch (BusinessException e) {
            return Result.fail(e.getMessage());
        }
    }

    /** 取消预约（学生） */
    public Result<Void> cancelReserve(String recordId, User currentUser) {
        try {
            if (isBlank(recordId)) {
                return Result.fail("预约记录ID不能为空！");
            }
            return LogAspect.invoke(reserveService, "cancelReserve",
                    new Object[]{recordId.trim(), currentUser}, currentUser);
        } catch (BusinessException e) {
            return Result.fail(e.getMessage());
        }
    }

    /** 查看全部预约记录（管理员） */
    public Result<List<ReserveRecord>> queryAllReservations() {
        try {
            return reserveService.queryAllReservations();
        } catch (BusinessException e) {
            return Result.fail(e.getMessage());
        }
    }

    /** 查看待审核预约（管理员） */
    public Result<List<ReserveRecord>> queryPendingReservations(User currentUser) {
        try {
            return reserveService.queryPendingReservations(currentUser);
        } catch (BusinessException e) {
            return Result.fail(e.getMessage());
        }
    }

    /** 按资源、申请人、状态组合查询预约 */
    public Result<List<ReserveRecord>> queryByCondition(String resourceId, String username, String statusStr) {
        try {
            return reserveService.queryReservationsByCondition(resourceId, username, statusStr);
        } catch (BusinessException e) {
            return Result.fail(e.getMessage());
        }
    }

    /** 审核通过（管理员） */
    public Result<Void> approveReserve(String recordId, User currentUser) {
        try {
            if (isBlank(recordId)) {
                return Result.fail("预约记录ID不能为空！");
            }
            return LogAspect.invoke(reserveService, "approveReserve",
                    new Object[]{recordId.trim(), currentUser}, currentUser);
        } catch (BusinessException e) {
            return Result.fail(e.getMessage());
        }
    }

    /** 审核驳回（管理员） */
    public Result<Void> rejectReserve(String recordId, String rejectReason, User currentUser) {
        try {
            if (isBlank(recordId)) {
                return Result.fail("预约记录ID不能为空！");
            }
            if (isBlank(rejectReason)) {
                return Result.fail("驳回原因不能为空！");
            }
            return LogAspect.invoke(reserveService, "rejectReserve",
                    new Object[]{recordId.trim(), rejectReason.trim(), currentUser}, currentUser);
        } catch (BusinessException e) {
            return Result.fail(e.getMessage());
        }
    }

    /** 解析 yyyy-MM-ddTHH:mm 格式的时间文本，格式非法返回 null */
    private LocalDateTime parseTime(String text) {
        try {
            return LocalDateTime.parse(text.trim());
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    // ==================== 任务 14：统计报表 ====================

    /** 统计 1：资源预约统计报表 */
    public Result<List<ResourceStatDTO>> statByResource() {
        try {
            return reserveService.statByResource();
        } catch (BusinessException e) {
            return Result.fail(e.getMessage());
        }
    }

    /** 统计 2：热门资源 TOP 排行，条数由 View 以文本传入，这里做格式校验 */
    public Result<List<ResourceStatDTO>> topHotResources(String topCountText) {
        try {
            if (isBlank(topCountText)) {
                return Result.fail("展示条数不能为空！");
            }
            int topCount;
            try {
                topCount = Integer.parseInt(topCountText.trim());
            } catch (NumberFormatException e) {
                return Result.fail("展示条数必须是整数！");
            }
            return reserveService.topHotResources(topCount);
        } catch (BusinessException e) {
            return Result.fail(e.getMessage());
        }
    }

    /** 统计 3：用户预约统计报表 */
    public Result<List<UserStatDTO>> statByUser() {
        try {
            return reserveService.statByUser();
        } catch (BusinessException e) {
            return Result.fail(e.getMessage());
        }
    }

    /** 统计 4：全局预约状态汇总 */
    public Result<Map<ReserveStatus, Long>> statusSummary() {
        try {
            return reserveService.statusSummary();
        } catch (BusinessException e) {
            return Result.fail(e.getMessage());
        }
    }

    private boolean isBlank(String text) {
        return text == null || text.trim().isEmpty();
    }
}
