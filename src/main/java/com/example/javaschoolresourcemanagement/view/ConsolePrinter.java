package com.example.javaschoolresourcemanagement.view;

import com.example.javaschoolresourcemanagement.common.Result;
import com.example.javaschoolresourcemanagement.entity.CampusResource;
import com.example.javaschoolresourcemanagement.entity.OperationLogRecord;
import com.example.javaschoolresourcemanagement.entity.ReserveRecord;
import com.example.javaschoolresourcemanagement.entity.ResourceStatDTO;
import com.example.javaschoolresourcemanagement.entity.UserStatDTO;
import com.example.javaschoolresourcemanagement.enums.ReserveStatus;

import java.io.PrintStream;
import java.util.List;
import java.util.Map;

/**
 * 控制台输出组件（View 层内部工具）
 * <p>
 * 集中管理所有 System.out 打印：提示信息、Result 结果、资源列表、预约记录表格。
 * Service / Dao 中不再出现任何打印语句，全部输出统一由本类完成。
 * <p>
 * 实现上只在一处引用 {@link System#out}，其余全部写 {@link #OUT}：
 * 既满足「打印出口集中在一处」的规范要求，也让将来把输出重定向到文件（如导出报表）
 * 只需改这一个字段，不必动 30 多处调用点。
 *
 * @author 12421
 */
public final class ConsolePrinter {

    /** 统一输出流：所有打印都走这里，便于重定向到文件或在测试中替换 */
    private static final PrintStream OUT = System.out;

    /** 空数据提示文案，五处复用 */
    private static final String EMPTY_DATA_MESSAGE = "暂无数据";

    private ConsolePrinter() {
    }

    public static void print(String text) {
        OUT.print(text);
    }

    public static void println(String text) {
        OUT.println(text);
    }

    /** 打印业务操作结果：成功输出提示语，失败统一加「操作失败：」前缀 */
    public static void printResult(Result<?> result) {
        if (result.isSuccess()) {
            OUT.println(result.getMsg());
        } else {
            OUT.println("操作失败：" + result.getMsg());
        }
    }

    /** 打印资源列表 */
    public static void printResourceList(List<CampusResource> resources) {
        if (resources == null || resources.isEmpty()) {
            OUT.println(EMPTY_DATA_MESSAGE);
            return;
        }
        OUT.printf("%-40s %-15s %-8s %-8s %-15s %s%n",
                "ID", "名称", "类型", "状态", "位置", "描述");
        OUT.println("----------------------------------------------------------------------------------------------------");
        for (CampusResource r : resources) {
            OUT.printf("%-40s %-15s %-8s %-8s %-15s %s%n",
                    r.getId(), r.getName(), r.getType(),
                    r.getStatus().getLabel(), r.getLocation(), r.getDescription());
        }
    }

    /** 打印预约记录列表 */
    public static void printReserveList(List<ReserveRecord> list) {
        if (list == null || list.isEmpty()) {
            OUT.println(EMPTY_DATA_MESSAGE);
            return;
        }
        OUT.printf("%-40s %-40s %-12s %-8s %-20s %-20s %-20s %s%n",
                "记录ID", "资源ID", "申请人", "状态", "申请时间", "开始时间", "结束时间", "备注");
        OUT.println("--------------------------------------------------------------------------------------------------------");
        for (ReserveRecord r : list) {
            printReserveRecord(r);
        }
    }

    /** 打印单条预约记录（审核信息单独一行，避免表格过宽） */
    public static void printReserveRecord(ReserveRecord r) {
        OUT.printf("%-40s %-40s %-12s %-8s %-20s %-20s %-20s %s%n",
                r.getRecordId(), r.getResourceId(), r.getApplicantUsername(),
                r.getStatus().getLabel(), r.getApplyTime().toString(), r.getReserveStartTime().toString(),
                r.getReserveEndTime().toString(), r.getRemark());
        if (hasAuditInfo(r)) {
            StringBuilder sb = new StringBuilder("    审核信息：审核时间=");
            sb.append(r.getAuditTime() == null ? "-" : r.getAuditTime().toString());
            if (hasRejectReason(r)) {
                sb.append("，驳回原因=").append(r.getRejectReason());
            }
            OUT.println(sb);
        }
    }

