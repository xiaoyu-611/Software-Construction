package com.example.javaschoolresourcemanagement.view;

import java.util.Scanner;

/**
 * 控制台输入组件（View 层内部工具）
 * <p>
 * 统一封装 Scanner 的读取与提示语打印，避免各视图重复写 try-catch 解析逻辑。
 * 只负责「读一行 / 读一个整数」，不含任何业务判断。
 *
 * @author 12421
 */
public class ConsoleReader {

    private final Scanner scanner;

    public ConsoleReader(Scanner scanner) {
        this.scanner = scanner;
    }

    /** 打印提示语并读取一行（去除首尾空格） */
    public String readLine(String prompt) {
        ConsolePrinter.print(prompt);
        return scanner.nextLine().trim();
    }

    /** 打印提示语并读取一个整数，输入非数字时提示重输 */
    public int readInt(String prompt) {
        ConsolePrinter.print(prompt);
        while (true) {
            String line = scanner.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                ConsolePrinter.print("输入无效，请输入数字：");
            }
        }
    }

    /** 关闭输入流 */
    public void close() {
        scanner.close();
    }
}
