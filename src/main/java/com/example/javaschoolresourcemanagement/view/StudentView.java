package com.example.javaschoolresourcemanagement.view;

import com.example.javaschoolresourcemanagement.common.Result;
import com.example.javaschoolresourcemanagement.controller.ReserveController;
import com.example.javaschoolresourcemanagement.controller.ResourceController;
import com.example.javaschoolresourcemanagement.entity.CampusResource;
import com.example.javaschoolresourcemanagement.entity.ReserveRecord;
import com.example.javaschoolresourcemanagement.entity.User;

import java.util.List;

/**
 * 学生视图（MVC-View）
 * <p>
 * 只做三件事：打印学生菜单、读取控制台输入、把参数交给 Controller 并展示 Result。
 * 预约时间冲突、资源占用判断、可取消状态判断全部由 Service 负责。
 *
 * @author 12421
 */
public class StudentView {

    private final ConsoleReader reader;
    private final ResourceController resourceController;
    private final ReserveController reserveController;
    /** 当前登录学生，仅作为参数透传给 Controller */
    private final User currentUser;

    public StudentView(ConsoleReader reader, ResourceController resourceController,
                       ReserveController reserveController, User currentUser) {
        this.reader = reader;
        this.resourceController = resourceController;
        this.reserveController = reserveController;
        this.currentUser = currentUser;
    }

    /** 学生菜单主循环 */
    public void start() {
        while (true) {
            printMenu();
            int op = reader.readInt("请选择操作：");
            if (op == 0) {
                return;
            }
            switch (op) {
                case 1: doListAvailable(); break;
                case 2: doSubmitReserve(); break;
                case 3: doQueryMyReservations(); break;
                case 4: doCancelReserve(); break;
                default: ConsolePrinter.println("无效选项！");
            }
        }
    }

    private void printMenu() {
        ConsolePrinter.println("\n===== 学生菜单 =====");
        ConsolePrinter.println("1. 查看可预约资源");
        ConsolePrinter.println("2. 提交预约申请");
        ConsolePrinter.println("3. 查看我的预约（含状态与驳回原因）");
        ConsolePrinter.println("4. 取消预约（仅【待审核】【已通过】可取消）");
        ConsolePrinter.println("0. 返回主菜单");
    }

    private void doListAvailable() {
        Result<List<CampusResource>> result = resourceController.listAvailable();
        if (result.isSuccess()) {
            ConsolePrinter.printResourceList(result.getData());
        } else {
            ConsolePrinter.println(result.getMsg());
        }
    }

    private void doSubmitReserve() {
        String resourceId = reader.readLine("请输入要预约的资源ID：");
        String startText = reader.readLine("请输入预约开始时间（格式：yyyy-MM-ddTHH:mm）：");
        String endText = reader.readLine("请输入预约结束时间（格式同上）：");
        String remark = reader.readLine("请输入备注（可空）：");

        Result<ReserveRecord> result =
                reserveController.submitReserve(resourceId, startText, endText, remark, currentUser);
        if (result.isSuccess()) {
            ConsolePrinter.println(result.getMsg());
            ConsolePrinter.println("预约记录ID：" + result.getData().getRecordId());
        } else {
            ConsolePrinter.println("操作失败：" + result.getMsg());
        }
    }

    private void doQueryMyReservations() {
        Result<List<ReserveRecord>> result = reserveController.queryMyReservations(currentUser);
        if (result.isSuccess()) {
            ConsolePrinter.printReserveList(result.getData());
        } else {
            ConsolePrinter.println(result.getMsg());
        }
    }

    private void doCancelReserve() {
        ConsolePrinter.println("提示：仅【待审核】【已通过】状态可取消，可在【3. 查看我的预约】中获取记录ID。");
        String recordId = reader.readLine("请输入要取消的预约记录ID：");
        ConsolePrinter.printResult(reserveController.cancelReserve(recordId, currentUser));
    }
}
