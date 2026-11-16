import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.UUID;
import java.util.Comparator;
import java.util.Optional;
import java.util.stream.Collectors;

public class SystemMain {
    private static final List<User> userList = new ArrayList<>();
    private static final List<CampusResource> resourceList = new ArrayList<>();
    private static final Scanner scanner = new Scanner(System.in);
    private static final List<ReserveRecord> reserveRecordList = new ArrayList<>();
    private static User currentUser = null;   // 当前登录用户

    public static void main(String[] args) {
        // 启动时加载持久化数据
        userList.addAll(FileUtil.loadUsers());
        resourceList.addAll(ResourceFileUtil.loadResources());
        reserveRecordList.addAll(ReserveFileUtil.loadReserveRecords());

        while (true) {
            System.out.println("\n===== 校园资源预约系统 V2.1 =====");
            System.out.println("1. 登录");
            System.out.println("2. 注册");
            System.out.println("0. 退出程序");
            System.out.print("请选择操作：");

            int op = readInt();
            if (op == 0) {
                System.out.println("程序退出，感谢使用！");
                scanner.close();
                return;
            }

            try {
                switch (op) {
                    case 1: {
                        Result<User> loginResult = doLogin();
                        if (loginResult.isSuccess()) {
                            currentUser = loginResult.getData();
                            System.out.println("登录成功！欢迎 " + currentUser.getUsername());
                            showRoleMenu(currentUser);
                        } else {
                            System.out.println("操作失败：" + loginResult.getMsg());
                        }
                        break;
                    }
                    case 2: {
                        Result<User> regResult = doRegister();
                        if (regResult.isSuccess()) {
                            System.out.println(regResult.getMsg());
                            System.out.println(regResult.getData());
                        } else {
                            System.out.println("操作失败：" + regResult.getMsg());
                        }
                        break;
                    }
                    default:
                        System.out.println("选项不存在，请重新输入！");
                }
            } catch (BusinessException e) {
                System.out.println("操作失败：" + e.getMessage());
            } catch (Exception e) {
                System.out.println("系统出现未知错误！");
            }
        }
    }

    // ==================== 用户模块 ====================

    private static Result<User> doLogin() {
        System.out.print("请输入账号：");
        String username = scanner.nextLine().trim();
        System.out.print("请输入密码：");
        String password = scanner.nextLine();

        if (username.isEmpty()) {
            return Result.fail("账号不能为空！");
        }
        if (password.isEmpty()) {
            return Result.fail("密码不能为空！");
        }

        for (User user : userList) {
            if (user.getUsername().equals(username)) {
                if (user.getPassword().equals(password)) {
                    return Result.success("登录成功", user);
                } else {
                    return Result.fail("密码错误！");
                }
            }
        }
        return Result.fail("用户不存在！");
    }

    private static Result<User> doRegister() {
        System.out.print("请输入用户名：");
        String username = scanner.nextLine().trim();
        System.out.print("请输入密码：");
        String password = scanner.nextLine();

        if (username.isEmpty()) {
            return Result.fail("账号不能为空！");
        }
        if (password.length() < 6) {
            return Result.fail("密码长度不能小于6位！");
        }

        for (User user : userList) {
            if (user.getUsername().equals(username)) {
                return Result.fail("该用户名已存在！");
            }
        }

        User newUser = new User(username, password, "student", LocalDateTime.now());
        userList.add(newUser);
        FileUtil.appendUser(newUser);
        return Result.success("注册成功", newUser);
    }

    // ==================== 角色菜单 ====================

    private static void showRoleMenu(User user) {
        if ("admin".equals(user.getRole())) {
            adminMenu();
        } else {
            studentMenu();
        }
    }

