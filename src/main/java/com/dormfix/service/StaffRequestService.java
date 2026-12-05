package com.dormfix.service;

import com.dormfix.service.RepairRequestService.RepairRequestRow;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class StaffRequestService {

    private final NamedParameterJdbcTemplate jdbc;

    public StaffRequestService(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<RepairRequestRow> findAssignedTo(String staffUsername) {
        return jdbc.query("""
                SELECT r.id, c.name AS category, r.description, r.status
                FROM repair_requests r
                JOIN users u ON u.id = r.assigned_staff_id
                JOIN issue_categories c ON c.id = r.category_id
                WHERE u.username = :username
                  AND u.role = 'MAINTENANCE_STAFF'
                  AND u.enabled = TRUE
                  AND r.status IN ('ASSIGNED', 'IN_PROGRESS', 'AWAITING_CONFIRMATION')
                ORDER BY r.created_at ASC, r.id ASC
                """, new MapSqlParameterSource("username", staffUsername),
                (row, index) -> new RepairRequestRow(
                        row.getLong("id"),
                        row.getString("category"),
                        row.getString("description"),
                        row.getString("status")));
    }

    @Transactional
    public void startRepair(long requestId, String staffUsername) {
        var params = new MapSqlParameterSource()
                .addValue("requestId", requestId)
                .addValue("username", staffUsername);

        int updated = jdbc.update("""
                UPDATE repair_requests r
                JOIN users u ON u.id = r.assigned_staff_id
                SET r.status = 'IN_PROGRESS',
                    r.version = r.version + 1
                WHERE r.id = :requestId
                  AND r.status = 'ASSIGNED'
                  AND u.username = :username
                  AND u.role = 'MAINTENANCE_STAFF'
                  AND u.enabled = TRUE
                """, params);

        if (updated != 1) {
            throw new IllegalArgumentException("This request cannot be started.");
        }

        recordHistory(requestId, "STARTED", "ASSIGNED", "IN_PROGRESS",
                "Repair started");
    }

    @Transactional
    public void completeRepair(long requestId, String staffUsername, String result) {
        String detail = result == null ? "" : result.strip();
        if (detail.isEmpty() || detail.length() > 2000) {
            throw new IllegalArgumentException(
                    "Enter a repair result between 1 and 2,000 characters.");
        }

        var params = new MapSqlParameterSource()
                .addValue("requestId", requestId)
                .addValue("username", staffUsername)
                .addValue("result", detail);

        int updated = jdbc.update("""
                UPDATE repair_requests r
                JOIN users u ON u.id = r.assigned_staff_id
                SET r.repair_result = :result,
                    r.status = 'AWAITING_CONFIRMATION',
                    r.version = r.version + 1
                WHERE r.id = :requestId
                  AND r.status = 'IN_PROGRESS'
                  AND u.username = :username
                  AND u.role = 'MAINTENANCE_STAFF'
                  AND u.enabled = TRUE
                """, params);

        if (updated != 1) {
            throw new IllegalArgumentException("This request cannot be completed.");
        }

        recordHistory(requestId, "REPAIR_COMPLETED", "IN_PROGRESS",
                "AWAITING_CONFIRMATION", detail);
    }

    @Transactional
    public void addProgressNote(long requestId, String staffUsername, String note) {
        String detail = note == null ? "" : note.strip();
        if (detail.isEmpty() || detail.length() > 2000) {
            throw new IllegalArgumentException("Enter a progress note between 1 and 2,000 characters.");
        }

        var params = new MapSqlParameterSource()
                .addValue("requestId", requestId)
                .addValue("username", staffUsername);
        int updated = jdbc.update("""
                UPDATE repair_requests r
                JOIN users u ON u.id = r.assigned_staff_id
                SET r.version = r.version + 1
                WHERE r.id = :requestId
                  AND r.status = 'IN_PROGRESS'
                  AND u.username = :username
                  AND u.role = 'MAINTENANCE_STAFF'
                  AND u.enabled = TRUE
                """, params);
        if (updated != 1) {
            throw new IllegalArgumentException("A progress note can only be added to your in-progress requests.");
        }

        recordHistory(requestId, "PROGRESS_UPDATED", "IN_PROGRESS", "IN_PROGRESS", detail);
    }

    private void recordHistory(long requestId, String event, String fromStatus,
                               String toStatus, String note) {
        var params = new MapSqlParameterSource()
                .addValue("requestId", requestId)
                .addValue("event", event)
                .addValue("fromStatus", fromStatus)
                .addValue("toStatus", toStatus)
                .addValue("note", note);

        jdbc.update("""
                INSERT INTO request_history
                    (request_id, actor_id, event_type, from_status, to_status, note)
                SELECT id, assigned_staff_id, :event, :fromStatus, :toStatus, :note
                FROM repair_requests
                WHERE id = :requestId
                """, params);
    }
}