    /** 该记录是否有审核信息：审核时间或驳回原因任一存在 */
    private static boolean hasAuditInfo(ReserveRecord r) {
        return r.getAuditTime() != null || hasRejectReason(r);
    }

    /** 是否有驳回原因（非 null 且非空串） */
    private static boolean hasRejectReason(ReserveRecord r) {
        return r.getRejectReason() != null && !r.getRejectReason().isEmpty();
    }

    // ==================== 任务 14：统计报表打印 ====================

    /** 打印资源预约统计报表 */
    public static void printResourceStatList(List<ResourceStatDTO> list) {
        if (list == null || list.isEmpty()) {
            OUT.println(EMPTY_DATA_MESSAGE);
            return;
        }
        OUT.printf("%-40s %-15s %-8s %-8s %-8s %-8s %-9s%n",
                "资源ID", "资源名称", "总申请", "通过", "驳回", "取消", "通过率");
        OUT.println("--------------------------------------------------------------------------------------------------------");
        for (ResourceStatDTO s : list) {
            OUT.printf("%-40s %-15s %-8d %-8d %-8d %-8d %-9s%n",
                    s.getResourceId(), s.getResourceName(), s.getTotalApplyCount(),
                    s.getPassCount(), s.getRejectCount(), s.getCancelCount(),
                    formatRate(s.getPassRate()));
        }
    }

    /** 打印用户预约统计报表 */
    public static void printUserStatList(List<UserStatDTO> list) {
        if (list == null || list.isEmpty()) {
            OUT.println(EMPTY_DATA_MESSAGE);
            return;
        }
        OUT.printf("%-20s %-10s %-10s %-10s%n", "申请人", "总提交", "通过", "驳回");
        OUT.println("--------------------------------------------------------");
        for (UserStatDTO s : list) {
            OUT.printf("%-20s %-10d %-10d %-10d%n",
                    s.getApplicantUsername(), s.getTotalApplyCount(),
                    s.getPassCount(), s.getRejectCount());
        }
    }

    /** 打印全局预约状态汇总；summary 为 EnumMap，遍历顺序与枚举声明顺序一致 */
    public static void printStatusSummary(Map<ReserveStatus, Long> summary) {
        if (summary == null || summary.isEmpty()) {
            OUT.println(EMPTY_DATA_MESSAGE);
            return;
        }
        OUT.printf("%-12s %-10s%n", "状态", "预约数量");
        OUT.println("------------------------");
        summary.forEach((status, count) ->
                OUT.printf("%-12s %-10d%n", status.getLabel(), count));
    }

    /** 通过率显示为百分比，保留 1 位小数 */
    private static String formatRate(double rate) {
        return String.format("%.1f%%", rate * 100);
    }

    // ==================== 任务 15：操作日志打印 ====================

    /** 打印操作日志列表（一条日志占 5 行，字段多，不用单行表格） */
    public static void printLogList(List<OperationLogRecord> list) {
        if (list == null || list.isEmpty()) {
            OUT.println(EMPTY_DATA_MESSAGE);
            return;
        }
        int index = 1;
        for (OperationLogRecord log : list) {
            OUT.println("--------------------------------------------------------------");
            OUT.println("【" + index + "】" + (log.getOperateTime() == null ? "-" : log.getOperateTime())
                    + "  操作人：" + log.getUsername() + "  操作：" + log.getOperationDesc());
            OUT.println("    方法：" + log.getMethodFullName());
            OUT.println("    入参：" + log.getParams());
            OUT.println("    结果：" + log.getResultInfo());
            if (log.getExceptionMsg() != null && !log.getExceptionMsg().isEmpty()) {
                OUT.println("    异常：" + log.getExceptionMsg());
            }
            index++;
        }
        OUT.println("--------------------------------------------------------------");
    }
}
