# DormFix - Software Requirements Specification (SRS)

**Version:** v0.1.1 (Draft for review)  
**Date:** 25-12-2026  
**Prepared by:** Tang Shicheng (662115557)  
**Project Advisor:** Asst. Prof. Parinya Suwansrikham

## Document History

| Document | History | Status | Date | Prepared by | Reviewer |
| --- | --- | --- | --- | --- | --- |
| SRS_v0.1.1 | Revise the existing local v0.1.0 draft against the teacher-feedback-revised proposal deck and course template; clarify role/record access, history, stale actions, F5 photo/report rules and measurable acceptance targets; supply UC-01–UC-08 and matching activity diagrams. | U | 25-12-2026 | S1 | - |

**Responsible persons:** S1 = Tang Shicheng; S2 = -; AD = Asst. Prof. Parinya Suwansrikham.  
**Status:** C = Create; R = Reviewed by advisor; U = Update; D = Delete.  
**Version convention:** X = external release; Y = tested/approved stage; Z = internal revision, following the course template. This v0.1.1 is a working draft, not an approved requirements baseline. No advisor review or historical approval is asserted. The local v0.1.0 predecessor exists, but its review history has not been verified.

## 1. Introduction

### 1.1 Purpose

This document specifies the required behavior and acceptance conditions of DormFix, a Dormitory Maintenance Request and Progress Tracking Web System for the SE499 senior project. It provides the requirements basis for design, implementation, testing and advisor review. It describes the intended delivery, including requirements not yet implemented; a requirement in this document is not evidence that a test has passed.

### 1.2 Scope

DormFix is a responsive web application for student dormitories at one Chinese university campus. Students report room problems and track repairs, Dormitory Administrators assign work, and Maintenance Technicians record progress and results. A Student either confirms a repair or returns the same request with a reason for reassignment. Both attempts remain in the shared history. Hanjiang Normal University is the workflow reference named in the proposal; no live deployment, institutional integration or field validation at that university is claimed.

The teacher-feedback-revised presentation dated 18 December 2026 is the scope source for this revision. Its feature numbers F1–F6 map directly to FE-01–FE-06 below.

| Feature | Name | Priority | Purpose |
| --- | --- | --- | --- |
| FE-01 (F1) | Role-based sign-in | MUST | Sign in and open the correct role workspace. |
| FE-02 (F2) | Submit and track | MUST | Submit a room issue and track its status. |
| FE-03 (F3) | Assign and repair | MUST | Assign or reassign work and record repairs. |
| FE-04 (F4) | Confirm or return | MUST | Close a satisfactory repair or return it for another attempt. |
| FE-05 (F5) | Photos and reports | MUST | Attach a problem photo and view current status totals. |
| FE-06 (F6) | Feedback | SHOULD | Rate a repair after closure. |

F1–F4 are mandatory, and F5 is also mandatory even though it was still planned at the proposal presentation. F6 retains its SHOULD priority; the delivery aims to include it because the prototype already contains it. Any decision to omit F6 must be recorded and reviewed, rather than silently deleting its requirements.

The prototype contains F1–F4 and F6 code. The 25 December code review and five passing foundation tests do not establish full business acceptance. F5, full authorized history display and several consistency/display requirements remain development work.

Out of scope: native mobile applications, payments, live chat, multi-campus administration, external campus-system integrations, AI diagnosis or assignment, offline operation, public registration/password-reset services, and in-app master-data or account administration. Initial accounts, rooms and issue categories are provisioned for the demonstration. Master-data management mentioned in an earlier plan is not added to this six-feature scope without a separately recorded scope decision.

### 1.3 Acronyms and Definitions

| Term | Definition |
| --- | --- |
| SRS | Software Requirements Specification. |
| URS | User Requirements Specification. |
| SDD | Software Design Document. |
| UC / AD | Use Case / Activity Diagram. In Document History only, AD denotes the advisor. |
| FE | Product feature identifier, mapped to F1–F6 of the revised proposal. |
| Request | One recorded room issue, retaining one ID across repair attempts. |
| Repair attempt | Work under one assignment, ending on return or closure. |
| Current assignee | The technician referenced by the current request; return clears this reference. Ending an assignment on closure does not grant new work or broader record access. |
| Active assignment | An assignment that has not ended through return or closure. |
| Current repair result | The result awaiting Student confirmation for the latest attempt; prior results stay in history. |
| Stale action | An action based on an older state/version or repair attempt, including an old confirmation page after reassignment. |
| MiB | 1,048,576 bytes; 5 MiB equals 5,242,880 bytes. |
| CSRF | Cross-Site Request Forgery; protected form actions require a valid anti-CSRF token. |

### 1.4 References