    private static void adminMenu() {
        while (true) {
            System.out.println("\n===== 管理员资源管理菜单 =====");
            System.out.println("1. 新增资源");
            System.out.println("2. 查看全部资源");
            System.out.println("3. 修改资源");
            System.out.println("4. 删除资源");
            System.out.println("5. 按名称查询资源");   // 任务8新增
            System.out.println("6. 查看全部预约记录");
            System.out.println("7. 审核预约");
            System.out.println("8. 按条件查询预约");// 任务9新增
            System.out.println("0. 返回主菜单");
            System.out.print("请选择操作：");

            int op = readInt();
            if (op == 0) {
                return;
            }

            try {
                switch (op) {
                    case 1: {
                        Result<CampusResource> result = addResource();
                        if (result.isSuccess()) {
                            System.out.println(result.getMsg());
                            System.out.println("资源ID：" + result.getData().getId());
                        } else {
                            System.out.println("操作失败：" + result.getMsg());
                        }
                        break;
                    }
                    case 2: {
                        Result<List<CampusResource>> result = listAllResources();
                        if (result.isSuccess()) {
                            printResourceList(result.getData());
                        } else {
                            System.out.println(result.getMsg());
                        }
                        break;
                    }
                    case 3: {
                        Result<Void> result = updateResource();
                        System.out.println(result.isSuccess() ? result.getMsg() : "操作失败：" + result.getMsg());
                        break;
                    }
                    case 4: {
                        Result<Void> result = deleteResource();
                        System.out.println(result.isSuccess() ? result.getMsg() : "操作失败：" + result.getMsg());
                        break;
                    }
                    case 5: {
                        System.out.print("请输入资源名称关键词：");
                        String keyword = scanner.nextLine().trim();
                        Result<List<CampusResource>> result = searchResourcesByName(keyword);
                        if (result.isSuccess()) {
                            printResourceList(result.getData());
                        } else {
                            System.out.println(result.getMsg());
                        }
                        break;
                    }
                    case 6: {
                        Result<List<ReserveRecord>> result = queryAllReservations();
                        if (result.isSuccess()) {
                            printReserveList(result.getData());
                        } else {
                            System.out.println(result.getMsg());
                        }
                        break;
                    }
                    case 7: {
                        Result<Void> result = auditReserve();
                        System.out.println(result.isSuccess() ? result.getMsg() : "操作失败：" + result.getMsg());
                        break;
                    }
                    case 8: {
                        queryReservationsByCondition();
                        break;
                    }
                    default:
                        System.out.println("无效选项！");
                }
            } catch (BusinessException e) {
                System.out.println("操作失败：" + e.getMessage());
            }
        }
    }

    private static void studentMenu() {
        while (true) {
            System.out.println("\n===== 学生菜单 =====");
            System.out.println("1. 查看可预约资源");
            System.out.println("2. 提交预约申请");
            System.out.println("3. 查询我的预约");
            System.out.println("4. 取消预约");
            System.out.println("0. 返回主菜单");
            System.out.print("请选择操作：");
            int op = readInt();
            if (op == 0) return;

            try {
                switch (op) {
                    case 1: {
                        Result<List<CampusResource>> result = listAvailableResources();
                        if (result.isSuccess()) {
                            printResourceList(result.getData());
                        } else {
                            System.out.println(result.getMsg());
                        }
                        break;
                    }
                    case 2: {
                        Result<ReserveRecord> result = submitReserve();
                        System.out.println(result.isSuccess() ? result.getMsg() : "操作失败：" + result.getMsg());
                        break;
                    }
                    case 3: {
                        Result<List<ReserveRecord>> result = queryMyReservations();
                        if (result.isSuccess()) {
                            printReserveList(result.getData());
                        } else {
                            System.out.println(result.getMsg());
                        }
                        break;
                    }
                    case 4: {
                        Result<Void> result = cancelReserve();
                        System.out.println(result.isSuccess() ? result.getMsg() : "操作失败：" + result.getMsg());
                        break;
                    }
                    default:
                        System.out.println("无效选项！");
                }
            } catch (BusinessException e) {
                System.out.println("操作失败：" + e.getMessage());
            }
        }
    }

    // ==================== 资源业务方法 ====================

    private static Result<CampusResource> addResource() {
        System.out.print("资源名称：");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) {
            return Result.fail("资源名称不能为空！");
        }

        System.out.print("资源类型（教室/实验室/设备/场地）：");
        String type = scanner.nextLine().trim();
        System.out.print("位置描述：");
        String location = scanner.nextLine().trim();
        System.out.print("简要描述：");
        String description = scanner.nextLine().trim();

