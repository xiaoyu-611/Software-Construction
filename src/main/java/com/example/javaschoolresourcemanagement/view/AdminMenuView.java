package com.example.javaschoolresourcemanagement.view;

import com.example.javaschoolresourcemanagement.entity.CampusResource;
import com.example.javaschoolresourcemanagement.entity.ReserveRecord;
import com.example.javaschoolresourcemanagement.entity.Result;
import com.example.javaschoolresourcemanagement.entity.User;
import com.example.javaschoolresourcemanagement.service.ReserveService;
import com.example.javaschoolresourcemanagement.service.ResourceService;

import java.util.List;
import java.util.Scanner;

public class AdminMenuView {
    private final Scanner scanner;
    private final ResourceService resourceService;
    private final ReserveService reserveService;
    private final User currentUser;

    public AdminMenuView(Scanner scanner, ResourceService resourceService,
                         ReserveService reserveService, User currentUser) {
        this.scanner = scanner;
        this.resourceService = resourceService;
        this.reserveService = reserveService;
        this.currentUser = currentUser;
    }

    public void show() {
        while (true) {
            System.out.println("\n===== 管理员菜单 =====");
            System.out.println("1. 新增资源");
            System.out.println("2. 查看全部资源");
            System.out.println("3. 修改资源");
            System.out.println("4. 删除资源");
            System.out.println("5. 按名称查询资源");
            System.out.println("6. 查看全部预约记录");
            System.out.println("7. 查看待审核预约");
            System.out.println("8. 审核通过");
            System.out.println("9. 审核驳回");
            System.out.println("10. 按条件查询预约");
            System.out.println("0. 返回主菜单");
            System.out.print("请选择操作：");
            int op = readInt();
            if (op == 0) return;

            switch (op) {
                case 1: doAddResource(); break;
                case 2: doListAll(); break;
                case 3: doUpdate(); break;
                case 4: doDelete(); break;
                case 5: doSearchByName(); break;
                case 6: doListAllReservations(); break;
                case 7: doListPending(); break;
                case 8: doApprove(); break;
                case 9: doReject(); break;
                case 10: doQueryByCondition(); break;
                default: System.out.println("无效选项！");
            }
        }
    }

    private void doAddResource() {
        System.out.print("资源名称：");
        String name = scanner.nextLine().trim();
        System.out.print("资源类型（教室/实验室/设备/场地）：");
        String type = scanner.nextLine().trim();
        System.out.print("位置描述：");
        String location = scanner.nextLine().trim();
        System.out.print("简要描述：");
        String description = scanner.nextLine().trim();

        Result<CampusResource> result = resourceService.addResource(name, type, location, description, currentUser);
        if (result.isSuccess()) {
            System.out.println(result.getMsg());
            System.out.println("资源ID：" + result.getData().getId());
        } else {
            System.out.println("操作失败：" + result.getMsg());
        }
    }

    private void doListAll() {
        Result<List<CampusResource>> result = resourceService.findAll(currentUser);
        if (result.isSuccess()) {
            ConsolePrinter.printResourceList(result.getData());
        } else {
            System.out.println(result.getMsg());
        }
    }

    private void doUpdate() {
        System.out.print("请输入要修改的资源ID：");
        String id = scanner.nextLine().trim();
        System.out.print("新名称（直接回车表示不修改）：");
        String name = scanner.nextLine().trim();
        System.out.print("新类型（直接回车表示不修改）：");
        String type = scanner.nextLine().trim();
        System.out.print("新位置（直接回车表示不修改）：");
        String location = scanner.nextLine().trim();
        System.out.print("新描述（直接回车表示不修改）：");
        String description = scanner.nextLine().trim();
        System.out.print("新状态（AVAILABLE/OCCUPIED/DISABLED，直接回车表示不修改）：");
        String statusStr = scanner.nextLine().trim();

        Result<Void> result = resourceService.updateResource(id, name, type, location, description, statusStr, currentUser);
        System.out.println(result.isSuccess() ? result.getMsg() : "操作失败：" + result.getMsg());
    }

    private void doDelete() {
        System.out.print("请输入要删除的资源ID：");
        String id = scanner.nextLine().trim();
        Result<Void> result = resourceService.deleteResource(id, currentUser);
        System.out.println(result.isSuccess() ? result.getMsg() : "操作失败：" + result.getMsg());
    }

    private void doSearchByName() {
        System.out.print("请输入资源名称关键词：");
        String keyword = scanner.nextLine().trim();
        Result<List<CampusResource>> result = resourceService.searchByName(keyword);
        if (result.isSuccess()) {
            ConsolePrinter.printResourceList(result.getData());
        } else {
            System.out.println(result.getMsg());
        }
    }

    private void doListAllReservations() {
        Result<List<ReserveRecord>> result = reserveService.queryAllReservations();
        if (result.isSuccess()) {
            ConsolePrinter.printReserveList(result.getData());
        } else {
            System.out.println(result.getMsg());
        }
    }

    private void doListPending() {
        Result<List<ReserveRecord>> result = reserveService.queryPendingReservations(currentUser);
        if (result.isSuccess()) {
            ConsolePrinter.printReserveList(result.getData());
        } else {
            System.out.println(result.getMsg());
        }
    }

    private void doApprove() {
        System.out.println("提示：可在【7. 查看待审核预约】中获取待审核记录ID。");
        System.out.print("请输入要审核通过的预约记录ID：");
        String recordId = scanner.nextLine().trim();
        Result<Void> result = reserveService.approveReserve(recordId, currentUser);
        System.out.println(result.isSuccess() ? result.getMsg() : "操作失败：" + result.getMsg());
    }

    private void doReject() {
        System.out.println("提示：可在【7. 查看待审核预约】中获取待审核记录ID。");
        System.out.print("请输入要驳回的预约记录ID：");
        String recordId = scanner.nextLine().trim();
        System.out.print("请输入驳回原因：");
        String rejectReason = scanner.nextLine().trim();
        Result<Void> result = reserveService.rejectReserve(recordId, rejectReason, currentUser);
        System.out.println(result.isSuccess() ? result.getMsg() : "操作失败：" + result.getMsg());
    }

    private void doQueryByCondition() {
        System.out.print("请输入资源ID（直接回车表示不限）：");
        String resourceId = scanner.nextLine().trim();
        System.out.print("请输入申请人用户名（直接回车表示不限）：");
        String username = scanner.nextLine().trim();
        System.out.print("请输入状态（PENDING/PASS/REJECT/CANCEL，直接回车表示不限）：");
        String statusStr = scanner.nextLine().trim();
        Result<List<ReserveRecord>> result = reserveService.queryReservationsByCondition(resourceId, username, statusStr);
        if (result.isSuccess()) {
            ConsolePrinter.printReserveList(result.getData());
        } else {
            System.out.println(result.getMsg());
        }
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
