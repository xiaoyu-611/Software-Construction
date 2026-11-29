package com.example.javaschoolresourcemanagement.dao;

import com.example.javaschoolresourcemanagement.entity.ReserveRecord;
import java.util.List;

public interface ReserveDao {
    List<ReserveRecord> loadAll();
    void append(ReserveRecord record);
    void saveAll(List<ReserveRecord> records);
}