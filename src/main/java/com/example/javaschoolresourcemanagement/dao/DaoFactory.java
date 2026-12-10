package com.example.javaschoolresourcemanagement.dao;

import com.example.javaschoolresourcemanagement.config.ConfigUtil;
import com.example.javaschoolresourcemanagement.config.StorageType;
import com.example.javaschoolresourcemanagement.dao.db.DbReserveDao;
import com.example.javaschoolresourcemanagement.dao.db.DbResourceDao;
import com.example.javaschoolresourcemanagement.dao.db.DbUserDao;
import com.example.javaschoolresourcemanagement.dao.db.DbUtil;
import com.example.javaschoolresourcemanagement.dao.file.FileOperationLogDao;
import com.example.javaschoolresourcemanagement.dao.file.FileReserveDao;
import com.example.javaschoolresourcemanagement.dao.file.FileResourceDao;
import com.example.javaschoolresourcemanagement.dao.file.FileUserDao;

import java.sql.SQLException;

/**
 * 持久层简单工厂（任务 19：配置驱动多存储方案）
 * <p>
 * 工厂只做一件事：根据 application.properties 里的 storageType，决定 new 哪一套 DAO 实现。
 * <ul>
 *   <li>storageType=file → FileUserDao / FileResourceDao / FileReserveDao；</li>
 *   <li>storageType=db → DbUserDao / DbResourceDao / DbReserveDao；</li>
 *   <li>配置缺失、取值非法、数据库连不上 → 一律降级为文件方案，并在控制台说明原因。</li>
 * </ul>
 * Service 层只调用 {@code DaoFactory.getXxxDao()}，拿到的永远是接口类型，
 * 因此「切换存储介质」不需要改动任何一行业务代码，也不需要重新编译。
 */
public final class DaoFactory {

    /** 配置文件声明的存储方式 */
    private static final StorageType CONFIGURED = ConfigUtil.getStorageType();

    /** 实际生效的存储方式（数据库不可用时会降级） */
    private static final StorageType EFFECTIVE;

    private static volatile UserDao userDao;
    private static volatile ResourceDao resourceDao;
    private static volatile ReserveDao reserveDao;
    private static volatile OperationLogDao operationLogDao;

    static {
        EFFECTIVE = decideStorageType();
        System.out.println("[持久层] 配置文件：" + ConfigUtil.getConfigSource());
        System.out.println("[持久层] 声明存储方式：" + CONFIGURED.getCode()
                + "，实际生效：" + EFFECTIVE.getCode() + "（" + EFFECTIVE.getLabel() + "）");
        if (EFFECTIVE == StorageType.DB) {
            System.out.println("[持久层] 数据库连接：" + DbUtil.describe());
        }
    }

    private DaoFactory() {
    }

    /**
     * 决定最终用哪套实现：db 模式必须先验证「驱动 + 连接 + 建表」都通过，否则降级。
     */
    private static StorageType decideStorageType() {
        if (CONFIGURED != StorageType.DB) {
            return StorageType.FILE;
        }
        if (!DbUtil.testConnection()) {
            System.err.println("[持久层容错] 数据库不可用，已自动降级为文件存储。原因：" + DbUtil.getLastError());
            return StorageType.FILE;
        }
        try {
            DbUtil.prepareSchema();
            return StorageType.DB;
        } catch (SQLException e) {
            System.err.println("[持久层容错] 初始化数据库表失败，已自动降级为文件存储。原因："
                    + DbUtil.friendlyMessage(e));
            return StorageType.FILE;
        }
    }

    /** 实际生效的存储方式 */
    public static StorageType getEffectiveStorageType() {
        return EFFECTIVE;
    }

    /** 供启动日志/报告使用的一句话说明 */
    public static String describeStorage() {
        return EFFECTIVE.getLabel() + "（" + EFFECTIVE.getCode() + "）";
    }

    /** 用户 DAO：按生效的存储方式生产实例 */
    public static UserDao getUserDao() {
        UserDao local = userDao;
        if (local == null) {
            synchronized (DaoFactory.class) {
                local = userDao;
                if (local == null) {
                    local = EFFECTIVE == StorageType.DB ? DbUserDao.getInstance() : FileUserDao.getInstance();
                    userDao = local;
                }
            }
        }
        return local;
    }

    /** 校园资源 DAO */
    public static ResourceDao getResourceDao() {
        ResourceDao local = resourceDao;
        if (local == null) {
            synchronized (DaoFactory.class) {
                local = resourceDao;
                if (local == null) {
                    local = EFFECTIVE == StorageType.DB ? DbResourceDao.getInstance() : FileResourceDao.getInstance();
                    resourceDao = local;
                }
            }
        }
        return local;
    }

    /** 预约记录 DAO */
    public static ReserveDao getReserveRecordDao() {
        ReserveDao local = reserveDao;
        if (local == null) {
            synchronized (DaoFactory.class) {
                local = reserveDao;
                if (local == null) {
                    local = EFFECTIVE == StorageType.DB ? DbReserveDao.getInstance() : FileReserveDao.getInstance();
                    reserveDao = local;
                }
            }
        }
        return local;
    }

    /** 操作日志 DAO：日志体量大、写入频繁，固定落文件，不参与 file/db 切换 */
    public static OperationLogDao getOperationLogDao() {
        OperationLogDao local = operationLogDao;
        if (local == null) {
            synchronized (DaoFactory.class) {
                local = operationLogDao;
                if (local == null) {
                    local = FileOperationLogDao.getInstance();
                    operationLogDao = local;
                }
            }
        }
        return local;
    }
}
