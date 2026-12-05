# DormFix database v1

## Apply
Target: MySQL 8.0.37, InnoDB, utf8mb4. This is a manual, versioned initial migration, not an application startup script. Keep `spring.jpa.hibernate.ddl-auto=validate`. Do not grant schema modification privileges to the application account.

1. Log into MySQL as the local database administrator using its interactive password prompt.
2. Run `USE dormfix; SHOW TABLES;` and confirm the database is empty. If any tables exist, inspect them before proceeding.
3. Run `SOURCE C:/absolute/path/to/DormFix/database/001_initial_schema.sql;` with the actual absolute path. The script has no DROP, password, demo account or personal data statements. Run it once only.
4. Run `SOURCE C:/absolute/path/to/DormFix/database/002_verify_schema.sql;`. Expect nine tables and their foreign keys, unique keys and check constraints.

MySQL DDL implicitly commits. If execution fails partway, stop and inspect the error and existing tables; do not blindly rerun or drop data. Subsequent schema changes belong in new numbered migration scripts. No rollback that deletes tables is supplied.

## Tables and relationships
| Table | Purpose | Main relationships |
|---|---|---|
| dormitories | Dormitory buildings; disable instead of delete | One building has many rooms |
| rooms | Room numbers unique within a dormitory | Referenced by students and requests |
| users | Username, encoded password, display name, one role, enabled flag | Optional current room for students |
| issue_categories | Issue categories; disable instead of delete | One category has many requests |
| repair_requests | Owner, location, category, description, status, current assignee, latest result | Central record for the lifecycle |
| request_assignments | Each assignment round, administrator, technician, start/end | At most one active assignment per request |
| request_history | Actor, timestamp, event, old/new status and explanatory note | Append-only audit trail for each request |
| request_photos | Private storage key, verified media type and size | Optional one photo per request |
| request_feedback | Student rating and optional comment after closure | Optional one feedback record per request |

```mermaid
erDiagram
    dormitories ||--o{ rooms : contains
    rooms o|--o{ users : current_residence
    rooms ||--o{ repair_requests : location
    users ||--o{ repair_requests : submits
    issue_categories ||--o{ repair_requests : classifies
    repair_requests ||--o{ request_assignments : assignments
    users ||--o{ request_assignments : staff_and_admin
    repair_requests ||--o{ request_history : events
    users ||--o{ request_history : actor
    repair_requests ||--o| request_photos : photo
    repair_requests ||--o| request_feedback : feedback
```

## Workflow contract for the next implementation step
All commands must run within one service transaction and update the request, assignment and history consistently. Use the request `version` as JPA optimistic locking and handle conflicts without overwriting another user's changes.

| Action | Actor | Transition and side effects |
|---|---|---|
| Submit | Student | Create Pending Assignment with no assignee; store the request's room separately from the student's current room; append submission history |
| Assign | Administrator | Pending Assignment → Assigned; choose an enabled technician; set current assignee and create an assignment/history row |
| Start | Assigned technician | Assigned → In Progress; append actor and time |
| Update | Assigned technician | In Progress → In Progress; append nonempty progress note |
| Complete repair | Assigned technician | In Progress → Awaiting Confirmation; require a result and preserve it in history |
| Return unresolved | Owning student | Awaiting Confirmation → Pending Assignment; require reason; end assignment as RETURNED, clear current assignee/latest result, preserve old result and updates in history |
| Confirm | Owning student | Awaiting Confirmation → Closed; record closure time, end assignment as CLOSED and append history |
| Rate | Owning student | Only after Closed; optional one 1–5 rating and comment |

Foreign keys ensure referenced records exist; they do NOT enforce user roles, ownership, current assignment, enabled flags or agreement between the latest history and request. Those checks must be implemented and tested in services. Database CHECK constraints restrict values and legal history event pairs; they do not by themselves prevent skipping lifecycle stages through a direct update. Prevent historical edits/deletes in application services; administrative SQL remains privileged. Retain referenced accounts/rooms/categories by disabling them; there are no cascading deletes.

## Photos and passwords
Store only an application-generated opaque filename in `storage_key`, never a user-supplied path or public URL. Keep actual files outside the project/public resources under DORMFIX_PHOTO_DIR. Validate decoded image content as JPEG/PNG, cap upload size and image dimensions, and authorize every read using the associated request. Handle filesystem cleanup when a database transaction fails. File validation and storage are not implemented by this schema.

`password_hash` stores a Spring Security encoded hash only, never plaintext; actual account provisioning comes with the login module. The MySQL account and application user accounts are different. No default passwords or users are seeded.

## Design decisions and reporting
The proposal defines the three roles, lifecycle, optional photo and feedback. Initial implementation choices: one role per account, one optional intake photo, JPEG/PNG up to 5 MiB, integer ratings 1–5, one feedback per closed request. These limits can be revised with an explicit migration if requirements change.

Use UTC DATETIME(6); services must convert from/to the campus time zone. Monthly reports use campus-month boundaries converted to UTC with a half-open `[start, end)` filter on `created_at`. Outstanding means status other than CLOSED; category totals group requests by category. Compute reports from requests rather than maintaining duplicate counters. Indexes support student history, technician queues, status queues and date ranges. Keep room/building identities stable; renaming labels also affects historical display.

## Validation status
Schema and workflow design have been reviewed against proposal pages 10 and 13–14. Live MySQL creation and constraint tests are pending administrator execution. Do not interpret the existing five HTTP security tests as database validation.
