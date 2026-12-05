-- DormFix schema v1. Run once as a database administrator against an empty dormfix database.
-- No passwords, sample users, DROP statements or destructive replacements.
-- MySQL 8.0.16+ required for enforced CHECK constraints. Times are stored in UTC.
USE dormfix;
SET NAMES utf8mb4;
SET time_zone = '+00:00';

CREATE TABLE dormitories (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    UNIQUE KEY uq_dormitory_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE rooms (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    dormitory_id BIGINT NOT NULL,
    room_number VARCHAR(30) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    UNIQUE KEY uq_room_location (dormitory_id, room_number),
    CONSTRAINT fk_room_dormitory FOREIGN KEY (dormitory_id) REFERENCES dormitories(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE users (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(80) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    display_name VARCHAR(100) NOT NULL,
    role VARCHAR(30) NOT NULL,
    room_id BIGINT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    UNIQUE KEY uq_user_username (username),
    CONSTRAINT ck_user_role CHECK (role IN ('STUDENT','ADMINISTRATOR','MAINTENANCE_STAFF')),
    CONSTRAINT ck_user_room CHECK (role = 'STUDENT' OR room_id IS NULL),
    CONSTRAINT fk_user_room FOREIGN KEY (room_id) REFERENCES rooms(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE issue_categories (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    UNIQUE KEY uq_category_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE repair_requests (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    room_id BIGINT NOT NULL,
    category_id BIGINT NOT NULL,
    description TEXT NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING_ASSIGNMENT',
    assigned_staff_id BIGINT NULL,
    repair_result TEXT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    closed_at DATETIME(6) NULL,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT fk_request_student FOREIGN KEY (student_id) REFERENCES users(id),
    CONSTRAINT fk_request_room FOREIGN KEY (room_id) REFERENCES rooms(id),
    CONSTRAINT fk_request_category FOREIGN KEY (category_id) REFERENCES issue_categories(id),
    CONSTRAINT fk_request_staff FOREIGN KEY (assigned_staff_id) REFERENCES users(id),
    CONSTRAINT ck_request_description CHECK (CHAR_LENGTH(TRIM(description)) > 0),
    CONSTRAINT ck_request_status CHECK (status IN ('PENDING_ASSIGNMENT','ASSIGNED','IN_PROGRESS','AWAITING_CONFIRMATION','CLOSED')),
    CONSTRAINT ck_request_assignee CHECK ((status = 'PENDING_ASSIGNMENT' AND assigned_staff_id IS NULL) OR (status <> 'PENDING_ASSIGNMENT' AND assigned_staff_id IS NOT NULL)),
    CONSTRAINT ck_request_result CHECK (status NOT IN ('AWAITING_CONFIRMATION','CLOSED') OR (repair_result IS NOT NULL AND CHAR_LENGTH(TRIM(repair_result)) > 0)),
    CONSTRAINT ck_request_closed CHECK ((status = 'CLOSED' AND closed_at IS NOT NULL AND closed_at >= created_at) OR (status <> 'CLOSED' AND closed_at IS NULL)),
    KEY ix_request_student_created (student_id, created_at),
    KEY ix_request_staff_status (assigned_staff_id, status),
    KEY ix_request_status_created (status, created_at),
    KEY ix_request_created (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE request_assignments (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    request_id BIGINT NOT NULL,
    staff_id BIGINT NOT NULL,
    assigned_by BIGINT NOT NULL,
    assigned_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    ended_at DATETIME(6) NULL,
    end_reason VARCHAR(30) NULL,
    -- A nullable unique key permits historical rows but only one active assignment per request.
    active_request_id BIGINT GENERATED ALWAYS AS (CASE WHEN ended_at IS NULL THEN request_id ELSE NULL END) STORED,
    UNIQUE KEY uq_assignment_active (active_request_id),
    KEY ix_assignment_request_time (request_id, assigned_at),
    CONSTRAINT fk_assignment_request FOREIGN KEY (request_id) REFERENCES repair_requests(id),
    CONSTRAINT fk_assignment_staff FOREIGN KEY (staff_id) REFERENCES users(id),
    CONSTRAINT fk_assignment_admin FOREIGN KEY (assigned_by) REFERENCES users(id),
    CONSTRAINT ck_assignment_end CHECK ((ended_at IS NULL AND end_reason IS NULL) OR (ended_at IS NOT NULL AND ended_at >= assigned_at AND end_reason IS NOT NULL AND end_reason IN ('RETURNED','CLOSED')))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE request_history (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    request_id BIGINT NOT NULL,
    actor_id BIGINT NOT NULL,
    event_type VARCHAR(30) NOT NULL,
    from_status VARCHAR(30) NULL,
    to_status VARCHAR(30) NOT NULL,
    note TEXT NOT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    KEY ix_history_request_time (request_id, created_at, id),
    CONSTRAINT fk_history_request FOREIGN KEY (request_id) REFERENCES repair_requests(id),
    CONSTRAINT fk_history_actor FOREIGN KEY (actor_id) REFERENCES users(id),
    CONSTRAINT ck_history_note CHECK (CHAR_LENGTH(TRIM(note)) > 0),
    CONSTRAINT ck_history_transition CHECK (
        (event_type = 'SUBMITTED' AND from_status IS NULL AND to_status = 'PENDING_ASSIGNMENT') OR
        (event_type = 'ASSIGNED' AND from_status IS NOT NULL AND from_status = 'PENDING_ASSIGNMENT' AND to_status = 'ASSIGNED') OR
        (event_type = 'STARTED' AND from_status IS NOT NULL AND from_status = 'ASSIGNED' AND to_status = 'IN_PROGRESS') OR
        (event_type = 'PROGRESS_UPDATED' AND from_status IS NOT NULL AND from_status = 'IN_PROGRESS' AND to_status = 'IN_PROGRESS') OR
        (event_type = 'REPAIR_COMPLETED' AND from_status IS NOT NULL AND from_status = 'IN_PROGRESS' AND to_status = 'AWAITING_CONFIRMATION') OR
        (event_type = 'RETURNED' AND from_status IS NOT NULL AND from_status = 'AWAITING_CONFIRMATION' AND to_status = 'PENDING_ASSIGNMENT') OR
        (event_type = 'CLOSED' AND from_status IS NOT NULL AND from_status = 'AWAITING_CONFIRMATION' AND to_status = 'CLOSED')
    )
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE request_photos (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    request_id BIGINT NOT NULL,
    uploaded_by BIGINT NOT NULL,
    storage_key VARCHAR(100) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
    content_type VARCHAR(30) NOT NULL,
    byte_size BIGINT NOT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    UNIQUE KEY uq_photo_request (request_id),
    UNIQUE KEY uq_photo_storage_key (storage_key),
    CONSTRAINT fk_photo_request FOREIGN KEY (request_id) REFERENCES repair_requests(id),
    CONSTRAINT fk_photo_uploader FOREIGN KEY (uploaded_by) REFERENCES users(id),
    CONSTRAINT ck_photo_size CHECK (byte_size BETWEEN 1 AND 5242880),
    CONSTRAINT ck_photo_type CHECK (content_type IN ('image/jpeg','image/png'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE request_feedback (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    request_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    rating TINYINT NOT NULL,
    comment VARCHAR(1000) NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    UNIQUE KEY uq_feedback_request (request_id),
    CONSTRAINT fk_feedback_request FOREIGN KEY (request_id) REFERENCES repair_requests(id),
    CONSTRAINT fk_feedback_student FOREIGN KEY (student_id) REFERENCES users(id),
    CONSTRAINT ck_feedback_rating CHECK (rating BETWEEN 1 AND 5)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
