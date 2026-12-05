package com.dormfix.service;

import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RepairRequestService {

    private final NamedParameterJdbcTemplate jdbc;

    public RepairRequestService(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Transactional
    public long submit(String username, long categoryId, String description) {
        String detail = description == null ? "" : description.strip();
        if (detail.isEmpty() || detail.length() > 2000) {
            throw new IllegalArgumentException(
                    "Enter a description between 1 and 2,000 characters.");
        }

        var params = new MapSqlParameterSource()
                .addValue("username", username)
                .addValue("categoryId", categoryId)
                .addValue("description", detail);

        var key = new GeneratedKeyHolder();
        int inserted = jdbc.update("""
                INSERT INTO repair_requests
                    (student_id, room_id, category_id, description, status)
                SELECT u.id, r.id, c.id, :description, 'PENDING_ASSIGNMENT'
                FROM users u
                JOIN rooms r ON r.id = u.room_id AND r.active = TRUE
                JOIN dormitories d ON d.id = r.dormitory_id AND d.active = TRUE
                JOIN issue_categories c ON c.id = :categoryId AND c.active = TRUE
                WHERE u.username = :username
                  AND u.enabled = TRUE
                  AND u.role = 'STUDENT'
                """, params, key, new String[]{"id"});

        if (inserted != 1) {
            throw new IllegalArgumentException(
                    "Select an available category and check that your room is assigned.");
        }

        Number requestId = key.getKey();
        if (requestId == null) {
            throw new IllegalStateException("No repair request ID was generated.");
        }

        jdbc.update("""
                INSERT INTO request_history
                    (request_id, actor_id, event_type, to_status, note)
                SELECT id, student_id, 'SUBMITTED', status, 'Request submitted'
                FROM repair_requests
                WHERE id = :requestId
                """, new MapSqlParameterSource("requestId", requestId.longValue()));

        return requestId.longValue();
    }

    public List<RepairRequestRow> findForStudent(String username) {
        return jdbc.query("""
                SELECT r.id, c.name AS category, r.description, r.status, r.repair_result,
                       r.version, progress.note AS progress_note, feedback.rating, feedback.comment
                FROM repair_requests r
                JOIN users u ON u.id = r.student_id
                JOIN issue_categories c ON c.id = r.category_id
                LEFT JOIN request_history progress ON progress.id = (
                    SELECT MAX(h.id)
                    FROM request_history h
                    WHERE h.request_id = r.id AND h.event_type = 'PROGRESS_UPDATED'
                )
                LEFT JOIN request_feedback feedback ON feedback.request_id = r.id AND feedback.student_id = u.id
                WHERE u.username = :username
                ORDER BY r.created_at DESC, r.id DESC
                """, new MapSqlParameterSource("username", username),
                (row, index) -> new RepairRequestRow(
                        row.getLong("id"),
                        row.getString("category"),
                        row.getString("description"),
                        row.getString("status"),
                        row.getString("repair_result"), null, row.getLong("version"),
                        row.getString("progress_note"), row.getObject("rating", Integer.class),
                        row.getString("comment")));
    }

    public List<RepairRequestRow> findPendingForAdmin() {
        return jdbc.query("""
                SELECT r.id, c.name AS category, r.description, r.status, h.note AS return_reason
                FROM repair_requests r
                JOIN issue_categories c ON c.id = r.category_id
                LEFT JOIN request_history h ON h.id = (
                    SELECT MAX(history.id) FROM request_history history WHERE history.request_id = r.id
                ) AND h.event_type = 'RETURNED'
                WHERE r.status = 'PENDING_ASSIGNMENT'
                ORDER BY r.created_at ASC, r.id ASC
                """, new MapSqlParameterSource(),
                (row, index) -> new RepairRequestRow(
                        row.getLong("id"),
                        row.getString("category"),
                        row.getString("description"),
                        row.getString("status"), null, row.getString("return_reason"), 0, null, null, null));
    }

    public record RepairRequestRow(long id, String category, String description,
                                   String status, String repairResult, String returnReason, long version,
                                   String progressNote, Integer rating, String ratingComment) {
        public RepairRequestRow(long id, String category, String description,
                                String status) {
            this(id, category, description, status, null, null, 0, null, null, null);
        }
    }
}