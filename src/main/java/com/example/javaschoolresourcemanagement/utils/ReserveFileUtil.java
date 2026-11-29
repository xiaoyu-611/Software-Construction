package com.example.javaschoolresourcemanagement.utils;

import com.example.javaschoolresourcemanagement.entity.ReserveRecord;
import com.example.javaschoolresourcemanagement.entity.ReserveStatus;
import com.example.javaschoolresourcemanagement.exception.BusinessException;

import java.io.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ReserveFileUtil {
    private static final String FILE_NAME = "reserve.txt";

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
                + r.getReserveEndTime().toString() + "|" + r.getStatus().name() + "|" + r.getRemark();
    }

    private static ReserveRecord parseRecord(String line) {
        String[] parts = line.split("\\|");
        if (parts.length != 8) return null;
        try {
            ReserveStatus status = ReserveStatus.valueOf(parts[6]);
            return new ReserveRecord(parts[0], parts[1], parts[2],
                    LocalDateTime.parse(parts[3]), LocalDateTime.parse(parts[4]),
                    LocalDateTime.parse(parts[5]), status, parts[7]);
        } catch (Exception e) {
            return null;
        }
    }
}