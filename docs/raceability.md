# DormFix - Traceability Record

**Version:** v0.1.1 (Draft)  
**Date:** 25-12-2026  
**Prepared by:** Tang Shicheng (662115557)  
**Project Advisor:** Asst. Prof. Parinya Suwansrikham

## Document History

| Document | History | Status | Date | Prepared by | Reviewer |
| --- | --- | --- | --- | --- | --- |
| TR_v0.1.1 | Revise the local v0.1.0 draft for SRS_v0.1.1 and the teacher-feedback-revised proposal: map six features, all functional requirements, UC-01–UC-08 and AD-01–AD-08; explain authentication preconditions and cross-cutting requirements. | U | 25-12-2026 | S1 | - |

**Responsible persons:** S1 = Tang Shicheng; S2 = -; AD = Asst. Prof. Parinya Suwansrikham (in Document History only; elsewhere AD means Activity Diagram).  
**Status:** C = Create; R = Reviewed by advisor; U = Update; D = Delete.  
**Version convention:** X = external release; Y = tested/approved stage; Z = internal revision. This is a draft paired with SRS_v0.1.1, not an advisor-approved baseline. The predecessor’s review history is not asserted.

## 1. Introduction

This document records the forward links from the six product features in the teacher-feedback-revised DormFix proposal presentation to requirements, use cases and activity diagrams. It supports completeness checking and change-impact analysis. A link means that the linked specification addresses the feature; it does not mean the feature is implemented or has passed testing.

Traceability chain: **Feature → URS → SRS → Use Case (UC) → Activity Diagram (AD)**

| ID | Meaning | Source |
| --- | --- | --- |
| FE-01–FE-06 | Feature IDs defined here, matching presentation F1–F6 in the same order. | DormFix_SE499_Proposal_Feedback_Revised.pptx, dated 18 December 2026, slide 5; scope/context in slides 3, 6–10. |
| URS-01–URS-13 | User requirements. | [SRS_v0.1.1](03-srs.md), Section 3. |
| SRS-F, SRS-NFR, SRS-I | Functional, non-functional and interface requirements. | [SRS_v0.1.1](03-srs.md), Section 4. |
| UC-01–UC-08 | Use cases. | [SRS_v0.1.1](03-srs.md), Section 5.2. |
| AD-01–AD-08 | Activity diagrams, numbered to match use cases. | [SRS_v0.1.1](03-srs.md), Section 5.3 and its linked images. |

A “-” means that no separate linked item is defined, with the reason explained below. Software design elements and test-case IDs will be added after the SDD and Test Plan are prepared. The acceptance scenarios in SRS Section 6 are requirements-stage criteria, not a fabricated execution record.

## 2. Forward Traceability: Feature → URS → SRS → UC → AD

| Feature | Feature Name | Users | URS | SRS | UC | AD |
| --- | --- | --- | --- | --- | --- | --- |
| FE-01 | Role-based sign-in (MUST) | Student, Dormitory Administrator, Maintenance Technician | URS-01 | SRS-F-001, SRS-F-002, SRS-F-003, SRS-F-004, SRS-NFR-003, SRS-I-001, SRS-I-004 | - | - |
| FE-02 | Submit and track (MUST) | Student | URS-02, URS-03, URS-12 | SRS-F-010, SRS-F-011, SRS-F-012, SRS-F-013, SRS-F-014, SRS-F-015, SRS-NFR-001, SRS-NFR-002, SRS-NFR-004, SRS-NFR-005, SRS-NFR-006, SRS-I-001, SRS-I-002, SRS-I-004, SRS-I-005 | UC-01, UC-02 | AD-01, AD-02 |
| FE-03 | Assign and repair (MUST) | Dormitory Administrator, Maintenance Technician | URS-04, URS-05, URS-12 | SRS-F-012, SRS-F-013, SRS-F-014, SRS-F-020, SRS-F-021, SRS-F-022, SRS-F-023, SRS-F-024, SRS-F-025, SRS-F-032, SRS-NFR-001, SRS-NFR-003, SRS-NFR-004, SRS-NFR-005, SRS-NFR-006, SRS-I-001, SRS-I-002, SRS-I-004, SRS-I-005 | UC-03, UC-04 | AD-03, AD-04 |
| FE-04 | Confirm or return (MUST) | Student, Dormitory Administrator | URS-06, URS-07, URS-12 | SRS-F-012, SRS-F-013, SRS-F-030, SRS-F-031, SRS-F-032, SRS-F-033, SRS-NFR-003, SRS-NFR-004, SRS-I-002, SRS-I-004, SRS-I-005 | UC-02, UC-03, UC-05, UC-06 | AD-02, AD-03, AD-05, AD-06 |
| FE-05 | Photos and reports (MUST) | Student, Dormitory Administrator, Maintenance Technician | URS-08, URS-09, URS-10 | SRS-F-040, SRS-F-041, SRS-F-042, SRS-F-043, SRS-F-044, SRS-NFR-001, SRS-NFR-003, SRS-NFR-004, SRS-NFR-005, SRS-I-001, SRS-I-002, SRS-I-003, SRS-I-004 | UC-01, UC-02, UC-03, UC-04, UC-07 | AD-01, AD-02, AD-03, AD-04, AD-07 |
| FE-06 | Feedback (SHOULD) | Student | URS-11 | SRS-F-050, SRS-F-051, SRS-NFR-003, SRS-NFR-004, SRS-I-002, SRS-I-004, SRS-I-005 | UC-08 | AD-08 |

**FE-01 and authentication:** Login is deliberately a precondition rather than a separate use case, following the course template. Therefore FE-01 has “-” in UC/AD rather than a nonexistent login diagram. SRS-F-001–004 are verified through authentication/access scenarios (AC-01); SRS-F-003 also applies across UC-01–UC-08. Role names are identical to those in the SRS.

**General user requirement:** URS-13 comes from the responsive-browser scope on slide 7 rather than an additional numbered feature. It is supported by SRS-NFR-002 and SRS-NFR-005 and applies across UC-01–UC-08 / AD-01–AD-08.

**Shared history and integrity:** URS-12 and SRS-F-012–014 support more than one feature because all repair attempts share the same request record. SRS-F-032 applies to all state-changing operations, not only the rows in which it is explicitly repeated. SRS-NFR-003, SRS-NFR-004 and SRS-NFR-006 are cross-cutting; row entries identify their principal feature associations rather than restricting their application.

**F5 remains required:** Its upload, authorized viewing and status-report requirements map to UC-01–UC-04 and UC-07. The source presentation says F5 was planned; no completion claim is implied by these links. F6 retains the proposal’s SHOULD priority even though feedback code already exists.

When any requirement changes, review its entire feature row, the linked UC text and AD, update both document versions and history entries, and later update related design/tests. Do not create advisor approval or baseline tags until approval has actually occurred.
