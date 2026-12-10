package com.example.javaschoolresourcemanagement.view;

import com.example.javaschoolresourcemanagement.common.Result;
import com.example.javaschoolresourcemanagement.entity.CampusResource;
import com.example.javaschoolresourcemanagement.entity.ReserveRecord;

import java.util.List;

/**
 * 控制台输出组件（View 层内部工具）
 * <p>
 * 集中管理所有 System.out 打印：提示信息、Result 结果、资源列表、预约记录表格。
 * Service / Dao 中不再出现任何打印语句，全部输出统一由本类完成。
 */
public final class ConsolePrinter {

    private ConsolePrinter() {
    }

    public static void print(String text) {
        System.out.print(text);
    }

    public static void println(String text) {
        System.out.println(text);
    }

    /** 打印业务操作结果：成功输出提示语，失败统一加「操作失败：」前缀 */
    public static void printResult(Result<?> result) {
        if (result.isSuccess()) {
            System.out.println(result.getMsg());
        } else {
            System.out.println("操作失败：" + result.getMsg());
        }
    }

    /** 打印资源列表 */
    public static void printResourceList(List<CampusResource> resources) {
        if (resources == null || resources.isEmpty()) {
            System.out.println("暂无数据");
            return;
        }
        System.out.printf("%-40s %-15s %-8s %-8s %-15s %s%n",
                "ID", "名称", "类型", "状态", "位置", "描述");
        System.out.println("----------------------------------------------------------------------------------------------------");
        for (CampusResource r : resources) {
            System.out.printf("%-40s %-15s %-8s %-8s %-15s %s%n",
                    r.getId(), r.getName(), r.getType(),
                    r.getStatus().getLabel(), r.getLocation(), r.getDescription());
        }
    }

    /** 打印预约记录列表 */
    public static void printReserveList(List<ReserveRecord> list) {
        if (list == null || list.isEmpty()) {
            System.out.println("暂无数据");
            return;
        }
        System.out.printf("%-40s %-40s %-12s %-8s %-20s %-20s %-20s %s%n",
                "记录ID", "资源ID", "申请人", "状态", "申请时间", "开始时间", "结束时间", "备注");
        System.out.println("--------------------------------------------------------------------------------------------------------");
        for (ReserveRecord r : list) {
            printReserveRecord(r);
        }
    }

    /** 打印单条预约记录（审核信息单独一行，避免表格过宽） */
    public static void printReserveRecord(ReserveRecord r) {
        System.out.printf("%-40s %-40s %-12s %-8s %-20s %-20s %-20s %s%n",
                r.getRecordId(), r.getResourceId(), r.getApplicantUsername(),
                r.getStatus().getLabel(), r.getApplyTime().toString(), r.getReserveStartTime().toString(),
                r.getReserveEndTime().toString(), r.getRemark());
        if (r.getAuditTime() != null || (r.getRejectReason() != null && !r.getRejectReason().isEmpty())) {
            StringBuilder sb = new StringBuilder("    审核信息：审核时间=");
            sb.append(r.getAuditTime() == null ? "-" : r.getAuditTime().toString());
            if (r.getRejectReason() != null && !r.getRejectReason().isEmpty()) {
                sb.append("，驳回原因=").append(r.getRejectReason());
            }
            System.out.println(sb);
        }
    }
}
