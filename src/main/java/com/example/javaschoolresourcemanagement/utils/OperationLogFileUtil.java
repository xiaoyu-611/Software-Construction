package com.example.javaschoolresourcemanagement.utils;

import com.example.javaschoolresourcemanagement.common.BusinessException;
import com.example.javaschoolresourcemanagement.entity.OperationLogRecord;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 操作日志文件持久化工具（任务 15）
 * 存储格式（共 8 个字段，以 | 分隔）：
 * logId|username|operateTime|methodFullName|operationDesc|params|resultInfo|exceptionMsg
 * 所有 IO 使用 try-with-resources 自动关流；文本字段中的 | 与换行会被替换，避免破坏行结构。
 *
 * @author 12421
 */
public class OperationLogFileUtil {

    private static final String FILE_NAME = "operation_log.txt";
    private static final int FIELD_COUNT = 8;

    /** 读取全部历史日志；文件不存在返回空集合 */
    public static List<OperationLogRecord> loadLogs() {
        List<OperationLogRecord> list = new ArrayList<>();
        File file = new File(FILE_NAME);
        if (!file.exists()) {
            return list;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                OperationLogRecord record = parseLog(line);
                if (record != null) {
                    list.add(record);
                }
            }
        } catch (IOException e) {
            System.err.println("读取操作日志文件失败：" + e.getMessage());
        }
        return list;
    }

    /**
     * 追加一条日志到文件末尾。
     * <p>
     * 任务 17：加 synchronized 防止多个写线程并发打开同一文件造成行互相覆盖 / 错行。
     */
    public static synchronized void appendLog(OperationLogRecord record) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_NAME, true))) {
            writer.write(formatLog(record));
            writer.newLine();
        } catch (IOException e) {
            throw new BusinessException("操作日志保存失败", e);
        }
    }

    private static String formatLog(OperationLogRecord r) {
        return safeText(r.getLogId()) + "|" + safeText(r.getUsername()) + "|"
                + (r.getOperateTime() == null ? "" : r.getOperateTime().toString()) + "|"
                + safeText(r.getMethodFullName()) + "|" + safeText(r.getOperationDesc()) + "|"
                + safeText(r.getParams()) + "|" + safeText(r.getResultInfo()) + "|"
                + safeText(r.getExceptionMsg());
    }

    /** 清理分隔符与换行，避免文本字段破坏行结构 */
    private static String safeText(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("|", "｜").replace("\r", " ").replace("\n", " ");
    }

    private static OperationLogRecord parseLog(String line) {
        // -1 保留末尾空字段（exceptionMsg 多数为空串）
        String[] parts = line.split("\\|", -1);
        if (parts.length < FIELD_COUNT) {
            return null;
        }
        try {
            LocalDateTime time = parts[2].trim().isEmpty() ? null : LocalDateTime.parse(parts[2].trim());
            return new OperationLogRecord(parts[0], parts[1], time, parts[3], parts[4],
                    parts[5], parts[6], parts[7]);
        } catch (Exception e) {
            return null;
        }
    }
}
