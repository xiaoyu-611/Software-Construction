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
 *
 * @author 12421
 */
public class ReserveFileUtil {
    private static final String FILE_NAME = "reserve.txt";
    private static final int MIN_FIELD_COUNT = 8;

    /** 字段分隔符 */
    private static final String FIELD_SEPARATOR = "|";

    /** 按字段分隔符切分的正则（竖线在正则里是元字符，必须转义） */
    private static final String FIELD_SEPARATOR_REGEX = "\\|";

    /** 全角竖线：写盘时把文本里的半角竖线替换成它，避免破坏行结构 */
    private static final String FULLWIDTH_PIPE = "｜";

    /** 空串常量，语义是"该字段没有值" */
    private static final String EMPTY_TEXT = "";

    /**
     * 字段下标：与 formatRecord 的输出顺序严格一一对应，
     * 解析时用名字而不是裸数字，字段顺序调整只需改这一处。
     */
    private static final int IDX_RECORD_ID = 0;
    private static final int IDX_RESOURCE_ID = 1;
    private static final int IDX_APPLICANT = 2;
    private static final int IDX_APPLY_TIME = 3;
    private static final int IDX_START_TIME = 4;
    private static final int IDX_END_TIME = 5;
    private static final int IDX_STATUS = 6;
    private static final int IDX_REMARK = 7;
    private static final int IDX_REJECT_REASON = 8;
    private static final int IDX_AUDIT_TIME = 9;

    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");

    public static List<ReserveRecord> loadReserveRecords() {
        List<ReserveRecord> list = new ArrayList<>();
        File file = new File(FILE_NAME);
        if (!file.exists() || file.length() == 0) {
            return list;
        }

        int invalidLines = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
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
        return String.join(FIELD_SEPARATOR,
                r.getRecordId(), r.getResourceId(), r.getApplicantUsername(),
                r.getApplyTime().toString(), r.getReserveStartTime().toString(),
                r.getReserveEndTime().toString(), r.getStatus().name(),
                safeText(r.getRemark()), safeText(r.getRejectReason()),
                r.getAuditTime() == null ? EMPTY_TEXT : r.getAuditTime().toString());
    }

    /** 清理分隔符与换行，避免文本字段破坏行结构 */
    private static String safeText(String text) {
        if (text == null) {
            return EMPTY_TEXT;
        }
        return text.replace(FIELD_SEPARATOR, FULLWIDTH_PIPE).replace("\r", " ").replace("\n", " ");
    }

    private static ReserveRecord parseRecord(String line) {
        // -1 保留末尾空字段（驳回原因、审核时间可能为空）
        String[] parts = line.split(FIELD_SEPARATOR_REGEX, -1);
        if (parts.length < MIN_FIELD_COUNT) {
            return null;
        }
        try {
            ReserveStatus status = ReserveStatus.valueOf(parts[IDX_STATUS]);
            String rejectReason = parts.length > IDX_REJECT_REASON ? parts[IDX_REJECT_REASON] : EMPTY_TEXT;
            LocalDateTime auditTime = null;
            if (parts.length > IDX_AUDIT_TIME && !parts[IDX_AUDIT_TIME].trim().isEmpty()) {
                auditTime = LocalDateTime.parse(parts[IDX_AUDIT_TIME].trim());
            }
            return new ReserveRecord(parts[IDX_RECORD_ID], parts[IDX_RESOURCE_ID], parts[IDX_APPLICANT],
                    LocalDateTime.parse(parts[IDX_APPLY_TIME]), LocalDateTime.parse(parts[IDX_START_TIME]),
                    LocalDateTime.parse(parts[IDX_END_TIME]), status, parts[IDX_REMARK], rejectReason, auditTime);
        } catch (Exception e) {
            return null;
        }
    }
}
