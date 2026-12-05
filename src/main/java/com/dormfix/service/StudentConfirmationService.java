package com.dormfix.service;

import org.springframework.dao.DuplicateKeyException;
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

    @Transactional
    public void rateRepair(long requestId, String studentUsername, int rating, String comment) {
        String detail = comment == null ? "" : comment.strip();
        if (rating < 1 || rating > 5 || detail.length() > 1000) {
            throw new IllegalArgumentException("Choose 1 to 5 stars and enter at most 1,000 characters.");
        }

        var params = new MapSqlParameterSource()
                .addValue("requestId", requestId)
                .addValue("username", studentUsername)
                .addValue("rating", rating)
                .addValue("comment", detail.isEmpty() ? null : detail);

        int inserted;
        try {
            inserted = jdbc.update("""
                    INSERT INTO request_feedback (request_id, student_id, rating, comment)
                    SELECT r.id, u.id, :rating, :comment
                    FROM repair_requests r
                    JOIN users u ON u.id = r.student_id
                    WHERE r.id = :requestId AND r.status = 'CLOSED'
                      AND u.username = :username AND u.role = 'STUDENT' AND u.enabled = TRUE
                    """, params);
        } catch (DuplicateKeyException e) {
            throw new IllegalArgumentException("You have already rated this repair.", e);
        }
        if (inserted != 1) {
            throw new IllegalArgumentException("You can only rate your own closed requests.");
        }
    }

    @Transactional
    public void returnForReassignment(long requestId, long version, String studentUsername,
                                      String reason) {
        String detail = reason == null ? "" : reason.strip();
        if (detail.isEmpty() || detail.length() > 2000) {
            throw new IllegalArgumentException("Enter a reason between 1 and 2,000 characters.");
        }

        var params = new MapSqlParameterSource()
                .addValue("requestId", requestId)
                .addValue("version", version)
                .addValue("username", studentUsername)
                .addValue("reason", detail);

        int updated = jdbc.update("""
                UPDATE repair_requests r
                JOIN users u ON u.id = r.student_id
                JOIN request_assignments a ON a.active_request_id = r.id
                    AND a.staff_id = r.assigned_staff_id
                SET r.status = 'PENDING_ASSIGNMENT',
                    r.assigned_staff_id = NULL,
                    r.repair_result = NULL,
                    r.version = r.version + 1
                WHERE r.id = :requestId
                  AND r.version = :version
                  AND r.status = 'AWAITING_CONFIRMATION'
                  AND u.username = :username
                  AND u.role = 'STUDENT'
                  AND u.enabled = TRUE
                """, params);
        if (updated != 1) {
            throw new IllegalArgumentException("This repair result is no longer awaiting your response.");
        }

        int ended = jdbc.update("""
                UPDATE request_assignments
                SET ended_at = CURRENT_TIMESTAMP(6), end_reason = 'RETURNED'
                WHERE active_request_id = :requestId
                """, params);
        if (ended != 1) {
            throw new IllegalStateException("The active assignment could not be ended.");
        }

        jdbc.update("""
                INSERT INTO request_history
                    (request_id, actor_id, event_type, from_status, to_status, note)
                SELECT id, student_id, 'RETURNED', 'AWAITING_CONFIRMATION',
                       'PENDING_ASSIGNMENT', :reason
                FROM repair_requests
                WHERE id = :requestId
                """, params);
    }
}
