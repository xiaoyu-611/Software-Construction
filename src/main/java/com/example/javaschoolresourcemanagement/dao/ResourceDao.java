package com.example.javaschoolresourcemanagement.dao;

import com.example.javaschoolresourcemanagement.entity.CampusResource;
import java.util.List;

/**
 * 校园资源数据访问接口（Dao 层）
 * <p>
 * 声明「读全部 + 追加一条 + 全量覆盖」的读写能力；文件实现与数据库实现各自落地，
 * 上层只依赖本接口，切换存储介质不需要改业务代码。
 *
 * @author 12421
 */
public interface ResourceDao {

    /**
     * 读取全部资源。
     *
     * @return 资源列表，没有数据时返回空集合
     */
    List<CampusResource> loadAll();

    /**
     * 追加一条资源（文件实现追加一行，数据库实现插入一行）。
     *
     * @param resource 待保存的资源
     */
    void append(CampusResource resource);

    /**
     * 全量覆盖保存，用于批量修改/删除后的整体落盘。
     *
     * @param resources 覆盖后的完整数据
     */
    void saveAll(List<CampusResource> resources);
}