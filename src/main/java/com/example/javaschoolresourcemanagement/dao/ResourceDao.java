package com.example.javaschoolresourcemanagement.dao;

import com.example.javaschoolresourcemanagement.entity.CampusResource;
import java.util.List;

public interface ResourceDao {
    List<CampusResource> loadAll();
    void append(CampusResource resource);
    void saveAll(List<CampusResource> resources);
}