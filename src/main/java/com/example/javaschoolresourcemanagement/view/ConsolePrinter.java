package com.example.javaschoolresourcemanagement.view;

import com.example.javaschoolresourcemanagement.entity.CampusResource;
import com.example.javaschoolresourcemanagement.entity.ReserveRecord;

import java.util.List;

public class ConsolePrinter {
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

    public static void printReserveRecord(ReserveRecord r) {
        System.out.printf("%-40s %-40s %-12s %-8s %-20s %-20s %-20s %s%n",
                r.getRecordId(), r.getResourceId(), r.getApplicantUsername(),
                r.getStatus().getLabel(), r.getApplyTime().toString(), r.getReserveStartTime().toString(),
                r.getReserveEndTime().toString(), r.getRemark());
        // 审核信息（驳回原因、审核时间）单独一行展示，避免表格过宽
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
