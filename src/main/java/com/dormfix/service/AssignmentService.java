package com.dormfix.service;

import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AssignmentService {

    private final NamedParameterJdbcTemplate jdbc;

    public AssignmentService(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<StaffOption> findAvailableStaff() {
        return jdbc.query("""
                SELECT id, display_name
                FROM users
                WHERE role = 'MAINTENANCE_STAFF' AND enabled = TRUE
                ORDER BY display_name, id
                """, new MapSqlParameterSource(),
                (row, index) -> new StaffOption(
                        row.getLong("id"), row.getString("display_name")));
    }

    @Transactional
    public void assign(long requestId, long staffId, String adminUsername) {
        var params = new MapSqlParameterSource()
                .addValue("requestId", requestId)
                .addValue("staffId", staffId)
                .addValue("adminUsername", adminUsername);

        int updated = jdbc.update("""
                UPDATE repair_requests r
                JOIN users staff ON staff.id = :staffId
                    AND staff.role = 'MAINTENANCE_STAFF' AND staff.enabled = TRUE
                JOIN users admin ON admin.username = :adminUsername
                    AND admin.role = 'ADMINISTRATOR' AND admin.enabled = TRUE
                SET r.assigned_staff_id = staff.id,
                    r.status = 'ASSIGNED',
                    r.version = r.version + 1
                WHERE r.id = :requestId
                  AND r.status = 'PENDING_ASSIGNMENT'
                """, params);

        if (updated != 1) {
            throw new IllegalArgumentException(
                    "The request was already assigned or the selected staff member is unavailable.");
        }

        jdbc.update("""
                INSERT INTO request_assignments (request_id, staff_id, assigned_by)
                SELECT :requestId, :staffId, id
                FROM users
                WHERE username = :adminUsername
                """, params);

        jdbc.update("""
                INSERT INTO request_history
                    (request_id, actor_id, event_type, from_status, to_status, note)
                SELECT :requestId, id, 'ASSIGNED', 'PENDING_ASSIGNMENT',
                       'ASSIGNED', 'Assigned to maintenance staff'
                FROM users
                WHERE username = :adminUsername
                """, params);
    }

    public record StaffOption(long id, String displayName) {
    }
}