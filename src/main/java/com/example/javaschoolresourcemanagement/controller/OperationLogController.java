package com.example.javaschoolresourcemanagement.controller;

import com.example.javaschoolresourcemanagement.common.BusinessException;
import com.example.javaschoolresourcemanagement.common.Result;
import com.example.javaschoolresourcemanagement.entity.OperationLogRecord;
import com.example.javaschoolresourcemanagement.service.OperationLogService;
import com.example.javaschoolresourcemanagement.service.ServiceFactory;

import java.util.List;

/**
 * 操作日志控制器（MVC-Controller，任务 15）
 * <p>
 * 权限约定：日志查询入口只挂在管理员菜单，学生菜单不展示，因此本控制器由 AdminView 调用；
 * 只做参数校验与转发，不打印、不直接访问 Dao。
 *
 * @author 12421
 */
public class OperationLogController {

    /** 通过服务工厂获取业务服务，便于后续套装饰器 */
    private final OperationLogService operationLogService = ServiceFactory.getOperationLogService();

    /** 查询全部操作日志（倒序） */
    public Result<List<OperationLogRecord>> queryAll() {
        try {
            return operationLogService.queryAll();
        } catch (BusinessException e) {
            return Result.fail(e.getMessage());
        }
    }

    /** 按操作人用户名筛选日志 */
    public Result<List<OperationLogRecord>> queryByUsername(String username) {
        try {
            if (username == null || username.trim().isEmpty()) {
                return Result.fail("用户名不能为空！");
            }
            return operationLogService.queryByUsername(username.trim());
        } catch (BusinessException e) {
            return Result.fail(e.getMessage());
        }
    }
}
