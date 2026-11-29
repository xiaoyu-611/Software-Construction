package com.example.javaschoolresourcemanagement.service;

import com.example.javaschoolresourcemanagement.dao.ReserveDao;
import com.example.javaschoolresourcemanagement.dao.ResourceDao;
import com.example.javaschoolresourcemanagement.entity.*;
import com.example.javaschoolresourcemanagement.exception.BusinessException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

public class ReserveServiceImpl implements ReserveService {
    private final List<ReserveRecord> reserveRecordList = new ArrayList<>();
    private final List<CampusResource> resourceList = new ArrayList<>();
    private final ReserveDao reserveDao;
    private final ResourceDao resourceDao;

    public ReserveServiceImpl(ReserveDao reserveDao, ResourceDao resourceDao) {
        this.reserveDao = reserveDao;
        this.resourceDao = resourceDao;
        this.reserveRecordList.addAll(reserveDao.loadAll());
        this.resourceList.addAll(resourceDao.loadAll());
    }

    private Optional<CampusResource> findResource(String id) {
        return resourceList.stream().filter(r -> r.getId().equals(id)).findFirst();
    }

    @Override
    public Result<ReserveRecord> submitReserve(String resourceId, LocalDateTime start, LocalDateTime end,
                                               String remark, User currentUser) {
        if (currentUser == null) return Result.fail("未登录！");
        Optional<CampusResource> resOpt = findResource(resourceId);
        if (!resOpt.isPresent()) return Result.fail("未找到该ID对应的资源！");
        CampusResource resource = resOpt.get();
        if (resource.getStatus() != ResourceStatus.AVAILABLE) {
            return Result.fail("该资源当前不可预约！");
        }
        if (start == null || end == null) return Result.fail("时间不能为空！");
        if (!start.isBefore(end)) return Result.fail("预约开始时间必须早于结束时间！");
        if (end.isBefore(LocalDateTime.now())) return Result.fail("预约结束时间不能早于当前时间！");

        boolean conflict = reserveRecordList.stream()
                .filter(r -> r.getResourceId().equals(resourceId))
                .filter(r -> r.getStatus() == ReserveStatus.PASS)
                .anyMatch(r -> start.isBefore(r.getReserveEndTime()) && end.isAfter(r.getReserveStartTime()));
        if (conflict) return Result.fail("该时间段与已通过的预约冲突，请选择其他时间！");

        String recordId = "RR-" + UUID.randomUUID();
        ReserveRecord record = new ReserveRecord(recordId, resourceId, currentUser.getUsername(),
                LocalDateTime.now(), start, end, ReserveStatus.PENDING, remark);
        reserveRecordList.add(record);
        reserveDao.append(record);
        return Result.success("预约申请提交成功！", record);
    }

    @Override
    public Result<List<ReserveRecord>> queryMyReservations(User currentUser) {
        if (currentUser == null) return Result.fail("未登录！");
        List<ReserveRecord> list = reserveRecordList.stream()
                .filter(r -> r.getApplicantUsername().equals(currentUser.getUsername()))
                .sorted(Comparator.comparing(ReserveRecord::getApplyTime).reversed())
                .collect(Collectors.toList());
        if (list.isEmpty()) return Result.fail("暂无预约记录");
        return Result.success("查询成功", list);
    }

    @Override
    public Result<Void> cancelReserve(String recordId, User currentUser) {
        if (currentUser == null) return Result.fail("未登录！");
        Optional<ReserveRecord> opt = reserveRecordList.stream()
                .filter(r -> r.getRecordId().equals(recordId)
                        && r.getApplicantUsername().equals(currentUser.getUsername()))
                .findFirst();
        if (!opt.isPresent()) return Result.fail("未找到您的预约记录！");
        ReserveRecord record = opt.get();
        if (record.getStatus() == ReserveStatus.REJECT || record.getStatus() == ReserveStatus.CANCEL) {
            return Result.fail("该预约状态不允许取消！");
        }

        boolean wasPass = record.getStatus() == ReserveStatus.PASS;
        record.setStatus(ReserveStatus.CANCEL);

        if (wasPass) {
            findResource(record.getResourceId()).ifPresent(r -> {
                r.setStatus(ResourceStatus.AVAILABLE);
                resourceDao.saveAll(resourceList);
            });
        }
        reserveDao.saveAll(reserveRecordList);
        return Result.success("预约取消成功！");
    }

    @Override
    public Result<List<ReserveRecord>> queryAllReservations() {
        if (reserveRecordList.isEmpty()) return Result.fail("暂无预约记录");
        List<ReserveRecord> sorted = reserveRecordList.stream()
                .sorted(Comparator.comparing(ReserveRecord::getApplyTime).reversed())
                .collect(Collectors.toList());
        return Result.success("查询成功", sorted);
    }

    @Override
    public Result<List<ReserveRecord>> queryReservationsByCondition(String resourceId, String username, String statusStr) {
        ReserveStatus status = null;
        if (statusStr != null && !statusStr.trim().isEmpty()) {
            try {
                status = ReserveStatus.valueOf(statusStr.trim().toUpperCase());
            } catch (IllegalArgumentException e) {
                return Result.fail("状态值非法，只能是PENDING、PASS、REJECT或CANCEL！");
            }
        }
        final ReserveStatus filterStatus = status;
        List<ReserveRecord> result = reserveRecordList.stream()
                .filter(r -> resourceId == null || resourceId.isEmpty() || r.getResourceId().equals(resourceId))
                .filter(r -> username == null || username.isEmpty() || r.getApplicantUsername().equals(username))
                .filter(r -> filterStatus == null || r.getStatus() == filterStatus)
                .sorted(Comparator.comparing(ReserveRecord::getApplyTime).reversed())
                .collect(Collectors.toList());
        if (result.isEmpty()) return Result.fail("未找到符合条件的预约记录");
        return Result.success("查询成功", result);
    }

    @Override
    public Result<Void> auditReserve(String recordId, int decision) {
        Optional<ReserveRecord> opt = reserveRecordList.stream()
                .filter(r -> r.getRecordId().equals(recordId))
                .findFirst();
        if (!opt.isPresent()) return Result.fail("未找到该预约记录！");
        ReserveRecord record = opt.get();
        if (record.getStatus() != ReserveStatus.PENDING) {
            return Result.fail("只有待审核状态的预约才能审核！");
        }

        if (decision == 1) {
            record.setStatus(ReserveStatus.PASS);
            Optional<CampusResource> resOpt = findResource(record.getResourceId());
            if (!resOpt.isPresent()) return Result.fail("关联资源不存在，无法审核！");
            resOpt.get().setStatus(ResourceStatus.OCCUPIED);
            resourceDao.saveAll(resourceList);
        } else if (decision == 2) {
            record.setStatus(ReserveStatus.REJECT);
        } else {
            return Result.fail("无效选择！");
        }
        reserveDao.saveAll(reserveRecordList);
        return Result.success("审核完成！");
    }
}