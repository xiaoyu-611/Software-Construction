package com.example.javaschoolresourcemanagement.service;

import com.example.javaschoolresourcemanagement.entity.ReserveRecord;
import com.example.javaschoolresourcemanagement.entity.Result;
import com.example.javaschoolresourcemanagement.entity.User;

import java.time.LocalDateTime;
import java.util.List;

public interface ReserveService {
    Result<ReserveRecord> submitReserve(String resourceId, LocalDateTime start, LocalDateTime end,
                                        String remark, User currentUser);
    Result<List<ReserveRecord>> queryMyReservations(User currentUser);
    Result<Void> cancelReserve(String recordId, User currentUser);
    Result<List<ReserveRecord>> queryAllReservations();
    Result<List<ReserveRecord>> queryReservationsByCondition(String resourceId, String username, String statusStr);
    Result<Void> auditReserve(String recordId, int decision);
}