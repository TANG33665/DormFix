# DormFix

Dormitory Maintenance Request and Progress Tracking Web System.

## Current status
Initial project foundation, not a completed maintenance system. No real accounts, request CRUD, database schema, upload endpoint or reporting queries are implemented yet. Do not use with real resident data.

Validated locally on 3 December 2026 with Java 21.0.8: Maven BUILD SUCCESS with 5 tests, 0 failures, 0 errors and 0 skipped (isolated H2 test database). Application startup successfully connected to MySQL 8.0.37 and served the foundation homepage on localhost:8080. Project SDK and Maven Runner are set to Java 21. Business workflows and record-level permissions remain unimplemented.

## Stack and architecture
Java 21, Spring Boot 3.5.16, Maven, Thymeleaf, Bootstrap, Spring Security, Spring Data JPA, MySQL, Chart.js and JUnit. One deployable layered monolith: controller → service → repository. Local photos will be served through an authorized service, never from public static directories. Bootstrap and Chart.js are packaged locally through WebJars.

## Open and run
1. Open this folder in IntelliJ IDEA as a Maven project. Select JDK 21 and the bundled Maven.
2. Start MySQL80 locally and create an empty `dormfix` database plus a dedicated local account. Do not use the MySQL administrator account for the application.
3. Set `DORMFIX_DB_PASSWORD` privately in the local run configuration. Optional variables: `DORMFIX_DB_USER`, `DORMFIX_DB_URL`, `DORMFIX_PHOTO_DIR` (absolute external directory). Never commit credentials. `.env` is not loaded automatically.
4. Run `DormFixApplication`, then open http://localhost:8080. Sign-in is deliberately unavailable until account provisioning is implemented.
5. Run Maven `test` from the IDEA Maven panel. Tests use isolated H2 only; actual runtime uses MySQL. These tests do not validate MySQL compatibility or future record-level authorization.

## Proposal requirements
Source: DormFix_Proposal_Updated.pdf, 17 pages; technology pp. 10, 13, workflow p. 14.
- Roles: Student, Administrator, Maintenance Staff.
- Lifecycle: Pending Assignment → Assigned → In Progress → Awaiting Confirmation → Closed.
- An unresolved repair returns from Awaiting Confirmation to Pending Assignment with a reason; preserve history.
- Services must enforce student ownership and technician assignment. Every status update records actor and time.
- Validate optional photos, store them outside the public web directory and authorize every read against its repair request.
- English initial interface; one campus; no chat, payments, external integrations or AI.
- Planned demonstration: 28 February 2027, subject to advisor/calendar agreement.

## Next implementation steps
Data schema and migrations; persistent users and role dashboards; request intake and private validated photos; assignment and audited workflow; confirmation, rating and return; reports; permission and transition tests; synthetic acceptance dataset.

## GitHub and demonstration deployment
GitHub hosts source code. GitHub Pages cannot run this Java/MySQL application. Repository name, visibility and explicit publication authorization must be confirmed before any push. Do not commit personal proposal files, real resident data, photos, database dumps, credentials or build outputs.

Later provision one demonstration server with HTTPS, persistent MySQL storage, a persistent private photo directory, backups and synthetic data. Hosting choice, cost and deployment remain pending. No live deployment has been performed.
