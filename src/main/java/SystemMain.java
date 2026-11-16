import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.time.LocalDateTime;

public class SystemMain {
    // 替换原来HashMap，使用List存储User对象
    private static final List<User> userList = new ArrayList<>();
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        // 加载用户数据（任务4遗留）
        userList.addAll(FileUtil.loadUsers());

        while (true) {
            System.out.println("\n====V1.4 校园资源预约系统====");
            System.out.println("1.登录");
            System.out.println("2.注册");
            System.out.println("0.退出程序");
            System.out.print("请选择操作：");

            int op;
            try {
                op = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("输入数字非法！");
                continue;
            }

            try {
                switch (op) {
                    case 1:
                        login();
                        break;
                    case 2:
                        register();
                        break;
                    case 0:
                        System.out.println("程序退出");
                        scanner.close();
                        return;
                    default:
                        System.out.println("选项不存在，请重新输入");
                }
            } catch (BusinessException e) {
                // 统一输出业务提示信息，屏蔽堆栈
                System.out.println("操作失败：" + e.getMessage());
            } catch (Exception e) {
                // 其他非业务异常（如文件读写错误）也做友好处理，不打印堆栈
                System.out.println("系统出现未知错误，请稍后重试");
                // 若需要可记录日志（后续任务会做），此处简单处理
            }
        }
    }

    /**
     * 登录逻辑：遍历List<User>查找用户
     */
    private static void login() {
        System.out.print("请输入账号：");
        String username = scanner.nextLine();
        System.out.print("请输入密码：");
        String password = scanner.nextLine();

        // 参数校验，为空直接抛异常
        if (username == null || username.trim().isEmpty()) {
            throw new EmptyParameterException("账号不能为空！");
        }
        if (password == null || password.isEmpty()) {
            throw new EmptyParameterException("密码不能为空！");
        }

        // 查找用户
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

        // 登录成功
        System.out.println("====登录成功====");
        if ("admin".equals(findUser.getRole())) {
            System.out.println("欢迎管理员！");
        } else {
            System.out.println("欢迎学生用户！");
        }
        System.out.println(findUser);
    }

    /**
     * 注册逻辑：创建User对象存入List，默认角色student
     */
    private static void register() {
        System.out.print("请输入用户名：");
        String username = scanner.nextLine();
        System.out.print("请输入密码：");
        String pwd = scanner.nextLine();

        // 非空校验，抛异常
        if (username == null || username.trim().isEmpty()) {
            throw new EmptyParameterException("账号不能为空！");
        }
        if (pwd == null || pwd.isEmpty()) {
            throw new EmptyParameterException("密码不能为空！");
        }

        // 密码长度校验，也属于参数错误，使用 EmptyParameterException 或新建 PasswordInvalidException
        if (pwd.length() < 6) {
            throw new PasswordInvalidException("密码长度不能小于6位！");
        }

        // 查重
        boolean exist = false;
        for (User user : userList) {
            if (user.getUsername().equals(username)) {
                exist = true;
                break;
            }
        }
        if (exist) {
            throw new UserAlreadyExistsException("该用户名已经存在！");
        }

        // 构造用户
        User newUser = new User(username, pwd, "student", LocalDateTime.now());
        userList.add(newUser);

        // 持久化（任务4）
        FileUtil.appendUser(newUser);

        System.out.println("注册成功！");
        System.out.println(newUser);
    }

    /**
     * 账号非空校验
     */
    private static boolean checkUsernameNotEmpty(String username) {
        return username != null && !username.trim().isEmpty();
    }

    /**
     * 密码合法性校验：长度≥6
     */
    private static boolean checkPasswordValid(String password) {
        return password != null && password.length() >= 6;
    }
}
