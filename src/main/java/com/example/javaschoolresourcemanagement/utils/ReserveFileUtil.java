package com.example.javaschoolresourcemanagement.utils;

import com.example.javaschoolresourcemanagement.entity.ReserveRecord;
import com.example.javaschoolresourcemanagement.entity.ReserveStatus;
import com.example.javaschoolresourcemanagement.exception.BusinessException;

import java.io.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 预约记录文件持久化工具
 * 存储格式（共 10 个字段，以 | 分隔）：
 * recordId|resourceId|applicantUsername|applyTime|reserveStartTime|reserveEndTime|status|remark|rejectReason|auditTime
 * 兼容任务 9 的历史 8 字段数据（缺失的驳回原因按空串、审核时间按 null 处理）。
 */
public class ReserveFileUtil {
    private static final String FILE_NAME = "reserve.txt";
    private static final int MIN_FIELD_COUNT = 8;

    public static List<ReserveRecord> loadReserveRecords() {
        List<ReserveRecord> list = new ArrayList<>();
        File file = new File(FILE_NAME);
        if (!file.exists()) return list;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                ReserveRecord r = parseRecord(line);
                if (r != null) list.add(r);
            }
        } catch (IOException e) {
            System.err.println("读取预约记录文件失败：" + e.getMessage());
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
            ReserveRecord record = new ReserveRecord(parts[0], parts[1], parts[2],
                    LocalDateTime.parse(parts[3]), LocalDateTime.parse(parts[4]),
                    LocalDateTime.parse(parts[5]), status, parts[7], rejectReason, auditTime);
            return record;
        } catch (Exception e) {
            return null;
        }
    }
}