1. Tang Shicheng, *DormFix_SE499_Proposal_Feedback_Revised.pptx*, presentation dated 18 December 2026, slides 3–10. User-provided scope source, confirmed by the author to incorporate teacher feedback.
2. Course *SRS-template.md* and *Traceability-Record-template.md*, user-provided templates.
3. *Writing the SRS Document.pdf*, user-provided course material, particularly pp. 6, 8–14, 17–28 and 32. Used for requirements wording, UML, identifiers and traceability structure.
4. *ShuttleSlot_SRS_ver-1.1.2.pdf* and *ShuttleSlot_Traceability_Record_ver-0.1.3.pdf*, user-provided examples. Used for structure only; their features, thresholds, review history and technology choices are not DormFix requirements.
5. Existing local *DormFix-SRS_ver-0.1.0.pdf*, *DormFix-Traceability_Record_ver-0.1.0.pdf* and *DormFix Project Plan*, v0.1.0 dated 11 December 2026. Background drafts; this revision resolves scope in favor of the supplied revised presentation.
6. DormFix local source snapshot `4194083` and local review dated 25 December 2026. Used to distinguish current implementation from required delivery, not to limit requirements to existing code.
7. [DormFix Traceability Record v0.1.1](07-traceability.md), companion to this SRS.

## 2. Overall Description

### 2.1 Product Perspective

DormFix is a standalone prototype that centralizes a dormitory issue and its repair history. Its motivating case is a sink that still leaks after an initial repair: the dormitory office must reassign the same request without losing the first result or the Student’s explanation. Users interact through a browser. There are no required external campus, messaging, payment or identity services.

### 2.2 System Architecture

![DormFix system architecture](images/srs-architecture-en.png)

*Figure 2.1. DormFix local demonstration architecture; private photo handling is required for delivery.*

The system uses a layered, server-rendered architecture:

- **Presentation:** responsive HTML pages, rendered using Thymeleaf and styled using Bootstrap, for desktop and mobile browser layouts.
- **Application:** Java 21 / Spring Boot validates sessions, role and record access, request transitions, uploads and reports. The local demonstration runs on the developer’s host.
- **Data:** MySQL stores the business records. Private application-controlled storage holds photos; MySQL holds their associations and metadata.

Example flow: (1) a Student submits a category, description and optional photo; (2) the application validates the Student’s assigned location and input; (3) it saves the request and history with any accepted photo association; (4) the Student receives a request ID and can read the current status. Detailed class and database design belongs in the SDD.

```mermaid
flowchart LR
  S[Student] --> B[Web browser]
  A[Dormitory Administrator] --> B
  T[Maintenance Technician] --> B
  B -->|Pages and form submissions| APP[DormFix Spring Boot application]
  APP --> DB[(MySQL)]
  APP --> FS[Private photo storage]
```

Local development may use loopback HTTP. Any access beyond loopback requires HTTPS under SRS-NFR-003. The assessed responsive layout can be tested through browser viewport emulation; a public deployment is not a proposal commitment.

### 2.3 User Characteristics

| Role | Characteristics | Main responsibilities |
| --- | --- | --- |
| Student | Dormitory resident with basic browser skills; uses the system when a room issue occurs. | Submit and track own requests, view permitted details/photos/history, confirm or return a result, and optionally rate a closed repair. |
| Dormitory Administrator | Dormitory office user with basic browser skills; reviews the repair queue. | Review requests and history, assign/reassign eligible technicians, and view status totals. |
| Maintenance Technician | Repair worker using a desktop or mobile browser for assigned jobs. | Read the assigned location/history/photo, start work, record progress and submit results. |

**Record access rules:** A Student may read only requests they own. A Dormitory Administrator may read all requests in this single-campus demonstration. A Maintenance Technician may read a request only while identified as its current assignee; returning it removes that relationship, and a later assignment gives access only to the newly selected technician. Read access does not authorize a status change: the actor and state conditions in Section 4.1 apply to every write. Closed requests are immutable except for the owning Student’s first feedback entry. A technician still referenced on a closed request may have read-only access, but CLOSED requests are not listed as active work.

### 2.4 Assumptions and Dependencies

- Enabled demonstration accounts, role assignments, active dormitories/rooms, Student room allocations and active categories are provisioned before testing.
- Each Student has at most one assigned room at submission; a request retains that submission location.
- Java, MySQL, private file storage and a supported browser are available on the test host. A running database is required for business operations.
- Synthetic data are used. No interview results, production usage or permission to process real university records is implied.
- English UI labels match the existing prototype; Unicode user-entered content must be preserved. Translation is not added to the proposal scope.
- The numeric quality targets in Section 4.2 are proposed review targets for this draft, not measured results or previously approved commitments.

### 2.5 Constraints

1. One student develops the system for one campus and three roles within the SE499 schedule.
2. Delivery is a browser-based local demonstration with synthetic data; native apps and campus-system integration are excluded.
3. The implementation uses Java 21, Spring Boot and MySQL as presented. Photo files must not be exposed as unrestricted public assets.
4. The presentation lists SRS on 30 December 2026, SDD on 15 January 2027, testing on 5 February 2027 and final presentation on 26 February 2027. These are project-plan dates, not evidence of completed submissions.
5. This document is reviewed before it becomes a baseline. Subsequent agreed scope changes must update the document history and companion traceability record.

