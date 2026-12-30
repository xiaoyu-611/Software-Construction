package com.example.javaschoolresourcemanagement.dao;

import com.example.javaschoolresourcemanagement.entity.ReserveRecord;
import java.util.List;

/**
 * 预约记录数据访问接口（Dao 层）
 * <p>
 * 声明「读全部 + 追加一条 + 全量覆盖」的读写能力；审核、取消等状态变更最终都落成一次 saveAll。
 *
 * @author 12421
 */
public interface ReserveDao {

    /**
     * 读取全部预约记录。
     *
     * @return 预约记录列表，没有数据时返回空集合
     */
    List<ReserveRecord> loadAll();

    /**
     * 追加一条预约记录（文件实现追加一行，数据库实现插入一行）。
     *
     * @param record 待保存的预约记录
     */
    void append(ReserveRecord record);

    /**
     * 全量覆盖保存：审核、取消等状态变更都通过它整体落盘。
     *
     * @param records 覆盖后的完整数据
     */
    void saveAll(List<ReserveRecord> records);
}