package com.example.javaschoolresourcemanagement.dao;

import com.example.javaschoolresourcemanagement.entity.OperationLogRecord;
import com.example.javaschoolresourcemanagement.utils.OperationLogFileUtil;

import java.util.ArrayList;
import java.util.List;

/**
 * 操作日志 DAO 文件实现（饿汉单例，任务 15）
 * <p>
 * 全局唯一实例，类加载时一次性把 operation_log.txt 加载进内存缓存；
 * 新增日志时追加写文件，同时同步进缓存，保证内存与磁盘一致。
 */
public class OperationLogDaoFileImpl implements OperationLogDao {

    /** 饿汉式单例：类加载时即创建唯一实例 */
    private static final OperationLogDaoFileImpl INSTANCE = new OperationLogDaoFileImpl();

    private final List<OperationLogRecord> cache = new ArrayList<>();

    /** 私有构造：加载历史日志，实现"重启不丢日志" */
    private OperationLogDaoFileImpl() {
        cache.addAll(OperationLogFileUtil.loadLogs());
    }

    public static OperationLogDao getInstance() {
        return INSTANCE;
    }

    @Override
    public List<OperationLogRecord> loadAll() {
        return new ArrayList<>(cache);
    }

    @Override
    public void append(OperationLogRecord record) {
        OperationLogFileUtil.appendLog(record);
        cache.add(record);
    }
}
