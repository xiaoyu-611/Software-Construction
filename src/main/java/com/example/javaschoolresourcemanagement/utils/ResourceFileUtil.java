package com.example.javaschoolresourcemanagement.utils;

import com.example.javaschoolresourcemanagement.entity.CampusResource;
import com.example.javaschoolresourcemanagement.entity.ResourceStatus;
import com.example.javaschoolresourcemanagement.exception.BusinessException;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 资源文件操作工具类，负责 resource.txt 的读写
 */
public class ResourceFileUtil {
    private static final String FILE_NAME = "resource.txt";

    /**
     * 加载所有资源，文件不存在或格式错误时跳过
     */
    public static List<CampusResource> loadResources() {
        List<CampusResource> list = new ArrayList<>();
        File file = new File(FILE_NAME);
        if (!file.exists()) return list;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                CampusResource r = parseResource(line);
                if (r != null) list.add(r);
            }
        } catch (IOException e) {
            System.err.println("读取资源文件失败：" + e.getMessage());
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