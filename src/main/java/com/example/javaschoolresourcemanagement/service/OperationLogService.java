package com.example.javaschoolresourcemanagement.service;

import com.example.javaschoolresourcemanagement.common.Result;
import com.example.javaschoolresourcemanagement.entity.OperationLogRecord;

import java.util.List;

/**
 * 操作日志查询服务（任务 15）
 * <p>
 * 只负责读日志并做排序/筛选，写日志由 LogAspect + OperationLogDao 完成，
 * 权限控制（仅管理员可见）由 View 与 Controller 共同保证。
 *
 * @author 12421
 */
public interface OperationLogService {

    /**
     * 查询全部操作日志，按操作时间倒序。
     *
     * @return 日志列表，没有记录时返回空列表
     */
    Result<List<OperationLogRecord>> queryAll();

    /**
     * 按操作人用户名筛选该用户的全部日志，按操作时间倒序。
     *
     * @param username 操作人用户名
     * @return 该用户的日志列表
     */
    Result<List<OperationLogRecord>> queryByUsername(String username);
}
