package com.example.javaschoolresourcemanagement.view;

import com.example.javaschoolresourcemanagement.common.Result;
import com.example.javaschoolresourcemanagement.controller.OperationLogController;
import com.example.javaschoolresourcemanagement.controller.ReserveController;
import com.example.javaschoolresourcemanagement.controller.ResourceController;
import com.example.javaschoolresourcemanagement.entity.CampusResource;
import com.example.javaschoolresourcemanagement.entity.OperationLogRecord;
import com.example.javaschoolresourcemanagement.entity.ReserveRecord;
import com.example.javaschoolresourcemanagement.entity.ResourceStatDTO;
import com.example.javaschoolresourcemanagement.entity.User;
import com.example.javaschoolresourcemanagement.entity.UserStatDTO;
import com.example.javaschoolresourcemanagement.enums.ReserveStatus;

import java.util.List;
import java.util.Map;

/**
 * 管理员视图（MVC-View）
 * <p>
 * 只做三件事：打印管理员菜单、读取控制台输入、把参数交给 Controller 并展示 Result。
 * 不含权限校验、状态机判断、文件读写等逻辑。
 *
 * @author 12421
 */
public class AdminView {

    private final ConsoleReader reader;
    private final ResourceController resourceController;
    private final ReserveController reserveController;
    /** 任务 15：操作日志查询控制器 */
    private final OperationLogController operationLogController;
    /** 当前登录管理员，仅作为参数透传给 Controller */
    private final User currentUser;

    public AdminView(ConsoleReader reader, ResourceController resourceController,
                     ReserveController reserveController, OperationLogController operationLogController,
                     User currentUser) {
        this.reader = reader;
        this.resourceController = resourceController;
        this.reserveController = reserveController;
        this.operationLogController = operationLogController;
        this.currentUser = currentUser;
    }

