package com.example.javaschoolresourcemanagement.dao;

import com.example.javaschoolresourcemanagement.entity.OperationLogRecord;

import java.util.List;

/**
 * 操作日志 DAO 接口（任务 15）
 * 职责：日志内存管理 + operation_log.txt 文件持久化，不承担任何业务判断。
 *
 * @author 12421
 */
public interface OperationLogDao {

    /**
     * 查询全部日志。
     *
     * @return 日志列表副本（按写入顺序），外部修改不影响内部缓存
     */
    List<OperationLogRecord> loadAll();

    /**
     * 追加一条日志：先写文件，再同步进内存缓存。
     *
     * @param record 待追加的日志记录
     */
    void append(OperationLogRecord record);
}