## 3. User Requirement Specification (URS)

| URS ID | Requirement |
| --- | --- |
| URS-01 | Students, Dormitory Administrators and Maintenance Technicians can sign in and reach the workspace permitted for their role. |
| URS-02 | Students can report a problem in their assigned dormitory room. |
| URS-03 | Students can track their own requests and review the available progress and repair result. |
| URS-04 | Dormitory Administrators can review pending requests and assign or reassign an eligible Maintenance Technician. |
| URS-05 | Maintenance Technicians can work on their assigned repairs and record progress and results. |
| URS-06 | Students can confirm that their own repair is satisfactory and close the request. |
| URS-07 | Students can return an unresolved repair with a reason so that the same request can be reassigned. |
| URS-08 | Students can attach an optional problem photo when submitting a request. |
| URS-09 | Students, Dormitory Administrators and Maintenance Technicians can view a request photo when authorized to access that request. |
| URS-10 | Dormitory Administrators can view the current number of requests in each lifecycle status. |
| URS-11 | Students can rate their own closed repairs once. |
| URS-12 | Students, Dormitory Administrators and Maintenance Technicians can review the history of requests they are authorized to access, including earlier repair attempts. |
| URS-13 | Students, Dormitory Administrators and Maintenance Technicians can use their permitted functions in desktop and mobile browsers. |

## 4. Software Requirement Specification (SRS)

### 4.1 Functional Requirements

All protected operations apply the role and record-access rules in Section 2.3. Each requirement below describes required behavior, regardless of current implementation status. F6 requirements retain the feature’s SHOULD priority; when F6 is delivered, its stated rules apply in full.

#### Authentication and authorization

| ID | Requirement |
| --- | --- |
| SRS-F-001 | The system shall authenticate an enabled account with valid credentials and open the workspace for its assigned role. |
| SRS-F-002 | The system shall reject invalid sign-in credentials without identifying whether the account or password was incorrect. |
| SRS-F-003 | The system shall deny a protected page, request record, photo or state-changing operation when the session, role or record relationship does not satisfy the access rules in Section 2.3. |
| SRS-F-004 | The system shall end the current authenticated session when its user signs out, so that subsequent protected requests require authentication again. |

#### Student requests and shared records

| ID | Requirement |
| --- | --- |
| SRS-F-010 | The system shall create a uniquely identified request in PENDING_ASSIGNMENT when an authenticated Student submits an active issue category and a trimmed description of 1–2,000 characters for their assigned active room in an active dormitory. |
| SRS-F-011 | The system shall show a Student only their own requests, including the request ID, room, category, description, status, creation time, latest progress note with its time and repair attempt, and the current repair result when available. |
| SRS-F-012 | The system shall append a chronological history event for every successful submission, assignment, start, progress update, repair completion, return and closure, recording the actor, timestamp, event type, applicable status change and relevant note or result. |
| SRS-F-013 | The system shall allow the owning Student, a Dormitory Administrator and the currently assigned Maintenance Technician to view a request’s chronological history, retaining earlier attempts and return reasons after reassignment. |
| SRS-F-014 | The system shall show the dormitory and room associated with the request to its authorized viewers, retaining the original repair location if the Student’s assigned room later changes. |
| SRS-F-015 | The system shall reject a submission with an unavailable room or category or an invalid description, preserve the entered category and description for correction, and create no request from that rejected submission. |

#### Assignment and repair work

| ID | Requirement |
| --- | --- |
| SRS-F-020 | The system shall show Dormitory Administrators requests in PENDING_ASSIGNMENT, including their ID, location, category, description and latest return reason when present, with access to the request history. |
| SRS-F-021 | The system shall assign a PENDING_ASSIGNMENT request to one enabled Maintenance Technician selected by a Dormitory Administrator, record the assignment, and change the status to ASSIGNED. |
| SRS-F-022 | The system shall show a Maintenance Technician only requests currently assigned to that technician in ASSIGNED, IN_PROGRESS or AWAITING_CONFIRMATION, including their location and the details needed to perform the repair. |
| SRS-F-023 | The system shall change an ASSIGNED request to IN_PROGRESS only when its currently assigned Maintenance Technician starts the repair. |
| SRS-F-024 | The system shall save a trimmed progress note of 1–2,000 characters only when submitted by the currently assigned Maintenance Technician for an IN_PROGRESS request, without changing its status. |
| SRS-F-025 | The system shall change an IN_PROGRESS request to AWAITING_CONFIRMATION only when its currently assigned Maintenance Technician submits a trimmed repair result of 1–2,000 characters. |

#### Confirmation, return and consistency

