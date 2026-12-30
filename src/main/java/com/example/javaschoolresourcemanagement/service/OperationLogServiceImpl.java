package com.example.javaschoolresourcemanagement.service;

import com.example.javaschoolresourcemanagement.common.BusinessException;
import com.example.javaschoolresourcemanagement.common.Result;
import com.example.javaschoolresourcemanagement.dao.DaoFactory;
import com.example.javaschoolresourcemanagement.dao.OperationLogDao;
import com.example.javaschoolresourcemanagement.entity.OperationLogRecord;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 操作日志查询服务实现（饿汉单例，任务 15）
 * <p>
 * 查询一律走 Stream：filter 筛选、sorted 按时间倒序；数据源是 Dao 的内存缓存（与文件同步）。
 *
 * @author 12421
 */
public class OperationLogServiceImpl implements OperationLogService {

    /** 饿汉式单例 */
    private static final OperationLogServiceImpl INSTANCE = new OperationLogServiceImpl();

    private final OperationLogDao operationLogDao = DaoFactory.getOperationLogDao();

    /** 操作时间倒序；时间为空的历史脏数据排在最后 */
    private static final Comparator<OperationLogRecord> TIME_DESC = Comparator
            .comparing(OperationLogRecord::getOperateTime,
                    Comparator.nullsFirst(Comparator.naturalOrder()))
            .reversed();

    private OperationLogServiceImpl() {
    }

    public static OperationLogService getInstance() {
        return INSTANCE;
    }

    @Override
    public Result<List<OperationLogRecord>> queryAll() {
        try {
            List<OperationLogRecord> logs = operationLogDao.loadAll().stream()
                    .sorted(TIME_DESC)
                    .collect(Collectors.toList());
            return Result.success("共 " + logs.size() + " 条操作日志（按操作时间倒序）", logs);
        } catch (BusinessException e) {
            return Result.fail(e.getMessage());
        }
    }

    @Override
    public Result<List<OperationLogRecord>> queryByUsername(String username) {
        try {
            if (username == null || username.trim().isEmpty()) {
                throw new BusinessException("用户名不能为空！");
            }
            String target = username.trim();
            List<OperationLogRecord> logs = operationLogDao.loadAll().stream()
                    .filter(record -> target.equals(record.getUsername()))
                    .sorted(TIME_DESC)
                    .collect(Collectors.toList());
            return Result.success("用户【" + target + "】共 " + logs.size() + " 条操作日志", logs);
        } catch (BusinessException e) {
            return Result.fail(e.getMessage());
        }
    }
}
