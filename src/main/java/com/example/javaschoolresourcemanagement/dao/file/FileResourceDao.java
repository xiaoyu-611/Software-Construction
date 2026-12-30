package com.example.javaschoolresourcemanagement.dao.file;

import com.example.javaschoolresourcemanagement.dao.ResourceDao;
import com.example.javaschoolresourcemanagement.entity.CampusResource;
import com.example.javaschoolresourcemanagement.utils.ResourceFileUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 校园资源 DAO 的文件实现（任务 19：原 ResourceDaoFileImpl）
 * <p>
 * 饿汉单例，构造时一次性把 resource.txt 加载进内存缓存；
 * 新增 / 修改 / 删除后同步写文件并更新缓存，业务层始终拿到同一份数据。
 *
 * @author 12421
 */
public class FileResourceDao implements ResourceDao {

    /** 饿汉式单例：类加载时即创建唯一实例 */
    private static final FileResourceDao INSTANCE = new FileResourceDao();

    private final List<CampusResource> cache = new CopyOnWriteArrayList<>();

    /** 私有构造，禁止外部 new */
    private FileResourceDao() {
        cache.addAll(ResourceFileUtil.loadResources());
    }

    public static ResourceDao getInstance() {
        return INSTANCE;
    }

    @Override
    public synchronized List<CampusResource> loadAll() {
        // 返回副本，防止调用方直接改动 DAO 内部缓存
        return new ArrayList<>(cache);
    }

    @Override
    public synchronized void append(CampusResource resource) {
        ResourceFileUtil.appendResource(resource);
        cache.add(resource);
    }

    @Override
    public synchronized void saveAll(List<CampusResource> resources) {
        ResourceFileUtil.writeAllResources(resources);
        cache.clear();
        cache.addAll(resources);
    }
}
