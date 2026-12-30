package com.example.javaschoolresourcemanagement.dao.db;

import com.example.javaschoolresourcemanagement.common.BusinessException;
import com.example.javaschoolresourcemanagement.dao.ReserveDao;
import com.example.javaschoolresourcemanagement.entity.ReserveRecord;
import com.example.javaschoolresourcemanagement.enums.ReserveStatus;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 预约记录 DAO 的数据库实现（任务 19 加分项，MySQL）
 * <p>
 * 审核、取消产生的状态变更都走 saveAll，用事务保证「整表覆盖」的原子性。
 *
 * @author 12421
 */
public class DbReserveDao implements ReserveDao {

    private static final DbReserveDao INSTANCE = new DbReserveDao();

    private static final String SQL_SELECT = "SELECT record_id, resource_id, applicant_username, apply_time, "
            + "start_time, end_time, status, remark, reject_reason, audit_time "
            + "FROM reserves ORDER BY apply_time";
    private static final String SQL_INSERT = "INSERT INTO reserves(record_id, resource_id, applicant_username, "
            + "apply_time, start_time, end_time, status, remark, reject_reason, audit_time) "
            + "VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?) "
            + "ON DUPLICATE KEY UPDATE resource_id = VALUES(resource_id), status = VALUES(status), "
            + "remark = VALUES(remark), reject_reason = VALUES(reject_reason), audit_time = VALUES(audit_time)";
    private static final String SQL_DELETE_ALL = "DELETE FROM reserves";

    private DbReserveDao() {
    }

    public static ReserveDao getInstance() {
        return INSTANCE;
    }

    @Override
    public List<ReserveRecord> loadAll() {
        List<ReserveRecord> records = new ArrayList<>();
        try (Connection connection = DbUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_SELECT);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                records.add(new ReserveRecord(
                        rs.getString("record_id"),
                        rs.getString("resource_id"),
                        rs.getString("applicant_username"),
                        toLocalDateTime(rs.getTimestamp("apply_time")),
                        toLocalDateTime(rs.getTimestamp("start_time")),
                        toLocalDateTime(rs.getTimestamp("end_time")),
                        toStatus(rs.getString("status")),
                        rs.getString("remark"),
                        rs.getString("reject_reason"),
                        toLocalDateTime(rs.getTimestamp("audit_time"))));
            }
        } catch (SQLException e) {
            throw new BusinessException("读取预约记录失败，" + DbUtil.friendlyMessage(e));
        }
        return records;
    }

    @Override
    public void append(ReserveRecord record) {
        try (Connection connection = DbUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_INSERT)) {
            fill(statement, record);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new BusinessException("保存预约记录失败，" + DbUtil.friendlyMessage(e));
        }
    }

    @Override
    public void saveAll(List<ReserveRecord> records) {
        try (Connection connection = DbUtil.getConnection()) {
            connection.setAutoCommit(false);
            try (PreparedStatement delete = connection.prepareStatement(SQL_DELETE_ALL);
                 PreparedStatement insert = connection.prepareStatement(SQL_INSERT)) {
                delete.executeUpdate();
                for (ReserveRecord record : records) {
                    fill(insert, record);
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
            throw new BusinessException("同步预约记录失败，" + DbUtil.friendlyMessage(e));
        }
    }

    private static void fill(PreparedStatement statement, ReserveRecord record) throws SQLException {
        statement.setString(1, record.getRecordId());
        statement.setString(2, record.getResourceId());
        statement.setString(3, record.getApplicantUsername());
        statement.setTimestamp(4, toTimestamp(record.getApplyTime()));
        statement.setTimestamp(5, toTimestamp(record.getReserveStartTime()));
        statement.setTimestamp(6, toTimestamp(record.getReserveEndTime()));
        statement.setString(7, record.getStatus() == null ? null : record.getStatus().name());
        statement.setString(8, record.getRemark());
        statement.setString(9, record.getRejectReason());
        if (record.getAuditTime() == null) {
            statement.setNull(10, Types.TIMESTAMP);
        } else {
            statement.setTimestamp(10, toTimestamp(record.getAuditTime()));
        }
    }

    private static Timestamp toTimestamp(LocalDateTime time) {
        return time == null ? null : Timestamp.valueOf(time);
    }

    private static LocalDateTime toLocalDateTime(Timestamp timestamp) {
        return timestamp == null ? null : timestamp.toLocalDateTime();
    }

    private static ReserveStatus toStatus(String raw) {
        try {
            return raw == null ? ReserveStatus.PENDING : ReserveStatus.valueOf(raw);
        } catch (IllegalArgumentException e) {
            return ReserveStatus.PENDING;
        }
    }
}
