package com.example.javaschoolresourcemanagement.entity;

import com.example.javaschoolresourcemanagement.enums.ResourceStatus;

/**
 * 校园资源实体类，仅承载数据，无业务逻辑
 */
public class CampusResource {
    private String id;
    // 资源唯一编号
    private String name;
    // 资源名称
    private String type;
    // 资源类型（教室/实验室/设备/场地）
    private ResourceStatus status;
    // 资源状态
    private String location;
    // 位置描述
    private String description;
    // 简要描述

    public CampusResource() {
    }

    public CampusResource(String id, String name, String type,
                          ResourceStatus status, String location, String description) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.status = status;
        this.location = location;
        this.description = description;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public ResourceStatus getStatus() { return status; }
    public void setStatus(ResourceStatus status) { this.status = status; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    @Override
    public String toString() {
        return "entity.CampusResource{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", type='" + type + '\'' +
                ", status=" + status +
                ", location='" + location + '\'' +
                ", description='" + description + '\'' +
                '}';
    }
}