| ID | Requirement |
| --- | --- |
| SRS-F-030 | The system shall change an AWAITING_CONFIRMATION request to CLOSED only when the owning Student confirms the current repair result, recording the closure time and ending its active assignment. |
| SRS-F-031 | The system shall return an AWAITING_CONFIRMATION request to PENDING_ASSIGNMENT when the owning Student submits a trimmed reason of 1–2,000 characters for the current repair result, ending the active assignment and clearing the current assignee and current result while preserving prior history. |
| SRS-F-032 | The system shall reject an invalid, duplicate or stale state-changing operation without a partial business update, including an action submitted from a page that refers to an earlier repair attempt or an outdated state; no request shall have more than one active assignment. |
| SRS-F-033 | The system shall retain the same request ID, original location and prior history across return and reassignment; CLOSED requests shall not be reopened in this delivery. |

#### Photos and reports

| ID | Requirement |
| --- | --- |
| SRS-F-040 | The system shall accept at most one optional photo during request submission only when the file is a decodable JPEG or PNG image with a size from 1 byte to 5 MiB (5,242,880 bytes), validating actual image content rather than relying only on the filename. |
| SRS-F-041 | The system shall allow retrieval of an associated photo only by the owning Student, a Dormitory Administrator or the currently assigned Maintenance Technician; a previously assigned technician shall lose photo access after the assignment ends through return or reassignment. |
| SRS-F-042 | The system shall show Dormitory Administrators the current count of requests in each of the five lifecycle statuses, including zero counts, counting each request once by its current status and counting a returned request under PENDING_ASSIGNMENT. |
| SRS-F-043 | The system shall make a newly submitted request with a selected photo usable only when both the request and its photo association have been saved successfully; a failed save shall leave no usable partial request or accessible orphan photo. |
| SRS-F-044 | The system shall explain a rejected photo or failed submission without exposing internal details, preserve the entered text fields, and allow the Student to retry with a valid photo or submit without a photo; a file may need to be selected again. |

#### Feedback

| ID | Requirement |
| --- | --- |
| SRS-F-050 | The system shall accept one feedback entry from the owning Student for a CLOSED request, with an integer rating from 1 to 5 and an optional trimmed comment of at most 1,000 characters. |
| SRS-F-051 | The system shall reject feedback for another Student’s request, a non-CLOSED request, an invalid rating or an existing feedback entry, preserving any previously saved feedback unchanged. |

#### Request lifecycle

The persisted statuses and UI labels map one-to-one. There is no separate RETURNED status: return puts the same request back into PENDING_ASSIGNMENT and records a RETURNED event. There is no automatic closure, cancellation or reopening in this scope.

| From | Action / actor | To | Requirement |
| --- | --- | --- | --- |
| No request | Valid submission / Student | PENDING_ASSIGNMENT | SRS-F-010 |
| PENDING_ASSIGNMENT | Valid assignment or reassignment / Dormitory Administrator | ASSIGNED | SRS-F-021 |
| ASSIGNED | Start / current Maintenance Technician | IN_PROGRESS | SRS-F-023 |
| IN_PROGRESS | Save progress / current Maintenance Technician | IN_PROGRESS | SRS-F-024 |
| IN_PROGRESS | Submit repair result / current Maintenance Technician | AWAITING_CONFIRMATION | SRS-F-025 |
| AWAITING_CONFIRMATION | Confirm current result / owning Student | CLOSED | SRS-F-030 |
| AWAITING_CONFIRMATION | Return current result with reason / owning Student | PENDING_ASSIGNMENT | SRS-F-031 |
| CLOSED | First valid feedback / owning Student | CLOSED | SRS-F-050 |

Every rejected transition leaves the prior business state intact (SRS-F-032). Feedback is not a repair-status transition. In a report, two repair attempts on one request count as one request, never two.

### 4.2 Non-Functional Requirements

These are proposed acceptance targets for advisor review. They are requirements to validate, not claims about existing performance. Record the machine specification, browser versions, dataset and measured results in the Test Record; do not substitute the ShuttleSlot example’s workload for DormFix’s workload.

