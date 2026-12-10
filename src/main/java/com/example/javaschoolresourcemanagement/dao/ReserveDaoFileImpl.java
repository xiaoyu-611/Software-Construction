package com.example.javaschoolresourcemanagement.dao;

import com.example.javaschoolresourcemanagement.entity.ReserveRecord;
import com.example.javaschoolresourcemanagement.utils.ReserveFileUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 预约记录 DAO 文件实现（饿汉单例）
 * <p>
 * 全局唯一实例，构造时一次性把 reserve.txt 加载进内存缓存；
 * 新增 / 修改预约记录后同步写文件并更新缓存。
 */
public class ReserveDaoFileImpl implements ReserveDao {

    /** 饿汉式单例：类加载时即创建唯一实例 */
    private static final ReserveDaoFileImpl INSTANCE = new ReserveDaoFileImpl();

    private final List<ReserveRecord> cache = new CopyOnWriteArrayList<>();

    /** 私有构造，禁止外部 new */
    private ReserveDaoFileImpl() {
        cache.addAll(ReserveFileUtil.loadReserveRecords());
    }

    public static ReserveDao getInstance() {
        return INSTANCE;
    }

    @Override
    public synchronized List<ReserveRecord> loadAll() {
        // 返回副本，防止调用方直接改动 DAO 内部缓存
        return new ArrayList<>(cache);
    }

    @Override
    public synchronized void append(ReserveRecord record) {
        ReserveFileUtil.appendRecord(record);
        cache.add(record);
    }

    @Override
    public synchronized void saveAll(List<ReserveRecord> records) {
        ReserveFileUtil.writeAllRecords(records);
        cache.clear();
        cache.addAll(records);
    }
}
