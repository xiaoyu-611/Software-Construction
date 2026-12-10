package com.example.javaschoolresourcemanagement.dao;

/**
 * DAO 简单工厂
 * <p>
 * 统一封装 DAO 对象的创建，业务层只向工厂索取，不关心实例如何创建：
 * 当前阶段只生产文件存储版本（任务 19 再按配置扩展 file / db）。
 * 工厂内部调用各 DAO 的 getInstance()，返回的始终是全局唯一单例。
 */
public class DaoFactory {

    /** 私有构造，禁止外部 new 工厂 */
    private DaoFactory() {
    }

    /** 用户 DAO（UserDaoFileImpl 单例） */
    public static UserDao getUserDao() {
        return UserDaoFileImpl.getInstance();
    }

    /** 校园资源 DAO（ResourceDaoFileImpl 单例） */
    public static ResourceDao getResourceDao() {
        return ResourceDaoFileImpl.getInstance();
    }

    /** 预约记录 DAO（ReserveDaoFileImpl 单例，即预约记录 DAO） */
    public static ReserveDao getReserveRecordDao() {
        return ReserveDaoFileImpl.getInstance();
    }

    /** 操作日志 DAO（OperationLogDaoFileImpl 单例，任务 15） */
    public static OperationLogDao getOperationLogDao() {
        return OperationLogDaoFileImpl.getInstance();
    }
}
