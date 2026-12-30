package com.example.javaschoolresourcemanagement.dao.db;

import com.example.javaschoolresourcemanagement.common.BusinessException;
import com.example.javaschoolresourcemanagement.dao.ResourceDao;
import com.example.javaschoolresourcemanagement.entity.CampusResource;
import com.example.javaschoolresourcemanagement.enums.ResourceStatus;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 校园资源 DAO 的数据库实现（任务 19 加分项，MySQL）
 * <p>
 * saveAll 对应「修改 / 删除后整表同步」这一语义，用事务包住「清空 + 批量写入」，
 * 中途失败会整体回滚，不会出现资源表只写了一半的脏数据。
 *
 * @author 12421
 */
public class DbResourceDao implements ResourceDao {

    private static final DbResourceDao INSTANCE = new DbResourceDao();

    private static final String SQL_SELECT =
            "SELECT id, name, type, status, location, description FROM resources ORDER BY name";
    private static final String SQL_INSERT =
            "INSERT INTO resources(id, name, type, status, location, description) VALUES(?, ?, ?, ?, ?, ?) "
                    + "ON DUPLICATE KEY UPDATE name = VALUES(name), type = VALUES(type), "
                    + "status = VALUES(status), location = VALUES(location), description = VALUES(description)";
    private static final String SQL_DELETE_ALL = "DELETE FROM resources";

    private DbResourceDao() {
    }

    public static ResourceDao getInstance() {
        return INSTANCE;
    }

    @Override
    public List<CampusResource> loadAll() {
        List<CampusResource> resources = new ArrayList<>();
        try (Connection connection = DbUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_SELECT);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                resources.add(new CampusResource(
                        rs.getString("id"),
                        rs.getString("name"),
                        rs.getString("type"),
                        toStatus(rs.getString("status")),
                        rs.getString("location"),
                        rs.getString("description")));
            }
        } catch (SQLException e) {
            throw new BusinessException("读取资源数据失败，" + DbUtil.friendlyMessage(e));
        }
        return resources;
    }

    @Override
    public void append(CampusResource resource) {
        try (Connection connection = DbUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_INSERT)) {
            fill(statement, resource);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new BusinessException("保存资源数据失败，" + DbUtil.friendlyMessage(e));
        }
    }

    @Override
    public void saveAll(List<CampusResource> resources) {
        try (Connection connection = DbUtil.getConnection()) {
            connection.setAutoCommit(false);
            try (PreparedStatement delete = connection.prepareStatement(SQL_DELETE_ALL);
                 PreparedStatement insert = connection.prepareStatement(SQL_INSERT)) {
                delete.executeUpdate();
                for (CampusResource resource : resources) {
                    fill(insert, resource);
                    insert.addBatch();
                }
                insert.executeBatch();
                connection.commit();
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new BusinessException("同步资源数据失败，" + DbUtil.friendlyMessage(e));
        }
    }

    private static void fill(PreparedStatement statement, CampusResource resource) throws SQLException {
        statement.setString(1, resource.getId());
        statement.setString(2, resource.getName());
        statement.setString(3, resource.getType());
        statement.setString(4, resource.getStatus() == null ? null : resource.getStatus().name());
        statement.setString(5, resource.getLocation());
        statement.setString(6, resource.getDescription());
    }

    private static ResourceStatus toStatus(String raw) {
        try {
            return raw == null ? ResourceStatus.AVAILABLE : ResourceStatus.valueOf(raw);
        } catch (IllegalArgumentException e) {
            return ResourceStatus.AVAILABLE;
        }
    }
}
