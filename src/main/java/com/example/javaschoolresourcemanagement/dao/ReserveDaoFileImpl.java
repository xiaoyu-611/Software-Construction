package com.example.javaschoolresourcemanagement.dao;

import com.example.javaschoolresourcemanagement.entity.ReserveRecord;
import com.example.javaschoolresourcemanagement.utils.ReserveFileUtil;

import java.util.List;

public class ReserveDaoFileImpl implements ReserveDao {
    @Override
    public List<ReserveRecord> loadAll() {
        return ReserveFileUtil.loadReserveRecords();
    }

    @Override
    public void append(ReserveRecord record) {
        ReserveFileUtil.appendRecord(record);
    }

    @Override
    public void saveAll(List<ReserveRecord> records) {
        ReserveFileUtil.writeAllRecords(records);
    }
}