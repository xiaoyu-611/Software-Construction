package com.example.javaschoolresourcemanagement.dao.db;

import com.example.javaschoolresourcemanagement.common.BusinessException;
import com.example.javaschoolresourcemanagement.dao.UserDao;
import com.example.javaschoolresourcemanagement.entity.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * 用户 DAO 的数据库实现（任务 19 加分项，MySQL）
 * <p>
 * 与文件实现完全等价：一样实现 {@link UserDao}，Service 感知不到存储介质的变化。
 * 所有 SQL 异常统一转成 {@link BusinessException}，由 Controller 转成友好的 Result.fail。
 *
 * @author 12421
 */
public class DbUserDao implements UserDao {

    private static final DbUserDao INSTANCE = new DbUserDao();

    private static final String SQL_SELECT =
            "SELECT username, password, role, register_time FROM users ORDER BY register_time";
    private static final String SQL_INSERT =
            "INSERT INTO users(username, password, role, register_time) VALUES(?, ?, ?, ?) "
                    + "ON DUPLICATE KEY UPDATE password = VALUES(password), role = VALUES(role)";

    private DbUserDao() {
    }

    public static UserDao getInstance() {
        return INSTANCE;
    }

    @Override
    public List<User> loadAll() {
        List<User> users = new ArrayList<>();
        try (Connection connection = DbUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_SELECT);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                users.add(new User(
                        rs.getString("username"),
                        rs.getString("password"),
                        rs.getString("role"),
                        toLocalDateTime(rs.getTimestamp("register_time"))));
            }
        } catch (SQLException e) {
            throw new BusinessException("读取用户数据失败，" + DbUtil.friendlyMessage(e));
        }
        return users;
    }

    @Override
    public void append(User user) {
        try (Connection connection = DbUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_INSERT)) {
            statement.setString(1, user.getUsername());
            statement.setString(2, user.getPassword());
            statement.setString(3, user.getRole());
            statement.setTimestamp(4, Timestamp.valueOf(user.getRegisterTime()));
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new BusinessException("保存用户数据失败，" + DbUtil.friendlyMessage(e));
        }
    }

    private static java.time.LocalDateTime toLocalDateTime(Timestamp timestamp) {
        return timestamp == null ? null : timestamp.toLocalDateTime();
    }
}