| ID | Requirement | Acceptance Criteria |
| --- | --- | --- |
| SRS-NFR-001 | **Performance.** The system shall respond within the agreed local demonstration performance limits. | On a recorded test host with at least 4 logical CPU cores and 8 GB RAM, 1,000 synthetic requests and 10 concurrent authenticated users, at least 95% of 100 measured non-photo page/operation requests shall finish within 3 seconds after warm-up. A valid 5 MiB upload shall complete within 5 seconds on the local host; report uploads separately. |
| SRS-NFR-002 | **Usability.** The system shall enable representative users to complete their role tasks without assistance. | At least 5 evaluators collectively cover all three roles. At least 4 of 5 independently complete their assigned scenario using a short task prompt; a Student submission without a photo takes no more than 4 user actions after opening the new-request page (select category, enter description, submit, acknowledge if needed). Record outcomes and observed difficulties. |
| SRS-NFR-003 | **Security and privacy.** The system shall protect authentication data and restrict access at the server. | All role/ownership/photo-denial cases in Section 6 pass; protected state changes reject missing or invalid CSRF tokens; passwords are stored as one-way password hashes, never plaintext; sampled responses and logs expose no passwords or database credentials. Use synthetic accounts and non-identifying photos for the assessed demonstration. Any deployment beyond loopback shall use HTTPS. |
| SRS-NFR-004 | **Integrity and reliability.** The system shall preserve consistent request, assignment and history records under competing actions and save failures. | Ten simultaneous valid assignment attempts for one pending request produce exactly one active assignment and one successful assignment event. A confirm/return race on the same observed result permits at most one success. Injected database or photo-save failure leaves no usable partial operation. Earlier repair history remains after two complete repair attempts. |
| SRS-NFR-005 | **Browser compatibility.** The system shall support the assessed workflows in desktop and mobile browser layouts. | Run the role scenarios in Chrome and Edge versions recorded at acceptance, at viewport widths of 360 px and 1366 px. No required field, message or action is clipped or inaccessible; tables may scroll inside their own container. Keyboard users can reach and submit all required controls. |
| SRS-NFR-006 | **Maintainability and reproducibility.** The system shall provide sufficient source, setup and test material to reproduce the assessed local demonstration. | A reviewer following the setup guide can prepare an empty test database and run the system and automated tests. Deliver versioned schema setup, synthetic seed instructions, environment-variable names without secrets, and a requirement-to-test record containing expected and actual outcomes for all acceptance scenarios. |

### 4.3 System and Interface Requirements

| ID | Requirement |
| --- | --- |
| SRS-I-001 | The system shall serve browser pages and receive form submissions through its Java/Spring Boot web application using authenticated sessions; the browser shall not access the database directly. |
| SRS-I-002 | The system shall persist accounts, reference data, requests, assignments, history, photo metadata and feedback in MySQL so that committed records remain available after an application restart. |
| SRS-I-003 | The system shall store photo files in private application-controlled storage and deliver them through an authorized application request rather than a public static-file URL. |
| SRS-I-004 | The system shall accept username/password sign-in, category and text fields, supported photo file submissions, role actions and feedback through labeled browser controls, returning a clear success, empty-state or validation message without stack traces. |
| SRS-I-005 | The system shall display English labels, statuses and validation messages for the assessed prototype and preserve Unicode text entered in descriptions, progress notes, results, reasons and comments. |

## 5. Specific Requirements

### 5.1 Use Case Diagram

![DormFix UML use case diagram](images/srs-usecase-en.png)

*Figure 5.1. DormFix use cases and their actors.*

Actors are outside the system boundary; ellipses inside it denote user goals. Solid lines are actor associations, not execution order. Authentication is a precondition, so no separate Login use case appears. Photos are part of submission and authorized viewing in UC-01–UC-04; history is part of authorized review. No include/extend relationship is needed to represent a mere sequence of independent repair steps.

### 5.2 Use Case Descriptions

For all use cases, an expired session requires sign-in again, and an unauthorized role is denied before protected content or an action is provided (SRS-F-003). The activity diagrams begin after their authentication preconditions. Each normal-flow success is conditional on validation and saving succeeding; each stated alternate flow describes that invocation’s failure/empty outcome, not a successful business postcondition. A retry is a new invocation after correcting or refreshing the input.

#### UC-01 Submit Repair Request

| Field | Detail |
| --- | --- |
| ID / Name | UC-01 / Submit Repair Request |
| Actor | Student |
| Preconditions | The Student is signed in. Room and category reference data have been provisioned. |
| Normal Flow | 1. Student opens the new-request form.<br>2. System displays the assigned location and active categories.<br>3. Student selects a category, enters a description, optionally selects one photo, and submits.<br>4. System validates the account/room/category, description and any photo.<br>5. System saves the request, submission history and any photo association as one usable outcome.<br>6. System displays the new request ID and PENDING_ASSIGNMENT status. |
| Alternate Flow | A1. At step 4, invalid text, room/category or photo is explained; entered text is preserved and no request is created. This attempt ends; the Student may correct the form or remove/reselect the photo and start a new attempt.<br>A2. At step 5, a save failure is reported; no usable request or accessible photo remains from this attempt. Entered text is preserved for a later retry. |
| Postconditions | On success, one request and its submission event exist with any accepted photo. On failure, no usable partial submission exists. |
| Related requirements | SRS-F-010, SRS-F-012, SRS-F-014, SRS-F-015, SRS-F-040, SRS-F-043, SRS-F-044 |

#### UC-02 Track Own Requests

