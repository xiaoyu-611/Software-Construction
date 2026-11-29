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
        System.out.printf("%-40s %-40s %-15s %-20s %-20s %-20s %-8s %s%n",
                "记录ID", "资源ID", "申请人", "申请时间", "开始时间", "结束时间", "状态", "备注");
        System.out.println("--------------------------------------------------------------------------------------------------------");
        for (ReserveRecord r : list) {
            printReserveRecord(r);
        }
    }

    public static void printReserveRecord(ReserveRecord r) {
        System.out.printf("%-40s %-40s %-15s %-20s %-20s %-20s %-8s %s%n",
                r.getRecordId(), r.getResourceId(), r.getApplicantUsername(),
                r.getApplyTime().toString(), r.getReserveStartTime().toString(),
                r.getReserveEndTime().toString(), r.getStatus().getLabel(), r.getRemark());
    }
}