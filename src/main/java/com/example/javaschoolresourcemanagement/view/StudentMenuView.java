package com.example.javaschoolresourcemanagement.view;

import com.example.javaschoolresourcemanagement.entity.CampusResource;
import com.example.javaschoolresourcemanagement.entity.ReserveRecord;
import com.example.javaschoolresourcemanagement.entity.Result;
import com.example.javaschoolresourcemanagement.entity.User;
import com.example.javaschoolresourcemanagement.service.ReserveService;
import com.example.javaschoolresourcemanagement.service.ResourceService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Scanner;

public class StudentMenuView {
    private final Scanner scanner;
    private final ResourceService resourceService;
    private final ReserveService reserveService;
    private final User currentUser;

    public StudentMenuView(Scanner scanner, ResourceService resourceService,
                           ReserveService reserveService, User currentUser) {
        this.scanner = scanner;
        this.resourceService = resourceService;
        this.reserveService = reserveService;
        this.currentUser = currentUser;
    }

    public void show() {
        while (true) {
            System.out.println("\n===== 学生菜单 =====");
            System.out.println("1. 查看可预约资源");
            System.out.println("2. 提交预约申请");
            System.out.println("3. 查看我的预约（含状态与驳回原因）");
            System.out.println("4. 取消预约（仅【待审核】【已通过】可取消）");
            System.out.println("0. 返回主菜单");
            System.out.print("请选择操作：");
            int op = readInt();
            if (op == 0) return;

            switch (op) {
                case 1: doListAvailable(); break;
                case 2: doSubmitReserve(); break;
                case 3: doQueryMyReservations(); break;
                case 4: doCancelReserve(); break;
                default: System.out.println("无效选项！");
            }
        }
    }

    private void doListAvailable() {
        Result<List<CampusResource>> result = resourceService.findAvailable();
        if (result.isSuccess()) {
            ConsolePrinter.printResourceList(result.getData());
        } else {
            System.out.println(result.getMsg());
        }
    }

    private void doSubmitReserve() {
        System.out.print("请输入要预约的资源ID：");
        String resourceId = scanner.nextLine().trim();
        System.out.print("请输入预约开始时间（格式：yyyy-MM-ddTHH:mm）：");
        LocalDateTime start;
        try {
            start = LocalDateTime.parse(scanner.nextLine().trim());
        } catch (Exception e) {
            System.out.println("时间格式错误，请使用 yyyy-MM-ddTHH:mm 格式");
            return;
        }
        System.out.print("请输入预约结束时间（格式同上）：");
        LocalDateTime end;
        try {
            end = LocalDateTime.parse(scanner.nextLine().trim());
        } catch (Exception e) {
            System.out.println("时间格式错误，请使用 yyyy-MM-ddTHH:mm 格式");
            return;
        }
        System.out.print("请输入备注（可空）：");
        String remark = scanner.nextLine().trim();

        Result<ReserveRecord> result = reserveService.submitReserve(resourceId, start, end, remark, currentUser);
        if (result.isSuccess()) {
            System.out.println(result.getMsg());
            System.out.println("预约记录ID：" + result.getData().getRecordId());
        } else {
            System.out.println("操作失败：" + result.getMsg());
        }
    }

    private void doQueryMyReservations() {
        Result<List<ReserveRecord>> result = reserveService.queryMyReservations(currentUser);
        if (result.isSuccess()) {
            ConsolePrinter.printReserveList(result.getData());
        } else {
            System.out.println(result.getMsg());
        }
    }

    private void doCancelReserve() {
        System.out.println("提示：仅【待审核】【已通过】状态可取消，可在【3. 查看我的预约】中获取记录ID。");
        System.out.print("请输入要取消的预约记录ID：");
        String recordId = scanner.nextLine().trim();
        Result<Void> result = reserveService.cancelReserve(recordId, currentUser);
        System.out.println(result.isSuccess() ? result.getMsg() : "操作失败：" + result.getMsg());
    }

    private int readInt() {
        while (true) {
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.print("输入无效，请输入数字：");
            }
        }
    }
}
