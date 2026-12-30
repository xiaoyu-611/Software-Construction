package com.example.javaschoolresourcemanagement.entity;

import com.example.javaschoolresourcemanagement.enums.ResourceStatus;

/**
 * 校园资源实体类，仅承载数据，无业务逻辑
 * <p>
 * 纯数据载体：getter/setter 按 JavaBean 规范全量保留（供反射工具、JSP EL 使用），
 * 主流程未必逐个调用，因此整体抑制“未使用”提示。
 *
 * @author 12421
 */
@SuppressWarnings("unused")
public class CampusResource {

    /** 资源唯一编号 */
    private String id;

    /** 资源名称 */
    private String name;

    /** 资源类型（教室/实验室/设备/场地） */
    private String type;

    /** 资源状态 */
    private ResourceStatus status;

    /** 位置描述 */
    private String location;

    /** 简要描述 */
    private String description;

    /** 无参构造，供 DAO 反射/框架创建空对象 */
    public CampusResource() {
    }

    /**
     * 全参构造。
     *
     * @param id          资源唯一编号
     * @param name        资源名称
     * @param type        资源类型
     * @param status      资源状态
     * @param location    位置描述
     * @param description 简要描述
     */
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
        return getClass().getSimpleName() + "{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", type='" + type + '\'' +
                ", status=" + status +
                ", location='" + location + '\'' +
                ", description='" + description + '\'' +
                '}';
    }
}