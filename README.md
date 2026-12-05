# DormFix

Dormitory Maintenance Request and Progress Tracking Web System for a single campus.

## Current status

The local prototype supports student sign-in and request submission, administrator assignment, technician progress and completion, and student confirmation. Students can review their own requests and repair results. Technicians can access requests assigned to them. The application records an audit event for each workflow transition.

Verified locally with MySQL 8.0.37. Two synthetic repair requests completed the full workflow from submission to closure. The five foundation tests also pass with an isolated H2 database.

## Run locally

1. Open the repository as a Maven project in IntelliJ IDEA and select JDK 21.
2. Start MySQL 8 and create a `dormfix` schema and a dedicated database account for the application. On Windows, if the `MySQL80` service is stopped, run `net start MySQL80` from an administrator terminal.
3. For an empty schema, apply the migration and verification scripts in [the database setup guide](database/README.md). The application database account needs permission to read and modify records in `dormfix`.
4. Set `DORMFIX_DB_PASSWORD` in the local IntelliJ run configuration. The default database username is `dormfix`. Set `DORMFIX_DB_USER` or `DORMFIX_DB_URL` if your local configuration differs.
5. Run `DormFixApplication` and open `http://localhost:8080`. The development server listens on the local computer by default.

Run the existing tests with `mvn test` or the Maven `test` action in IntelliJ.

## Demonstrate the repair workflow

Use synthetic data. Prepare one enabled account for each role in the `users` table with a BCrypt password hash, an active dormitory and room assigned to the student, and an active issue category. Keep test credentials in your local environment or share them privately with the reviewer.

| Role | Local page | Action |
| --- | --- | --- |
| Student | `/student/dashboard` | Submit a new repair request and note its number. |
| Administrator | `/admin/requests` | Choose an enabled technician and assign that request. |
| Maintenance staff | `/staff/requests` | Start the assigned repair, enter the repair result, and complete the repair. |
| Student | `/student/requests` | Review the repair result and confirm closure. |

Sign out before changing roles within the same browser window. The application routes each account to its role page after sign-in.

## Technology and deployment

Java 21, Spring Boot 3.5, Maven, Thymeleaf, Bootstrap, Spring Security, Spring Data JPA, JDBC, MySQL and JUnit.

The repository contains the source and schema scripts. A hosted demonstration requires a Java application host and a MySQL database. The verified demonstration currently runs locally.

## Remaining work

Students can return unresolved repairs for reassignment with a reason. The administrator sees the reason in the pending queue, and the prior repair result stays in the audit history. Technicians can save progress notes while a repair is in progress. Students see the latest note in My Requests. Students can optionally rate their own closed repairs once. Pending features include private photo uploads and reporting. The project proposal defines the actor permissions and record history for those features.
