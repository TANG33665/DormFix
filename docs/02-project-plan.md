---
title: "DormFix - Project Plan"
---

| | |
| --- | --- |
| **System Name** | DormFix – Dormitory Maintenance Request and Progress Tracking Web System |
| **Prepared by** | Tang Shicheng (662115557) |
| **Project Advisor** | Asst. Prof. Parinya Suwansrikham |
| **Date** | 11-12-2026 |
| **Version** | 0.1.0 |

# 1. Introduction

## 1.1 Purpose

This plan defines the scope, deliverables, responsibilities, quality checks and schedule for DormFix, an SE499 Capstone project. It uses the current prototype as the starting point for completing the remaining features and preparing the system for review.

## 1.2 Project Overview

DormFix is a browser-based system for managing maintenance requests at one campus. Students report dormitory issues and follow their requests, dormitory administrators assign repairs, and maintenance staff record progress and results. A shared request history lets each authorized user see what happened and what action is next.

As of 11 December 2026, the Java 21 and Spring Boot prototype runs locally with MySQL. The core workflow from submission to student confirmation and closure has been demonstrated with synthetic test data. The prototype also supports progress notes, returning an unresolved repair for reassignment, and rating a closed repair. Photo uploads, administrator maintenance of dormitory and category records, summary reporting, and formal acceptance testing are planned work.

## 1.3 Project Scope

- **Sign-in and access by role.** Students access their own requests, administrators handle the repair queue, and maintenance staff work on requests assigned to them.
- **Student requests.** Submit a room-based issue with a category and description, follow its history, confirm and close a repair, or return an unresolved issue with a reason. Students can optionally rate a closed repair. Attaching an optional photo is planned.
- **Administrator workflow.** Review new or returned requests and assign them to a technician. Maintain dormitory information and issue categories and view summary reports in a later increment.
- **Maintenance staff workflow.** View assigned requests, start repairs, save progress notes and record the repair result for student confirmation.
- **Platform and limits.** Deliver a web application for one campus, with desktop and mobile browser support. Native apps, live chat, payments, external API integration and AI features are outside the scope.

# 2. Project Deliverables (Work Products)

| **Deliverable** | **Contents** |
| --- | --- |
| Project Proposal | Project motivation, users, scope, initial architecture and proposed milestones. |
| Project Management Plan (PMP) | Scope, responsibilities, schedule, quality procedures and version control. |
| Software Requirements Specification (SRS) | Requirements, use cases, role permissions, lifecycle rules and acceptance criteria. |
| Software Design Document (SDD) | Application architecture, database design, key interfaces and request lifecycle. |
| Software Test Plan & Test Record | Test scenarios, expected results, actual results, defects and retest evidence. |
| Traceability Record | Links from SRS requirement IDs to design elements, implementation changes and test cases. |
| Final Software Product | Source code, runnable application, schema scripts, synthetic demo data, setup instructions and user guide. |

# 3. Management Procedures

## 3.1 Project Team & Roles

- **S1 – Tang Shicheng.** Owns the requirements, design, implementation, database, testing, documentation and presentation.
- **AD – Asst. Prof. Parinya Suwansrikham.** Reviews major deliverables and advises on project scope, priorities and milestones.

## 3.2 Monitoring and Controlling

- **Meeting schedule.** Request advisor reviews around the major deliverables and confirm meeting dates with the advisor. Bring a short summary of completed work, open issues and decisions needed.
- **Development life cycle.** Use an iterative and incremental approach. Build on the core prototype, complete the remaining scope in small increments and run relevant tests after each change.
- **Progress tracking.** Keep tasks and defects in GitHub Issues. Record advisor feedback, update affected requirements and milestones when the scope changes, and use synthetic records when demonstrating the system.

# 4. Quality Standards

The project uses ISO/IEC 29110 as a guide for the Project Management and Software Implementation processes for Very Small Entities.

1. **Project Management (PM).** Track deliverables, milestone dates, decisions and changes. Review progress with the advisor and record the outcome of each milestone.
2. **Software Implementation (SI).** Link requirements to the design and test cases. Verify both repair paths in MySQL: submission through closure and rating, and return followed by reassignment and closure. Test role permissions, access to another student's records, invalid status changes, mobile layouts, photo access, and report totals against known test data. Record expected and actual results and retest defects after fixes.

# 5. Software Configuration Management

## 5.1 Naming Conventions

Use the course format `ProjectName-DeliverableName_ver-x.y.z.Extension` for exported reports. The Word export of this draft is named `DormFix-Project_plan_ver-0.1.0.docx`. The Markdown source uses the course repository filename `docs/02-project-plan.md`.

## 5.2 Project Repository

- **Document storage.** Keep the master Markdown deliverables in the repository's `docs/` directory. Export the reviewed version with the CAMT Word reference template for submission as required.
- **Version control.** Use Git and the [DormFix GitHub repository](https://github.com/TANG33665/DormFix). Commit related changes together with clear messages, reference requirement IDs when available, and tag submitted versions. Keep credentials and personal dormitory records out of Git.

# 6. Project Schedule & Milestones

Table 6.1 updates the phases in Proposal §3.8 to reflect the existing prototype and the SE499 submission dates. Durations are inclusive calendar days. Overlapping work is planned for documentation, feature development and testing. S1 owns each milestone and AD reviews deliverables at agreed checkpoints.

| **Tasks** | **Start Date** | **End Date** | **Duration** | **Responsibility** |
| --- | --- | --- | --- | --- |
| Prepare the Project Proposal | 01-12-2026 | 08-12-2026 | 8 days | S1 |
| Gather requirements and review the user workflow | 04-12-2026 | 17-12-2026 | 14 days | S1 |
| Prepare and submit the Project Plan | 11-12-2026 | 18-12-2026 | 8 days | S1 |
| Document use cases, permissions and acceptance criteria (SRS) | 18-12-2026 | 30-12-2026 | 13 days | S1 |
| Document interface, application and data design (SDD) | 18-12-2026 | 15-01-2027 | 29 days | S1 |
| Refine sign-in, repair intake and assignment, including planned photo support | 01-01-2027 | 17-01-2027 | 17 days | S1 |
| Refine repair updates and feedback, and implement configuration and reports | 18-01-2027 | 31-01-2027 | 14 days | S1 |
| Run integration and acceptance tests and submit the Test Plan and Test Record | 18-01-2027 | 05-02-2027 | 19 days | S1 |
| Retest fixes, update traceability and prepare the runnable demo | 06-02-2027 | 21-02-2027 | 16 days | S1 |
| Finalize documentation and deliver the final progress presentation | 22-02-2027 | 26-02-2027 | 5 days | S1 |

The Traceability Record is maintained throughout the project. Its formal submission date will follow the course announcement.

## AI Use Statement

ChatGPT assisted in drafting and organizing this Project Plan using the SE499 template, the DormFix proposal and the current project records.
