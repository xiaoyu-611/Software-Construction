package com.example.javaschoolresourcemanagement.dao;

import com.example.javaschoolresourcemanagement.entity.CampusResource;
import com.example.javaschoolresourcemanagement.utils.ResourceFileUtil;

import java.util.List;

public class ResourceDaoFileImpl implements ResourceDao {
    @Override
    public List<CampusResource> loadAll() {
        return ResourceFileUtil.loadResources();
    }

    @Override
    public void append(CampusResource resource) {
        ResourceFileUtil.appendResource(resource);
    }

    @Override
    public void saveAll(List<CampusResource> resources) {
        ResourceFileUtil.writeAllResources(resources);
    }
}