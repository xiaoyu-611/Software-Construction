package com.example.javaschoolresourcemanagement.dao.file;

import com.example.javaschoolresourcemanagement.common.util.ThreadPoolUtil;
import com.example.javaschoolresourcemanagement.dao.OperationLogDao;
import com.example.javaschoolresourcemanagement.entity.OperationLogRecord;
import com.example.javaschoolresourcemanagement.utils.OperationLogFileUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 操作日志 DAO 的文件实现（任务 19 统一命名；日志存储不参与 file / db 切换，始终落文件）
 * <p>
 * 全局唯一实例，类加载时一次性把 operation_log.txt 加载进内存缓存。
 * 内存缓存为写时复制列表（读多写少），写盘动作丢进线程池异步执行。
 *
 * @author 12421
 */
public class FileOperationLogDao implements OperationLogDao {

    /** 饿汉式单例：类加载时即创建唯一实例 */
    private static final FileOperationLogDao INSTANCE = new FileOperationLogDao();

    /** 写时复制缓存：日志只追加不改写，读多写少 */
    private final List<OperationLogRecord> cache = new CopyOnWriteArrayList<>();

    /** 私有构造：加载历史日志，实现"重启不丢日志" */
    private FileOperationLogDao() {
        cache.addAll(OperationLogFileUtil.loadLogs());
    }

    public static OperationLogDao getInstance() {
        return INSTANCE;
    }

    @Override
    public synchronized List<OperationLogRecord> loadAll() {
        return new ArrayList<>(cache);
    }

    /**
     * 追加一条日志：内存同步写入（查询立即可见），磁盘写盘异步提交。
     * <p>
     * 队列满时由 CallerRunsPolicy 退回调用线程同步写，保证日志不丢。
     */
    @Override
    public void append(OperationLogRecord record) {
        cache.add(record);
        ThreadPoolUtil.submit(() -> OperationLogFileUtil.appendLog(record));
    }
}
