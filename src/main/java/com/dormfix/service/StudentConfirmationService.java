package com.dormfix.service;

import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StudentConfirmationService {

    private final NamedParameterJdbcTemplate jdbc;

    public StudentConfirmationService(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Transactional
    public void confirm(long requestId, String studentUsername) {
        var params = new MapSqlParameterSource()
                .addValue("requestId", requestId)
                .addValue("username", studentUsername);

        int updated = jdbc.update("""
                UPDATE repair_requests r
                JOIN users u ON u.id = r.student_id
                SET r.status = 'CLOSED',
                    r.closed_at = CURRENT_TIMESTAMP(6),
                    r.version = r.version + 1
                WHERE r.id = :requestId
                  AND r.status = 'AWAITING_CONFIRMATION'
                  AND u.username = :username
                  AND u.role = 'STUDENT'
                  AND u.enabled = TRUE
                """, params);

        if (updated != 1) {
            throw new IllegalArgumentException("This request cannot be confirmed.");
        }

        int ended = jdbc.update("""
                UPDATE request_assignments a
                JOIN repair_requests r ON r.id = a.request_id
                    AND r.assigned_staff_id = a.staff_id
                SET a.ended_at = r.closed_at,
                    a.end_reason = 'CLOSED'
                WHERE a.request_id = :requestId
                  AND a.ended_at IS NULL
                """, params);

        if (ended != 1) {
            throw new IllegalStateException("The active assignment could not be closed.");
        }

        jdbc.update("""
                INSERT INTO request_history
                    (request_id, actor_id, event_type, from_status, to_status, note)
                SELECT id, student_id, 'CLOSED', 'AWAITING_CONFIRMATION',
                       'CLOSED', 'Student confirmed the repair'
                FROM repair_requests
                WHERE id = :requestId
                """, params);
    }
}