| Field | Detail |
| --- | --- |
| ID / Name | UC-02 / Track Own Requests |
| Actor | Student |
| Preconditions | The Student is signed in. |
| Normal Flow | 1. Student opens My Requests.<br>2. System retrieves and displays only that Student’s requests.<br>3. Student selects a request to inspect its location, status, progress, result and history, or selects its photo if one exists.<br>4. System checks ownership and displays the selected details or authorized photo; earlier attempts are distinguishable from the current attempt. |
| Alternate Flow | A1. At step 2, if no requests exist, System shows an empty-state message and this attempt ends.<br>A2. At step 4, an inaccessible or missing request/photo is denied without disclosing protected content; this attempt ends. |
| Postconditions | The Student has seen only authorized information; no request is changed. |
| Related requirements | SRS-F-003, SRS-F-011, SRS-F-013, SRS-F-014, SRS-F-041 |

#### UC-03 Assign or Reassign Request

| Field | Detail |
| --- | --- |
| ID / Name | UC-03 / Assign or Reassign Request |
| Actor | Dormitory Administrator |
| Preconditions | The Dormitory Administrator is signed in. |
| Normal Flow | 1. Dormitory Administrator opens the pending queue.<br>2. System displays PENDING_ASSIGNMENT requests, their locations and any return reasons.<br>3. Dormitory Administrator selects a request and reviews its details, history and available photo.<br>4. System checks access and shows the selected record and eligible technicians.<br>5. Dormitory Administrator selects a Maintenance Technician and submits the assignment.<br>6. System rechecks the observed request state and technician eligibility, then saves one active assignment and its history event.<br>7. System shows ASSIGNED; the request becomes visible to the selected technician. |
| Alternate Flow | A1. At step 2, if the queue is empty, System displays an empty-state message and this attempt ends.<br>A2. At step 4, if the record is unavailable or no eligible technician exists, System explains why assignment cannot proceed and this attempt ends without changes.<br>A3. At step 6, a stale request, unavailable technician, duplicate action or save failure is rejected without a partial assignment or history update. The administrator must refresh before a new attempt. |
| Postconditions | On success, the same request has one active assignment and status ASSIGNED. A rejected attempt leaves the existing record unchanged. |
| Related requirements | SRS-F-012, SRS-F-013, SRS-F-014, SRS-F-020, SRS-F-021, SRS-F-032, SRS-F-033, SRS-F-041 |

#### UC-04 Record Repair Work

| Field | Detail |
| --- | --- |
| ID / Name | UC-04 / Record Repair Work |
| Actor | Maintenance Technician |
| Preconditions | The Maintenance Technician is signed in. |
| Normal Flow | 1. Maintenance Technician opens assigned work.<br>2. System lists only that technician’s current active requests.<br>3. Maintenance Technician selects a request and reviews its location, history and available photo.<br>4. System rechecks the assignment and shows the allowed actions.<br>5. Maintenance Technician chooses Start, Save progress, or Complete repair, providing a progress note or repair result when required.<br>6. System validates the current assignment, observed state/attempt and required text.<br>7. System saves the chosen action and history: Start sets IN_PROGRESS; Save progress keeps IN_PROGRESS; Complete repair sets AWAITING_CONFIRMATION.<br>8. System displays the updated outcome. |
| Alternate Flow | A1. At step 2, if there is no active work, System shows an empty-state message and this attempt ends.<br>A2. At step 4, if access has changed or no action is currently permitted (including awaiting confirmation), System shows the read-only status or denies access and this attempt ends.<br>A3. At step 6 or 7, invalid text, a stale action, changed assignment or save failure is rejected with an explanation and no partial business update. The technician refreshes before another attempt. |
| Postconditions | One permitted action and its event are committed, or the current business state remains unchanged. |
| Related requirements | SRS-F-012, SRS-F-013, SRS-F-014, SRS-F-022, SRS-F-023, SRS-F-024, SRS-F-025, SRS-F-032, SRS-F-041 |

#### UC-05 Confirm Repair

| Field | Detail |
| --- | --- |
| ID / Name | UC-05 / Confirm Repair |
| Actor | Student |
| Preconditions | The Student is signed in and has opened an own request shown as AWAITING_CONFIRMATION with its repair result. |
| Normal Flow | 1. Student reviews the displayed repair result and selects Confirm.<br>2. System verifies ownership and that the displayed result still belongs to the current awaiting-confirmation attempt.<br>3. System changes the request to CLOSED, records closure time, ends the active assignment and appends the closure event.<br>4. System displays CLOSED and the available feedback option. |
| Alternate Flow | A1. At step 2 or 3, a missing/unauthorized request, stale result, invalid state or save failure is rejected without partial changes. The Student must refresh to review the current result before another attempt. |
| Postconditions | On success, the request is CLOSED and its assignment has ended. Otherwise its existing business state is unchanged. |
| Related requirements | SRS-F-003, SRS-F-012, SRS-F-030, SRS-F-032 |

#### UC-06 Return Unresolved Repair

