package com.example.javaschoolresourcemanagement.service;

import com.example.javaschoolresourcemanagement.entity.CampusResource;
import com.example.javaschoolresourcemanagement.entity.Result;
import com.example.javaschoolresourcemanagement.entity.User;

import java.util.List;

public interface ResourceService {
    Result<CampusResource> addResource(String name, String type, String location,
                                       String description, User currentUser);
    Result<List<CampusResource>> findAll(User currentUser);
    Result<List<CampusResource>> findAvailable();
    Result<CampusResource> findById(String id);
    Result<Void> updateResource(String id, String name, String type, String location,
                                String description, String statusStr, User currentUser);
    Result<Void> deleteResource(String id, User currentUser);
    Result<List<CampusResource>> searchByName(String keyword);
}