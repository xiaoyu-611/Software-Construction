import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.time.LocalDateTime;

public class SystemMain {
    // 替换原来HashMap，使用List存储User对象
    private static final List<User> userList = new ArrayList<>();
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        userList.addAll(FileUtil.loadUsers());
        while (true) {
            System.out.println("\n====V1.2 校园资源预约系统====");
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

        if (!checkUsernameNotEmpty(username)) {
            System.out.println("账号不能为空！");
            return;
        }

        //遍历集合查找用户
        User findUser = null;
        for (User user : userList) {
            if (user.getUsername().equals(username)) {
                findUser = user;
                break;
            }
        }

        if (findUser == null) {
            System.out.println("用户不存在！");
            return;
        }

        if (findUser.getPassword().equals(password)) {
            System.out.println("====登录成功====");
            if ("admin".equals(findUser.getRole())) {
                System.out.println("欢迎管理员！");
            } else {
                System.out.println("欢迎学生用户！");
            }
            System.out.println(findUser);
        } else {
            System.out.println("密码错误，登录失败");
        }
    }

    /**
     * 注册逻辑：创建User对象存入List，默认角色student
     */
    private static void register() {
        System.out.print("请输入用户名：");
        String username = scanner.nextLine();
        System.out.print("请输入密码：");
        String pwd = scanner.nextLine();

        //账号非空校验
        if (!checkUsernameNotEmpty(username)) {
            System.out.println("账号不能为空！");
            return;
        }
        //密码长度校验
        if (!checkPasswordValid(pwd)) {
            System.out.println("密码长度不能小于6位！");
            return;
        }
        //查重：用户名不能重复
        boolean exist = false;
        for (User user : userList) {
            if (user.getUsername().equals(username)) {
                exist = true;
                break;
            }
        }
        if (exist) {
            System.out.println("该用户名已经存在，注册失败！");
            return;
        }

        //构造User对象，角色默认student，注册时间为当前时间
        User newUser = new User(username, pwd, "student", LocalDateTime.now());
        userList.add(newUser);
        // 持久化到文件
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
