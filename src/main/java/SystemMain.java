import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.UUID;

public class SystemMain {
    private static final List<User> userList = new ArrayList<>();
    private static final List<CampusResource> resourceList = new ArrayList<>();
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        // 启动时加载持久化数据
        userList.addAll(FileUtil.loadUsers());
        resourceList.addAll(ResourceFileUtil.loadResources());

        while (true) {
            System.out.println("\n===== 校园资源预约系统 V2.0 =====");
            System.out.println("1. 登录");
            System.out.println("2. 注册");
            System.out.println("0. 退出程序");
            System.out.print("请选择操作：");

            int op;
            try {
                op = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("输入数字非法，请重新输入！");
                continue;
            }

            try {
                switch (op) {
                    case 1:
                        User loggedUser = doLogin();
                        if (loggedUser != null) {
                            showRoleMenu(loggedUser);
                        }
                        break;
                    case 2:
                        doRegister();
                        break;
                    case 0:
                        System.out.println("程序退出，感谢使用！");
                        scanner.close();
                        return;
                    default:
                        System.out.println("选项不存在，请重新输入！");
                }
            } catch (BusinessException e) {
                System.out.println("操作失败：" + e.getMessage());
            } catch (Exception e) {
                System.out.println("系统出现未知错误，请稍后重试");
                e.printStackTrace(); // 开发阶段保留堆栈，后续可去除
            }
        }
    }

    // ==================== 用户模块 ====================

    private static User doLogin() {
        System.out.print("请输入账号：");
        String username = scanner.nextLine().trim();
        System.out.print("请输入密码：");
        String password = scanner.nextLine();

        if (username.isEmpty()) {
            throw new EmptyParameterException("账号不能为空！");
        }
        if (password.isEmpty()) {
            throw new EmptyParameterException("密码不能为空！");
        }

        User findUser = null;
        for (User user : userList) {
            if (user.getUsername().equals(username)) {
                findUser = user;
                break;
            }
        }
        if (findUser == null) {
            throw new UserNotFoundException("用户不存在！");
        }
        if (!findUser.getPassword().equals(password)) {
            throw new PasswordErrorException("密码错误！");
        }

        System.out.println("登录成功！");
        if ("admin".equals(findUser.getRole())) {
            System.out.println("欢迎管理员：" + findUser.getUsername());
        } else {
            System.out.println("欢迎学生：" + findUser.getUsername());
        }
        return findUser;
    }

    private static void doRegister() {
        System.out.print("请输入用户名：");
        String username = scanner.nextLine().trim();
        System.out.print("请输入密码：");
        String password = scanner.nextLine();

        if (username.isEmpty()) {
            throw new EmptyParameterException("账号不能为空！");
        }
        if (password.length() < 6) {
            throw new PasswordInvalidException("密码长度不能小于6位！");
        }

        for (User user : userList) {
            if (user.getUsername().equals(username)) {
                throw new UserAlreadyExistsException("该用户名已存在！");
            }
        }

        User newUser = new User(username, password, "student", LocalDateTime.now());
        userList.add(newUser);
        FileUtil.appendUser(newUser);

        System.out.println("注册成功！");
        System.out.println(newUser);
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
            System.out.println("0. 返回主菜单");
            System.out.print("请选择操作：");

            int op = readInt();
            if (op == 0) return;

            try {
                switch (op) {
                    case 1:
                        addResource();
                        break;
                    case 2:
                        listAllResources();
                        break;
                    case 3:
                        updateResource();
                        break;
                    case 4:
                        deleteResource();
                        break;
                    default:
                        System.out.println("无效选项，请重新选择！");
                }
            } catch (BusinessException e) {
                System.out.println("操作失败：" + e.getMessage());
            }
        }
    }

    private static void studentMenu() {
        System.out.println("\n===== 学生资源查看 =====");
        listAvailableResources();
        // 学生菜单暂无循环，展示后可预约资源即可返回主菜单
    }

    // ==================== 资源业务方法（任务6） ====================

    private static void addResource() {
        System.out.print("资源名称：");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) {
            throw new EmptyParameterException("资源名称不能为空！");
        }

        System.out.print("资源类型（教室/实验室/设备/场地）：");
        String type = scanner.nextLine().trim();
        System.out.print("位置描述：");
        String location = scanner.nextLine().trim();
        System.out.print("简要描述：");
        String description = scanner.nextLine().trim();

        // 生成唯一ID（使用UUID保证全局唯一，任务书不限制ID格式）
        String id = "R-" + UUID.randomUUID().toString();

        CampusResource resource = new CampusResource(id, name, type, ResourceStatus.AVAILABLE, location, description);
        resourceList.add(resource);
        ResourceFileUtil.appendResource(resource);

        System.out.println("资源新增成功！ID：" + id);
    }

    private static void listAllResources() {
        if (resourceList.isEmpty()) {
            System.out.println("当前没有任何资源。");
            return;
        }

        System.out.println("资源列表：");
        System.out.printf("%-40s %-15s %-8s %-8s %-15s %s%n",
                "ID", "名称", "类型", "状态", "位置", "描述");
        System.out.println("----------------------------------------------------------------------------------------------------");
        for (CampusResource r : resourceList) {
            System.out.printf("%-40s %-15s %-8s %-8s %-15s %s%n",
                    r.getId(), r.getName(), r.getType(), r.getStatus().getLabel(),
                    r.getLocation(), r.getDescription());
        }
    }

    private static void listAvailableResources() {
        List<CampusResource> avail = new ArrayList<>();
        for (CampusResource r : resourceList) {
            if (r.getStatus() == ResourceStatus.AVAILABLE) {
                avail.add(r);
            }
        }

        if (avail.isEmpty()) {
            System.out.println("暂无可预约资源。");
            return;
        }

        System.out.println("可预约资源列表：");
        System.out.printf("%-40s %-15s %-8s %-8s %-15s %s%n",
                "ID", "名称", "类型", "状态", "位置", "描述");
        System.out.println("----------------------------------------------------------------------------------------------------");
        for (CampusResource r : avail) {
            System.out.printf("%-40s %-15s %-8s %-8s %-15s %s%n",
                    r.getId(), r.getName(), r.getType(), r.getStatus().getLabel(),
                    r.getLocation(), r.getDescription());
        }
    }

    private static void updateResource() {
        System.out.print("请输入要修改的资源ID：");
        String id = scanner.nextLine().trim();
        CampusResource res = findResourceById(id);
        if (res == null) {
            throw new BusinessException("未找到该ID对应的资源！");
        }

        System.out.print("新名称（直接回车表示不修改）：");
        String name = scanner.nextLine().trim();
        if (!name.isEmpty()) {
            res.setName(name);
        }

        System.out.print("新类型（直接回车表示不修改）：");
        String type = scanner.nextLine().trim();
        if (!type.isEmpty()) {
            res.setType(type);
        }

        System.out.print("新位置（直接回车表示不修改）：");
        String location = scanner.nextLine().trim();
        if (!location.isEmpty()) {
            res.setLocation(location);
        }

        System.out.print("新描述（直接回车表示不修改）：");
        String desc = scanner.nextLine().trim();
        if (!desc.isEmpty()) {
            res.setDescription(desc);
        }

        System.out.print("新状态（AVAILABLE/OCCUPIED/DISABLED，直接回车表示不修改）：");
        String statusStr = scanner.nextLine().trim().toUpperCase();
        if (!statusStr.isEmpty()) {
            try {
                ResourceStatus newStatus = ResourceStatus.valueOf(statusStr);
                res.setStatus(newStatus);
            } catch (IllegalArgumentException e) {
                throw new BusinessException("状态值非法，只能是AVAILABLE、OCCUPIED或DISABLED！");
            }
        }

        // 修改后覆盖写回文件
        ResourceFileUtil.writeAllResources(resourceList);
        System.out.println("资源修改成功！");
    }

    private static void deleteResource() {
        System.out.print("请输入要删除的资源ID：");
        String id = scanner.nextLine().trim();
        CampusResource res = findResourceById(id);
        if (res == null) {
            throw new BusinessException("未找到该ID对应的资源！");
        }

        // 任务9将增加预约记录检查，存在通过的预约时禁止删除
        resourceList.remove(res);
        ResourceFileUtil.writeAllResources(resourceList);
        System.out.println("资源删除成功！");
    }

    private static CampusResource findResourceById(String id) {
        for (CampusResource r : resourceList) {
            if (r.getId().equals(id)) {
                return r;
            }
        }
        return null;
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
}