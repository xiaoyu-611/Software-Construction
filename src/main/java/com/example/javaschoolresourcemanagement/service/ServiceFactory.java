package com.example.javaschoolresourcemanagement.service;

import com.example.javaschoolresourcemanagement.service.decorator.ServiceCostRecorder;
import com.example.javaschoolresourcemanagement.service.decorator.TimingReserveService;

/**
 * 服务装配工厂（任务 18）
 * <p>
 * 职责：决定「Controller 拿到的到底是原始服务还是被装饰过的服务」。
 * 装饰器的组装只发生在这一处，Controller 与 Service 实现都不知道装饰器的存在：
 * <pre>
 * Controller → TimingReserveService(装饰器) → ReserveServiceImpl(真实业务)
 * </pre>
 * 想加缓存、限流，只需在这里再包一层；想关掉耗时统计，把 RESERVE_SERVICE 换回原始实现即可。
 *
 * @author 12421
 */
public final class ServiceFactory {

    /** 耗时记录器：装饰器与外部（演示/报表）共用同一份统计数据 */
    private static final ServiceCostRecorder COST_RECORDER = new ServiceCostRecorder();

    /** 预约服务：真实实现外面套一层耗时统计装饰器 */
    private static final ReserveService RESERVE_SERVICE =
            new TimingReserveService(ReserveServiceImpl.getInstance(), COST_RECORDER);

    private ServiceFactory() {
    }

    /** 预约服务（已装饰） */
    public static ReserveService getReserveService() {
        return RESERVE_SERVICE;
    }

    /** 耗时记录器，供演示/自检读取 */
    public static ServiceCostRecorder getCostRecorder() {
        return COST_RECORDER;
    }

    /** 用户服务（暂未装饰，需要时按同样方式包装） */
    public static UserService getUserService() {
        return UserServiceImpl.getInstance();
    }

    /** 资源服务（暂未装饰，需要时按同样方式包装） */
    public static ResourceService getResourceService() {
        return ResourceServiceImpl.getInstance();
    }

    /** 操作日志服务（暂未装饰，需要时按同样方式包装） */
    public static OperationLogService getOperationLogService() {
        return OperationLogServiceImpl.getInstance();
    }
}