| Field | Detail |
| --- | --- |
| ID / Name | UC-06 / Return Unresolved Repair |
| Actor | Student |
| Preconditions | The Student is signed in and has opened an own request shown as AWAITING_CONFIRMATION with its repair result. |
| Normal Flow | 1. Student enters a reason explaining the unresolved problem and submits Return.<br>2. System checks ownership, the current repair attempt/state and the reason length.<br>3. System records the return reason, ends the active assignment, clears the current assignee/result and returns the same request to PENDING_ASSIGNMENT while retaining prior history.<br>4. System shows the returned status; the request is available in the administrator’s pending queue. |
| Alternate Flow | A1. At step 2 or 3, an invalid reason, unauthorized request, stale result, invalid state or save failure is explained and rejected without partial changes. The Student reviews the current record before another attempt. |
| Postconditions | On success, the same request awaits reassignment with its earlier attempts preserved; otherwise the business record is unchanged. |
| Related requirements | SRS-F-003, SRS-F-012, SRS-F-031, SRS-F-032, SRS-F-033 |

#### UC-07 View Status Report

| Field | Detail |
| --- | --- |
| ID / Name | UC-07 / View Status Report |
| Actor | Dormitory Administrator |
| Preconditions | The Dormitory Administrator is signed in; a report may be requested even when no requests exist. |
| Normal Flow | 1. Dormitory Administrator opens the status report.<br>2. System checks the role and reads a consistent set of current request statuses.<br>3. System counts each request once and displays all five statuses and their counts, including zeros. |
| Alternate Flow | A1. At step 2, an unauthorized request or failed data read is reported without disclosing protected data or presenting a failure as valid zero totals. This attempt ends.<br>A2. At step 3, if no requests exist, System displays zero for every status and a total of zero. |
| Postconditions | A read-only report is displayed, or a clear access/data error is shown; no request changes. |
| Related requirements | SRS-F-003, SRS-F-042 |

#### UC-08 Rate Closed Repair

| Field | Detail |
| --- | --- |
| ID / Name | UC-08 / Rate Closed Repair |
| Actor | Student |
| Preconditions | The Student is signed in and has opened an own CLOSED request. |
| Normal Flow | 1. Student selects a rating and optionally enters a comment, then submits feedback.<br>2. System checks ownership, CLOSED status, absence of existing feedback, integer rating and comment length.<br>3. System saves one feedback entry.<br>4. System displays the saved feedback and does not offer a second submission for that request. |
| Alternate Flow | A1. At step 2 or 3, invalid input, wrong ownership/status, existing feedback, concurrent duplicate submission or save failure is rejected with an explanation; existing feedback is preserved. |
| Postconditions | One feedback entry exists on success; a rejected attempt creates none and does not change an existing entry. |
| Related requirements | SRS-F-003, SRS-F-050, SRS-F-051 |

### 5.3 Activity Diagram

Each use case has one UML activity diagram with the same number: UC-01 corresponds to AD-01, and so on. The diagrams show actor and System swimlanes, a solid initial node, a double-circle final node, rounded action nodes and decision diamonds with guarded outgoing paths. A final node on an alternate path ends the unsuccessful or empty invocation; it does not imply that the normal-flow postcondition was achieved. Authentication is not repeated inside the diagrams.

#### AD-01: UC-01 Submit Repair Request

![AD-01 Submit Repair Request](images/srs-activity-uc01-en.png)

*Figure 5.2. UC-01 activity diagram; swimlanes: Student / System.*

#### AD-02: UC-02 Track Own Requests

![AD-02 Track Own Requests](images/srs-activity-uc02-en.png)

*Figure 5.3. UC-02 activity diagram; swimlanes: Student / System.*

#### AD-03: UC-03 Assign or Reassign Request

![AD-03 Assign or Reassign Request](images/srs-activity-uc03-en.png)

*Figure 5.4. UC-03 activity diagram; swimlanes: Dormitory Administrator / System.*

#### AD-04: UC-04 Record Repair Work

![AD-04 Record Repair Work](images/srs-activity-uc04-en.png)

*Figure 5.5. UC-04 activity diagram; swimlanes: Maintenance Technician / System.*

#### AD-05: UC-05 Confirm Repair

![AD-05 Confirm Repair](images/srs-activity-uc05-en.png)

*Figure 5.6. UC-05 activity diagram; swimlanes: Student / System.*

#### AD-06: UC-06 Return Unresolved Repair

![AD-06 Return Unresolved Repair](images/srs-activity-uc06-en.png)

*Figure 5.7. UC-06 activity diagram; swimlanes: Student / System.*

#### AD-07: UC-07 View Status Report

![AD-07 View Status Report](images/srs-activity-uc07-en.png)

*Figure 5.8. UC-07 activity diagram; swimlanes: Dormitory Administrator / System.*

#### AD-08: UC-08 Rate Closed Repair

![AD-08 Rate Closed Repair](images/srs-activity-uc08-en.png)

*Figure 5.9. UC-08 activity diagram; swimlanes: Student / System.*

### 5.4 Data Requirements

These are logical information requirements; physical tables, indexes and storage mechanisms belong in the SDD.

