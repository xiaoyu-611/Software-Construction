package com.example.javaschoolresourcemanagement.utils;

import com.example.javaschoolresourcemanagement.common.BusinessException;
import com.example.javaschoolresourcemanagement.entity.ReserveRecord;
import com.example.javaschoolresourcemanagement.enums.ReserveStatus;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * 预约记录文件持久化工具
 * 存储格式（共 10 个字段，以 | 分隔）：
 * recordId|resourceId|applicantUsername|applyTime|reserveStartTime|reserveEndTime|status|remark|rejectReason|auditTime
 * 兼容任务 9 的历史 8 字段数据（缺失的驳回原因按空串、审核时间按 null 处理）。
 * <p>
 * 任务 19 容错加固：空文件按空数据启动；脏行跳过并备份原文件后重写有效数据。
 */
public class ReserveFileUtil {
    private static final String FILE_NAME = "reserve.txt";
    private static final int MIN_FIELD_COUNT = 8;

    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");

    public static List<ReserveRecord> loadReserveRecords() {
        List<ReserveRecord> list = new ArrayList<>();
        File file = new File(FILE_NAME);
        if (!file.exists() || file.length() == 0) return list;

        int invalidLines = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                ReserveRecord r = parseRecord(line);
                if (r != null) {
                    list.add(r);
                } else {
                    invalidLines++;
                }
            }
        } catch (IOException e) {
            System.err.println("[文件容错] 读取预约记录文件失败：" + e.getMessage() + "，本次按空数据启动。");
            return list;
        }

        if (invalidLines > 0) {
            repairFile(file, list, invalidLines);
        }
        return list;
    }

    public static void appendRecord(ReserveRecord record) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_NAME, true))) {
            writer.write(formatRecord(record));
            writer.newLine();
        } catch (IOException e) {
            throw new BusinessException("预约记录保存失败", e);
        }
    }

    public static void writeAllRecords(List<ReserveRecord> records) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_NAME))) {
            for (ReserveRecord r : records) {
                writer.write(formatRecord(r));
                writer.newLine();
            }
        } catch (IOException e) {
            throw new BusinessException("预约记录保存失败", e);
        }
    }

    /**
     * 备份脏文件并用有效数据覆盖重写
     */
    private static void repairFile(File file, List<ReserveRecord> valid, int invalidLines) {
        File backup = new File(file.getName() + ".corrupt-" + STAMP.format(LocalDateTime.now()) + ".bak");
        try {
            Files.copy(file.toPath(), backup.toPath(), StandardCopyOption.REPLACE_EXISTING);
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
                for (ReserveRecord r : valid) {
                    writer.write(formatRecord(r));
                    writer.newLine();
                }
            }
            System.err.println("[文件容错] " + file.getName() + " 中有 " + invalidLines
                    + " 行无法解析，已备份为 " + backup.getName() + "，并保留 " + valid.size() + " 条有效数据。");
        } catch (IOException e) {
            System.err.println("[文件容错] " + file.getName() + " 自动修复失败：" + e.getMessage());
        }
    }

    private static String formatRecord(ReserveRecord r) {
        return r.getRecordId() + "|" + r.getResourceId() + "|" + r.getApplicantUsername() + "|"
                + r.getApplyTime().toString() + "|" + r.getReserveStartTime().toString() + "|"
                + r.getReserveEndTime().toString() + "|" + r.getStatus().name() + "|"
                + safeText(r.getRemark()) + "|" + safeText(r.getRejectReason()) + "|"
                + (r.getAuditTime() == null ? "" : r.getAuditTime().toString());
    }

    /** 清理分隔符与换行，避免文本字段破坏行结构 */
    private static String safeText(String text) {
        if (text == null) return "";
        return text.replace("|", "｜").replace("\r", " ").replace("\n", " ");
    }

    private static ReserveRecord parseRecord(String line) {
        // -1 保留末尾空字段（驳回原因、审核时间可能为空）
        String[] parts = line.split("\\|", -1);
        if (parts.length < MIN_FIELD_COUNT) return null;
        try {
            ReserveStatus status = ReserveStatus.valueOf(parts[6]);
            String rejectReason = parts.length > 8 ? parts[8] : "";
            LocalDateTime auditTime = null;
            if (parts.length > 9 && !parts[9].trim().isEmpty()) {
                auditTime = LocalDateTime.parse(parts[9].trim());
            }
            return new ReserveRecord(parts[0], parts[1], parts[2],
                    LocalDateTime.parse(parts[3]), LocalDateTime.parse(parts[4]),
                    LocalDateTime.parse(parts[5]), status, parts[7], rejectReason, auditTime);
        } catch (Exception e) {
            return null;
        }
    }
}