        String id = "R-" + UUID.randomUUID().toString();
        CampusResource resource = new CampusResource(id, name, type,
                ResourceStatus.AVAILABLE, location, description);
        resourceList.add(resource);
        ResourceFileUtil.appendResource(resource);
        return Result.success("资源新增成功！", resource);
    }

    private static Result<List<CampusResource>> listAllResources() {
        if (resourceList.isEmpty()) {
            return Result.fail("当前没有任何资源。");
        }
        List<CampusResource> sortedList = resourceList.stream()
                .sorted(Comparator.comparing(CampusResource::getId))
                .collect(Collectors.toList());
        return Result.success("查询成功", sortedList);
    }
    private static Result<List<CampusResource>> listAvailableResources() {
        List<CampusResource> avail = resourceList.stream()
                .filter(r -> r.getStatus() == ResourceStatus.AVAILABLE)
                .sorted(Comparator.comparing(CampusResource::getId))
                .collect(Collectors.toList());

        if (avail.isEmpty()) {
            return Result.fail("暂无可预约资源。");
        }
        return Result.success("查询成功", avail);
    }

    private static Result<Void> updateResource() {
        System.out.print("请输入要修改的资源ID：");
        String id = scanner.nextLine().trim();
        Result<CampusResource> findResult = findResourceById(id);
        if (!findResult.isSuccess()) {
            return Result.fail(findResult.getMsg());
        }
        CampusResource res = findResult.getData();

        System.out.print("新名称（直接回车表示不修改）：");
        String name = scanner.nextLine().trim();
        if (!name.isEmpty()) res.setName(name);

        System.out.print("新类型（直接回车表示不修改）：");
        String type = scanner.nextLine().trim();
        if (!type.isEmpty()) res.setType(type);

        System.out.print("新位置（直接回车表示不修改）：");
        String location = scanner.nextLine().trim();
        if (!location.isEmpty()) res.setLocation(location);

        System.out.print("新描述（直接回车表示不修改）：");
        String desc = scanner.nextLine().trim();
        if (!desc.isEmpty()) res.setDescription(desc);

        System.out.print("新状态（AVAILABLE/OCCUPIED/DISABLED，直接回车表示不修改）：");
        String statusStr = scanner.nextLine().trim().toUpperCase();
        if (!statusStr.isEmpty()) {
            try {
                ResourceStatus newStatus = ResourceStatus.valueOf(statusStr);
                res.setStatus(newStatus);
            } catch (IllegalArgumentException e) {
                return Result.fail("状态值非法，只能是AVAILABLE、OCCUPIED或DISABLED！");
            }
        }

        ResourceFileUtil.writeAllResources(resourceList);
        return Result.success("资源修改成功！");
    }

    private static Result<Void> deleteResource() {
        System.out.print("请输入要删除的资源ID：");
        String id = scanner.nextLine().trim();
        Result<CampusResource> findResult = findResourceById(id);
        if (!findResult.isSuccess()) {
            return Result.fail(findResult.getMsg());
        }
        // 检查是否存在已通过(PASS)的预约记录，有则禁止删除
        boolean hasPass = reserveRecordList.stream()
                .anyMatch(r -> r.getResourceId().equals(id) && r.getStatus() == ReserveStatus.PASS);
        if (hasPass) {
            return Result.fail("该资源存在已通过的预约记录，禁止删除！");
        }
        resourceList.remove(findResult.getData());
        ResourceFileUtil.writeAllResources(resourceList);
        return Result.success("资源删除成功！");
    }

    private static Result<CampusResource> findResourceById(String id) {
        Optional<CampusResource> opt = resourceList.stream()
                .filter(r -> r.getId().equals(id))
                .findFirst();

        if (opt.isPresent()) {
            return Result.success("查询成功", opt.get());
        } else {
            return Result.fail("未找到该ID对应的资源！");
        }
        // 也可以用 orElseGet 等，但为了返回 Result 需要手动判断
    }

    private static Result<List<CampusResource>> searchResourcesByName(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return Result.fail("搜索关键词不能为空！");
        }
        List<CampusResource> result = resourceList.stream()
                .filter(r -> r.getName() != null && r.getName().toLowerCase().contains(keyword.toLowerCase()))
                .sorted(Comparator.comparing(CampusResource::getId))
                .collect(Collectors.toList());

        if (result.isEmpty()) {
            return Result.fail("未找到名称包含 \"" + keyword + "\" 的资源。");
        }
        return Result.success("查询成功，共 " + result.size() + " 条记录", result);
    }
    // ==================== 预约业务方法 ====================

    private static Result<ReserveRecord> submitReserve() {
        System.out.print("请输入要预约的资源ID：");
        String resourceId = scanner.nextLine().trim();
        Result<CampusResource> resResult = findResourceById(resourceId);
        if (!resResult.isSuccess()) {
            return Result.fail(resResult.getMsg());
        }
        CampusResource resource = resResult.getData();

        if (resource.getStatus() != ResourceStatus.AVAILABLE) {
            return Result.fail("该资源当前不可预约！");
        }

        System.out.print("请输入预约开始时间（格式：yyyy-MM-ddTHH:mm，如2025-04-15T10:00）：");
        String startStr = scanner.nextLine().trim();
        LocalDateTime start;
        try {
            start = LocalDateTime.parse(startStr);
        } catch (Exception e) {
            return Result.fail("时间格式错误，请使用 yyyy-MM-ddTHH:mm 格式");
        }
        System.out.print("请输入预约结束时间（格式同上）：");
        String endStr = scanner.nextLine().trim();
        LocalDateTime end;
        try {
            end = LocalDateTime.parse(endStr);
        } catch (Exception e) {
            return Result.fail("时间格式错误，请使用 yyyy-MM-ddTHH:mm 格式");
        }

        if (!start.isBefore(end)) {
            return Result.fail("预约开始时间必须早于结束时间！");
        }
        if (end.isBefore(LocalDateTime.now())) {
            return Result.fail("预约结束时间不能早于当前时间！");
        }

        boolean conflict = reserveRecordList.stream()
                .filter(r -> r.getResourceId().equals(resourceId))
                .filter(r -> r.getStatus() == ReserveStatus.PASS)
                .anyMatch(r -> start.isBefore(r.getReserveEndTime()) && end.isAfter(r.getReserveStartTime()));
        if (conflict) {
            return Result.fail("该时间段与已通过的预约冲突，请选择其他时间！");
        }

        System.out.print("请输入备注（可空）：");
        String remark = scanner.nextLine().trim();

        String recordId = "RR-" + UUID.randomUUID().toString();
        ReserveRecord record = new ReserveRecord(recordId, resourceId, currentUser.getUsername(),
                LocalDateTime.now(), start, end, ReserveStatus.PENDING, remark);
        reserveRecordList.add(record);
        ReserveFileUtil.appendRecord(record);
        return Result.success("预约申请提交成功！", record);
    }

    private static Result<List<ReserveRecord>> queryMyReservations() {
        if (currentUser == null) {
            return Result.fail("未登录！");
        }
        List<ReserveRecord> list = reserveRecordList.stream()
                .filter(r -> r.getApplicantUsername().equals(currentUser.getUsername()))
                .sorted(Comparator.comparing(ReserveRecord::getApplyTime).reversed())
                .collect(Collectors.toList());
        if (list.isEmpty()) {
            return Result.fail("暂无预约记录");
        }
        return Result.success("查询成功", list);
    }

    private static Result<Void> cancelReserve() {
        System.out.print("请输入要取消的预约记录ID：");
        String recordId = scanner.nextLine().trim();
        Optional<ReserveRecord> opt = reserveRecordList.stream()
                .filter(r -> r.getRecordId().equals(recordId) && r.getApplicantUsername().equals(currentUser.getUsername()))
                .findFirst();
        if (!opt.isPresent()) {
            return Result.fail("未找到您的预约记录！");
        }
        ReserveRecord record = opt.get();
        if (record.getStatus() == ReserveStatus.REJECT || record.getStatus() == ReserveStatus.CANCEL) {
            return Result.fail("该预约状态不允许取消！");
        }

        boolean wasPass = record.getStatus() == ReserveStatus.PASS;
        record.setStatus(ReserveStatus.CANCEL);

        if (wasPass) {
            Optional<CampusResource> resOpt = resourceList.stream()
                    .filter(r -> r.getId().equals(record.getResourceId()))
                    .findFirst();
            if (resOpt.isPresent()) {
                resOpt.get().setStatus(ResourceStatus.AVAILABLE);
                ResourceFileUtil.writeAllResources(resourceList);
            }
        }

        ReserveFileUtil.writeAllRecords(reserveRecordList);
        return Result.success("预约取消成功！");
    }

    private static Result<List<ReserveRecord>> queryAllReservations() {
        if (reserveRecordList.isEmpty()) {
            return Result.fail("暂无预约记录");
        }
        List<ReserveRecord> sorted = reserveRecordList.stream()
                .sorted(Comparator.comparing(ReserveRecord::getApplyTime).reversed())
                .collect(Collectors.toList());
        return Result.success("查询成功", sorted);
    }

    private static void queryReservationsByCondition() {
        System.out.print("请输入资源ID（直接回车表示不限）：");
        String resourceId = scanner.nextLine().trim();
        System.out.print("请输入申请人用户名（直接回车表示不限）：");
        String username = scanner.nextLine().trim();
        System.out.print("请输入状态（PENDING/PASS/REJECT/CANCEL，直接回车表示不限）：");
        String statusStr = scanner.nextLine().trim().toUpperCase();

        ReserveStatus status = null;
        if (!statusStr.isEmpty()) {
            try {
                status = ReserveStatus.valueOf(statusStr);
            } catch (IllegalArgumentException e) {
                System.out.println("状态值非法，已忽略状态条件");
            }
        }

        final ReserveStatus filterStatus = status;
        List<ReserveRecord> result = reserveRecordList.stream()
                .filter(r -> resourceId.isEmpty() || r.getResourceId().equals(resourceId))
                .filter(r -> username.isEmpty() || r.getApplicantUsername().equals(username))
                .filter(r -> filterStatus == null || r.getStatus() == filterStatus)
                .sorted(Comparator.comparing(ReserveRecord::getApplyTime).reversed())
                .collect(Collectors.toList());

        if (result.isEmpty()) {
            System.out.println("未找到符合条件的预约记录");
        } else {
            printReserveList(result);
        }
    }

    private static Result<Void> auditReserve() {
        System.out.print("请输入要审核的预约记录ID：");
        String recordId = scanner.nextLine().trim();
        Optional<ReserveRecord> opt = reserveRecordList.stream()
                .filter(r -> r.getRecordId().equals(recordId))
                .findFirst();
        if (!opt.isPresent()) {
            return Result.fail("未找到该预约记录！");
        }
        ReserveRecord record = opt.get();
        if (record.getStatus() != ReserveStatus.PENDING) {
            return Result.fail("只有待审核状态的预约才能审核！");
        }

        printReserveRecord(record);

        System.out.print("请输入审核结果（1-通过 / 2-驳回）：");
        int decision = readInt();
        if (decision == 1) {
            record.setStatus(ReserveStatus.PASS);
            Optional<CampusResource> resOpt = resourceList.stream()
                    .filter(r -> r.getId().equals(record.getResourceId()))
                    .findFirst();
            if (resOpt.isPresent()) {
                resOpt.get().setStatus(ResourceStatus.OCCUPIED);
                ResourceFileUtil.writeAllResources(resourceList);
            } else {
                return Result.fail("关联资源不存在，无法审核！");
            }
        } else if (decision == 2) {
            record.setStatus(ReserveStatus.REJECT);
        } else {
            return Result.fail("无效选择！");
        }

        ReserveFileUtil.writeAllRecords(reserveRecordList);
        return Result.success("审核完成！");
    }

    // ==================== 工具方法 ====================

    private static int readInt() {
        while (true) {
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.print("输入无效，请输入数字：");
            }
        }
    }

    private static void printResourceList(List<CampusResource> resources) {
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

    private static void printReserveList(List<ReserveRecord> list) {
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

    private static void printReserveRecord(ReserveRecord r) {
        System.out.printf("%-40s %-40s %-15s %-20s %-20s %-20s %-8s %s%n",
                r.getRecordId(), r.getResourceId(), r.getApplicantUsername(),
                r.getApplyTime().toString(), r.getReserveStartTime().toString(),
                r.getReserveEndTime().toString(), r.getStatus().getLabel(), r.getRemark());
    }
}