| Information | Required contents and rules |
| --- | --- |
| Account | Unique account identity, username, password hash, display name, role, enabled flag and Student room allocation when applicable. No public registration is required. |
| Dormitory and room | Dormitory identity/name and active flag; room identity/number, dormitory association and active flag. Retain referenced locations for existing requests. |
| Issue category | Identity, name and active flag; unavailable categories cannot be selected for new submissions. |
| Repair request | Unique ID, owning Student, original location, category, description, current status, current assignee, current repair result, creation/update/closure times and information sufficient to reject stale actions. |
| Assignment | Request, assigned technician, assigning administrator, assignment time, end time and end reason. At most one active assignment exists per request. |
| History event | Request, actor, event type, timestamp, applicable from/to status, relevant note/result/reason and enough context to distinguish repair attempts. Earlier events are not replaced by later attempts; ordering remains deterministic for equal timestamps. |
| Photo | At most one per request, associated request and uploader, private storage reference, validated content type, size and upload time. No public file URL or local storage path is exposed as authorization. |
| Feedback | Request, owning Student, integer rating, optional comment and submission time; at most one entry per request. |
| Report | Derived current-status counts, including all five statuses. Assignment/history events are not additional requests. |

Store timestamps consistently and display a stated timezone in history views. Preserve Unicode input and the original request/attempt relationships. A failed operation must not create a misleading history event for a change that never committed.

## 6. Acceptance Criteria

The proposal objectives are to record an issue and its history, verify both closure and return/reassignment paths, and protect access. Acceptance uses synthetic accounts for at least two Students, two Maintenance Technicians and one Dormitory Administrator. The following scenarios define the required evidence; they are not completed test results or final Test Plan IDs.

| Scenario | Pass condition | Requirements |
| --- | --- | --- |
| AC-01 Role access | Valid enabled accounts reach the correct workspace; invalid credentials fail; sign-out invalidates the session; disallowed role and record access reveals no protected content. | SRS-F-001–004; SRS-NFR-003 |
| AC-02 Submission and tracking | Valid room/category/description yields one request and submission event; invalid input yields none. The owning Student sees the correct location/status, and another Student cannot read it. | SRS-F-010–015 |
| AC-03 Normal repair path | Submit → assign → start → progress → complete → confirm produces the specified statuses and history, the correct repair location, no active assignment after closure and preserved history. | SRS-F-012–014, 020–025, 030, 032 |
| AC-04 Unresolved repair path | Return the first result with a reason, reassign the same ID, repair again and close. Both attempts and the reason remain visible; the first technician loses access on return/reassignment. | SRS-F-003, 012–014, 020–025, 031–033, 041 |
| AC-05 Stale and competing actions | Duplicate assignment, wrong technician, invalid status, confirm/return race and an old confirmation page after a new repair attempt cannot cause an unauthorized or stale update. Meet the concurrency and rollback checks in SRS-NFR-004. | SRS-F-003, 032; SRS-NFR-004 |
| AC-06 Photos | No-photo submission succeeds. A valid JPEG and PNG at the allowed boundary succeed. Invalid content, an empty file and a file above 5 MiB fail without a usable partial request. Direct retrieval respects ownership/role/current assignment. A forced storage failure cannot expose an orphan photo. | SRS-F-040, 041, 043, 044; SRS-I-003 |
| AC-07 Reports | For a known dataset with counts 2, 1, 1, 1, 1 across the five statuses, show those counts and total 6. Moving the awaiting-confirmation request to pending yields 3, 1, 1, 0, 1 with total still 6. An empty dataset shows five zeros; a data-read failure shows an error, not fabricated zeros. | SRS-F-042 |
| AC-08 Feedback | For delivered F6, first valid feedback on an own closed request succeeds; duplicate/concurrent, other-owner, non-closed and out-of-range submissions fail without overwriting prior feedback. | SRS-F-050, 051 |
| AC-09 Quality and interfaces | Record evidence for every threshold in Section 4.2, browser/Unicode behavior, private file access, restart persistence and reproducible setup. Missing measurements are pending, not passes. | SRS-NFR-001–006; SRS-I-001–005 |

All MUST features and associated criteria must pass before claiming the required delivery is complete. Record F6’s outcome separately under its SHOULD priority; any agreed deferral must be explicit. A baseline or release approval is recorded only after the advisor actually reviews it. Full design and test-case links will be added in the SDD and Test Plan stages.

## 7. Out of Scope

- Native iOS/Android applications and offline operation.
- Payments, live chat, AI diagnosis or automatic assignment.
- Multi-campus administration and external campus-system integrations.
- Public registration, self-service password recovery, in-app account/master-data maintenance; demonstration data are provisioned separately.
- Reopening a CLOSED request, automatic closure, request cancellation, post-submission photo replacement, multi-photo galleries and report exports/date-filter analytics.
- Production deployment or processing real institutional records as part of the assessed local demonstration.

These exclusions refine the six presented features without removing F5. Any later expansion must be traced from an agreed scope change through this SRS and its Traceability Record.
