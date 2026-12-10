package com.example.javaschoolresourcemanagement.dao;

import com.example.javaschoolresourcemanagement.entity.OperationLogRecord;

import java.util.List;

/**
 * 操作日志 DAO 接口（任务 15）
 * 职责：日志内存管理 + operation_log.txt 文件持久化，不承担任何业务判断。
 */
public interface OperationLogDao {

    /** 查询全部日志（返回副本，防止外部改动内部缓存） */
    List<OperationLogRecord> loadAll();

    /** 追加一条日志：写文件 + 同步进内存缓存 */
    void append(OperationLogRecord record);
}
