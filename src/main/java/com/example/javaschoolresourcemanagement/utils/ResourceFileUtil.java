package com.example.javaschoolresourcemanagement.utils;

import com.example.javaschoolresourcemanagement.common.BusinessException;
import com.example.javaschoolresourcemanagement.entity.CampusResource;
import com.example.javaschoolresourcemanagement.enums.ResourceStatus;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * 资源文件操作工具类，负责 resource.txt 的读写
 * <p>
 * 任务 19 容错加固：空文件按空数据启动；脏行跳过并备份原文件后重写有效数据；
 * 读取异常只提示不崩溃。
 */
public class ResourceFileUtil {
    private static final String FILE_NAME = "resource.txt";

    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");

    /**
     * 加载所有资源，文件不存在或格式错误时跳过
     */
    public static List<CampusResource> loadResources() {
        List<CampusResource> list = new ArrayList<>();
        File file = new File(FILE_NAME);
        if (!file.exists() || file.length() == 0) return list;

        int invalidLines = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                CampusResource r = parseResource(line);
                if (r != null) {
                    list.add(r);
                } else {
                    invalidLines++;
                }
            }
        } catch (IOException e) {
            System.err.println("[文件容错] 读取资源文件失败：" + e.getMessage() + "，本次按空数据启动。");
            return list;
        }

        if (invalidLines > 0) {
            repairFile(file, list, invalidLines);
        }
        return list;
    }

    /**
     * 追加写入单个资源（用于新增）
     */
    public static void appendResource(CampusResource resource) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_NAME, true))) {
            writer.write(formatResource(resource));
            writer.newLine();
        } catch (IOException e) {
            throw new BusinessException("资源数据保存失败", e);
        }
    }

    /**
     * 覆盖写入整个资源列表（用于修改、删除后同步）
     */
    public static void writeAllResources(List<CampusResource> resources) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_NAME))) {
            for (CampusResource r : resources) {
                writer.write(formatResource(r));
                writer.newLine();
            }
        } catch (IOException e) {
            throw new BusinessException("资源数据保存失败", e);
        }
    }

    /**
     * 备份脏文件并用有效数据覆盖重写
     */
    private static void repairFile(File file, List<CampusResource> valid, int invalidLines) {
        File backup = new File(file.getName() + ".corrupt-" + STAMP.format(LocalDateTime.now()) + ".bak");
        try {
            Files.copy(file.toPath(), backup.toPath(), StandardCopyOption.REPLACE_EXISTING);
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
                for (CampusResource r : valid) {
                    writer.write(formatResource(r));
                    writer.newLine();
                }
            }
            System.err.println("[文件容错] " + file.getName() + " 中有 " + invalidLines
                    + " 行无法解析，已备份为 " + backup.getName() + "，并保留 " + valid.size() + " 条有效数据。");
        } catch (IOException e) {
            System.err.println("[文件容错] " + file.getName() + " 自动修复失败：" + e.getMessage());
        }
    }

    // 将资源对象格式化为一行文本：id|name|type|status|location|description
    private static String formatResource(CampusResource r) {
        return r.getId() + "|" + r.getName() + "|" + r.getType() + "|"
                + r.getStatus().name() + "|" + r.getLocation() + "|" + r.getDescription();
    }

    // 解析一行文本为资源对象，格式错误返回null
    private static CampusResource parseResource(String line) {
        String[] parts = line.split("\\|");
        if (parts.length != 6) return null;
        try {
            ResourceStatus status = ResourceStatus.valueOf(parts[3]);
            return new CampusResource(parts[0], parts[1], parts[2], status, parts[4], parts[5]);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