    /** 管理员菜单主循环 */
    public void start() {
        while (true) {
            printMenu();
            int op = reader.readInt("请选择操作：");
            if (op == 0) {
                return;
            }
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
                case 11: doResourceStat(); break;
                case 12: doHotRank(); break;
                case 13: doUserStat(); break;
                case 14: doStatusSummary(); break;
                case 15: doQueryAllLogs(); break;
                case 16: doQueryLogsByUser(); break;
                default: ConsolePrinter.println("无效选项！");
            }
        }
    }

    private void printMenu() {
        ConsolePrinter.println("\n===== 管理员菜单 =====");
        ConsolePrinter.println("1. 新增资源");
        ConsolePrinter.println("2. 查看全部资源");
        ConsolePrinter.println("3. 修改资源");
        ConsolePrinter.println("4. 删除资源");
        ConsolePrinter.println("5. 按名称查询资源");
        ConsolePrinter.println("6. 查看全部预约记录");
        ConsolePrinter.println("7. 查看待审核预约");
        ConsolePrinter.println("8. 审核通过");
        ConsolePrinter.println("9. 审核驳回");
        ConsolePrinter.println("10. 按条件查询预约");
        ConsolePrinter.println("11. 资源预约统计报表");
        ConsolePrinter.println("12. 热门资源 TOP 排行");
        ConsolePrinter.println("13. 全部用户预约统计");
        ConsolePrinter.println("14. 全局预约状态汇总");
        ConsolePrinter.println("15. 查询全部操作日志（按时间倒序）");
        ConsolePrinter.println("16. 按用户名查询操作日志");
        ConsolePrinter.println("0. 返回主菜单");
    }

    private void doAddResource() {
        String name = reader.readLine("资源名称：");
        String type = reader.readLine("资源类型（教室/实验室/设备/场地）：");
        String location = reader.readLine("位置描述：");
        String description = reader.readLine("简要描述：");

        Result<CampusResource> result =
                resourceController.addResource(name, type, location, description, currentUser);
        if (result.isSuccess()) {
            ConsolePrinter.println(result.getMsg());
            ConsolePrinter.println("资源ID：" + result.getData().getId());
        } else {
            ConsolePrinter.println("操作失败：" + result.getMsg());
        }
    }

    private void doListAll() {
        Result<List<CampusResource>> result = resourceController.listAll(currentUser);
        if (result.isSuccess()) {
            ConsolePrinter.printResourceList(result.getData());
        } else {
            ConsolePrinter.println(result.getMsg());
        }
    }

    private void doUpdate() {
        String id = reader.readLine("请输入要修改的资源ID：");
        String name = reader.readLine("新名称（直接回车表示不修改）：");
        String type = reader.readLine("新类型（直接回车表示不修改）：");
        String location = reader.readLine("新位置（直接回车表示不修改）：");
        String description = reader.readLine("新描述（直接回车表示不修改）：");
        String statusStr = reader.readLine("新状态（AVAILABLE/OCCUPIED/DISABLED，直接回车表示不修改）：");

        Result<Void> result = resourceController.updateResource(
                id, name, type, location, description, statusStr, currentUser);
        ConsolePrinter.printResult(result);
    }

    private void doDelete() {
        String id = reader.readLine("请输入要删除的资源ID：");
        ConsolePrinter.printResult(resourceController.deleteResource(id, currentUser));
    }

    private void doSearchByName() {
        String keyword = reader.readLine("请输入资源名称关键词：");
        Result<List<CampusResource>> result = resourceController.searchByName(keyword);
        if (result.isSuccess()) {
            ConsolePrinter.printResourceList(result.getData());
        } else {
            ConsolePrinter.println(result.getMsg());
        }
    }

    private void doListAllReservations() {
        Result<List<ReserveRecord>> result = reserveController.queryAllReservations();
        if (result.isSuccess()) {
            ConsolePrinter.printReserveList(result.getData());
        } else {
            ConsolePrinter.println(result.getMsg());
        }
    }

    private void doListPending() {
        Result<List<ReserveRecord>> result = reserveController.queryPendingReservations(currentUser);
        if (result.isSuccess()) {
            ConsolePrinter.printReserveList(result.getData());
        } else {
            ConsolePrinter.println(result.getMsg());
        }
    }

    private void doApprove() {
        ConsolePrinter.println("提示：可在【7. 查看待审核预约】中获取待审核记录ID。");
        String recordId = reader.readLine("请输入要审核通过的预约记录ID：");
        ConsolePrinter.printResult(reserveController.approveReserve(recordId, currentUser));
    }

    private void doReject() {
        ConsolePrinter.println("提示：可在【7. 查看待审核预约】中获取待审核记录ID。");
        String recordId = reader.readLine("请输入要驳回的预约记录ID：");
        String rejectReason = reader.readLine("请输入驳回原因：");
        ConsolePrinter.printResult(reserveController.rejectReserve(recordId, rejectReason, currentUser));
    }

    private void doQueryByCondition() {
        String resourceId = reader.readLine("请输入资源ID（直接回车表示不限）：");
        String username = reader.readLine("请输入申请人用户名（直接回车表示不限）：");
        String statusStr = reader.readLine("请输入状态（PENDING/PASS/REJECT/CANCEL，直接回车表示不限）：");
        Result<List<ReserveRecord>> result =
                reserveController.queryByCondition(resourceId, username, statusStr);
        if (result.isSuccess()) {
            ConsolePrinter.printReserveList(result.getData());
        } else {
            ConsolePrinter.println(result.getMsg());
        }
    }

    // ==================== 任务 14：统计报表（View 只负责展示） ====================

    private void doResourceStat() {
        Result<List<ResourceStatDTO>> result = reserveController.statByResource();
        if (result.isSuccess()) {
            ConsolePrinter.println(result.getMsg());
            ConsolePrinter.printResourceStatList(result.getData());
        } else {
            ConsolePrinter.println(result.getMsg());
        }
    }

    private void doHotRank() {
        String topCountText = reader.readLine("请输入要展示的条数（例如 5）：");
        Result<List<ResourceStatDTO>> result = reserveController.topHotResources(topCountText);
        if (result.isSuccess()) {
            ConsolePrinter.println(result.getMsg());
            ConsolePrinter.printResourceStatList(result.getData());
        } else {
            ConsolePrinter.println(result.getMsg());
        }
    }

    private void doUserStat() {
        Result<List<UserStatDTO>> result = reserveController.statByUser();
        if (result.isSuccess()) {
            ConsolePrinter.println(result.getMsg());
            ConsolePrinter.printUserStatList(result.getData());
        } else {
            ConsolePrinter.println(result.getMsg());
        }
    }

    private void doStatusSummary() {
        Result<Map<ReserveStatus, Long>> result = reserveController.statusSummary();
        if (result.isSuccess()) {
            ConsolePrinter.println(result.getMsg());
            ConsolePrinter.printStatusSummary(result.getData());
        } else {
            ConsolePrinter.println(result.getMsg());
        }
    }

    // ==================== 任务 15：操作日志查询（仅管理员菜单可见） ====================

    private void doQueryAllLogs() {
        Result<List<OperationLogRecord>> result = operationLogController.queryAll();
        if (result.isSuccess()) {
            ConsolePrinter.println(result.getMsg());
            ConsolePrinter.printLogList(result.getData());
        } else {
            ConsolePrinter.println(result.getMsg());
        }
    }

    private void doQueryLogsByUser() {
        String username = reader.readLine("请输入要筛选的用户名：");
        Result<List<OperationLogRecord>> result = operationLogController.queryByUsername(username);
        if (result.isSuccess()) {
            ConsolePrinter.println(result.getMsg());
            ConsolePrinter.printLogList(result.getData());
        } else {
            ConsolePrinter.println(result.getMsg());
        }
    }
}
