# Universal Document Generation & Management System (UDGMS)
## Master Project Documentation

| Attribute | Value |
|---|---|
| Organization | Complex Innovators |
| Project Name | Universal Document Generation & Management System (UDGMS) |
| Document Type | Complete Master Project Documentation |
| Project Status | **Proposed – Development Not Started** |
| Document Version | 0.1 (Draft for stakeholder review) |
| Language | Professional English |
| Implementation Status | Nothing is implemented. Every feature in this document is *proposed*. |
| Approval Status | **Pending** – no stakeholder approval has been obtained |

> **Completeness notice:** This file is a first consolidated draft. Appendix A (Section 46) lists exactly which parts are fully specified, which are condensed, and which are not yet written. Please read it before using this document for estimation.

---

# 2. Document Control

| Field | Value |
|---|---|
| Document ID | CI-UDGMS-MPD-001 |
| Owner | To be nominated by Complex Innovators (pending) |
| Reviewers | Technical Lead, Architect, QA Lead, Business Sponsor (pending nomination) |
| Classification | Internal – Confidential |
| Related artifacts | None approved yet |
| Reference images | Two structure images were referenced in the brief but were **not available** when this draft was produced. Structures in Sections 18–19 follow the folder trees written in the brief. They must be reconciled with the images and the existing DineMaster project. |

# 3. Version History

| Version | Date | Author | Description | Approval |
|---|---|---|---|---|
| 0.1 | 2026-12-09 | Hrushikesh Kapse | Initial master draft | Pending |

# 4. Table of Contents

1. Cover Page
2. Document Control
3. Version History
4. Table of Contents
5. Executive Summary
6. Project Overview
7. Problem Statement
8. Proposed Solution
9. Business Objectives
10. Target Customers
11. Project Scope
12. Business Requirement Document
13. Software Requirement Specification
14. Functional Requirement Document
15. Non-Functional Requirements
16. Complete Document Category and Type Catalog
17. Technology Stack
18. Frontend Folder Structure
19. Backend Folder Structure
20. System Architecture
21. High-Level Design
22. Low-Level Design
23. User Roles and Permissions
24. Complete Module Specifications M01–M25
25. Dynamic Template Architecture
26. Dynamic Form Architecture
27. Document Generation Architecture
28. Complete Business Workflows
29. Document Lifecycle and State Management
30. Database Design
31. Data Dictionary
32. REST API Documentation
33. UI/UX Documentation
34. Security Architecture
35. Testing and QA Documentation
36. Deployment and DevOps
37. Development Roadmap
38. Requirement Traceability Matrix
39. Risk Management
40. Acceptance Criteria
41. Future Enhancements
42. Project Handover
43. Project Sign-off
44. Assumptions and Pending Decisions
45. Glossary
46. Appendices (including Appendix A – Completeness Status)

*Note: Section 1 (Cover Page) is the title block above. Headings below use the same numbers as this list.*

---

# 5. Executive Summary

UDGMS is a proposed configuration-driven platform for creating, generating, editing, approving, signing, exporting, storing, sharing and verifying documents across industries. Instead of building one hardcoded screen per document, the platform stores document categories, types, templates, fields, validation rules, calculations and workflows as **metadata**. Flutter renders forms from that metadata and a Spring Boot modular monolith generates documents from it.

Key points:

- Ten initial categories and roughly 190 document types (Section 16).
- Two generation modes: template-based (core, no AI needed) and AI-assisted (optional, human-reviewed).
- 25 modules (Section 24) delivered over six phases (Section 37).
- Stack: Flutter/Dart frontend, Java/Spring Boot/Maven backend, PostgreSQL proposed. Versions and hosting are pending confirmation against the in-house project.
- Generated documents are drafts. The platform makes no claim of legal, tax or regulatory compliance and must never produce documents that imitate government or other authorities.

# 6. Project Overview

| Item | Description |
|---|---|
| Product vision | One reusable document engine for businesses, institutions, professionals and individuals |
| Core idea | New document types are added by configuration, not by code release, when existing engines suffice |
| Delivery model | Single-tenant-aware SaaS-capable modular monolith |
| MVP platforms | Web and Android (proposed). iOS and Windows are later; see Section 17 |
| Core principle | The system works fully without AI |

# 7. Problem Statement

1. Organizations produce HR, finance, legal and operational documents manually in word processors, causing inconsistent formatting, wrong data and slow turnaround.
2. Single-purpose tools cover one document class (invoices, resumes) and cannot be extended by non-developers.
3. Approvals, signatures and version history are tracked by email, leaving weak audit trails.
4. Bulk issuance (offer letters, certificates) is repetitive and error-prone.
5. Multilingual output (English, Hindi, Marathi) is hard to render consistently.
6. Documents are stored without access control, retention policy or verification.

# 8. Proposed Solution

| Capability | Approach |
|---|---|
| Dynamic catalog | Categories, types, fields and templates stored as versioned metadata |
| Dynamic forms | Flutter renders any form from a field schema |
| Generation | Safe expression evaluation, placeholder mapping, numbering, rendering to PDF/DOCX/HTML |
| Workflow | Configurable approval and signature engines |
| Governance | RBAC, tenant isolation, audit trail, versioning, immutable finalized documents |
| Scale | Background jobs for bulk generation and exports |
| AI | Pluggable provider abstraction, structured output validation, mandatory human review |

# 9. Business Objectives

## 9.1 Objectives, outcomes and KPIs

All targets are **proposed** and need stakeholder approval.

| ID | Objective | Expected outcome | Proposed KPI | Proposed target |
|---|---|---|---|---|
| BO-01 | Centralized document generation | One platform for all document classes | Share of document types served by the engine | ≥ 90% of catalog |
| BO-02 | Reduce manual documentation work | Less drafting time | Avg. time to produce a standard letter | ≥ 70% reduction vs. baseline (baseline to be measured) |
| BO-03 | Automated preparation | Pre-filled, validated documents | Documents generated without manual re-keying | ≥ 80% |
| BO-04 | Standardized templates | Uniform branding | Documents using approved templates | ≥ 95% |
| BO-05 | Dynamic categories and types | No-release extensibility | New type published without deployment | 100% where engine capability suffices |
| BO-06 | Dynamic templates | Self-service design | Median time to publish a simple template | ≤ 2 hours |
| BO-07 | Automatic form generation | No hardcoded forms | Hardcoded document forms in Flutter | 0 |
| BO-08 | Reusable engines | Shared services | Engines reused across categories | 15 engines |
| BO-09 | Multi-industry support | Wide market | Categories live | 10 |
| BO-10 | Multi-organization support | Isolated tenants | Cross-tenant leakage defects | 0 |
| BO-11 | Individual user support | Personal workspace | Personal workspace activation | Supported |
| BO-12 | Organization branding | Consistent identity | Branded exports | 100% where profile set |
| BO-13 | Bulk generation | Fast batch issuance | 500-record batch completion | ≤ 15 min (proposed) |
| BO-14 | Multilingual output | English, Hindi, Marathi | Rendering defects in Devanagari | 0 critical |
| BO-15 | Approval automation | Fewer email chains | Approval cycle time | ≥ 40% reduction |
| BO-16 | Electronic signature | Digital collection | Signature completion rate | ≥ 90% within SLA |
| BO-17 | Version management | Full history | Finalized docs with intact version chain | 100% |
| BO-18 | Secure storage | Controlled access | Unauthorized access incidents | 0 |
| BO-19 | Sharing and verification | Trustworthy sharing | Verification success via QR | ≥ 99% |
| BO-20 | Multiple export formats | Interoperability | Formats supported | PDF, DOCX, HTML, XLSX (suitable), ZIP |
| BO-21 | Confidentiality and security | Protected data | Critical vulnerabilities at release | 0 |
| BO-22 | Scalability and maintainability | Sustainable growth | Module coupling violations | 0 circular dependencies |
| BO-23 | Future SaaS commercialization | Revenue path | Subscription module readiness | Phase 5 |

## 9.2 Business benefits

Lower operational cost, faster turnaround, fewer errors, auditability, brand consistency, reduced developer dependency for new document types, and a path to subscription revenue.

# 10. Target Customers

## 10.1 Customer profiles

| Segment | Business problem | Key use cases | Required features | Expected benefit |
|---|---|---|---|---|
| Small and medium businesses | No dedicated admin staff; ad-hoc documents | Quotations, invoices, offer letters | Templates, branding, PDF export | Professional output in minutes |
| Corporate organizations | Inconsistent departmental formats | Policies, memos, reports | Governance, approvals, versioning | Standardization |
| HR departments | High-volume letters | Offer, experience, relieving letters | Bulk generation, approvals, signatures | Faster onboarding and exits |
| Finance and accounting | Calculation and numbering errors | Invoices, vouchers, statements | Calculation engine, numbering, rounding | Accuracy and traceability |
| IT and software companies | Heavy technical documentation | BRD, SRS, test plans, release notes | Structured sections, code blocks, diagrams | Consistent engineering documents |
| Educational institutions | Mass certificates, fraud risk | Bonafide, completion certificates | Bulk, QR verification, issuer controls | Verifiable credentials |
| Legal professionals | Repetitive drafting, review needs | NDAs, agreements | Clause libraries, review gates | Faster drafting with review |
| Freelancers | No templates, limited time | Proposals, invoices, agreements | Simple templates, e-sign | Credibility |
| Consultants | Many client documents | Proposals, SOWs, reports | Branding, versioning | Repeatable delivery |
| Individual users | Need occasional documents | Resume, leave application | Personal workspace, free tier | Easy access |
| Government-related service providers | Many declaration drafts | Declarations, applications | Draft-only controls, checklists | Prepared drafts |
| Enterprise organizations | Scale, SSO, compliance | All classes | Tenant isolation, audit, API | Governed platform |

## 10.2 Target customer matrix

| Segment | Volume | Customization need | Approval/Sign need | Price sensitivity | Initial priority |
|---|---|---|---|---|---|
| SMB | Medium | Medium | Low | High | **High** |
| Corporate | High | High | High | Low | Medium |
| HR departments | High | Medium | High | Medium | **High** |
| Finance | High | High | Medium | Medium | **High** |
| IT / software | Medium | High | Medium | Medium | **High** (in-house dogfooding) |
| Education | Very high | Low | Medium | High | Medium |
| Legal | Low | High | High | Low | Medium |
| Freelancers | Low | Low | Low | Very high | Medium |
| Consultants | Low | Medium | Low | Medium | Medium |
| Individuals | Low | Low | None | Very high | Low |
| Gov-related | Medium | Medium | Medium | Medium | Low |
| Enterprise | Very high | Very high | Very high | Low | Later |

**Recommended initial segments (proposed):** SMBs, HR departments, finance teams and IT/software companies. Complex Innovators can use IT documents internally as a first adopter. Education and enterprise follow once bulk, verification and SSO mature.

# 11. Project Scope

## 11.1 In scope by release tier

| Tier | Capabilities |
|---|---|
| **MVP** (Phases 1–2) | Auth, organizations, workspaces, users, roles; dynamic categories/types; templates; basic template builder; form builder; validation and calculation engines; generation; editor; preview; PDF and DOCX export; storage; essential audit |
| **Advanced** (Phase 3) | Advanced builder, bulk generation, branding, multilingual, versioning, search, HTML/XLSX/ZIP export |
| **Enterprise** (Phase 4) | Approval, e-signature, secure sharing, notifications, verification, advanced audit |
| **Optional / commercial** (Phase 5) | AI generation, analytics, subscription and billing, integrations |
| **Production** (Phase 6) | Hardening, UAT, deployment, handover |

## 11.2 Out of scope for the initial release

Real-time co-editing, OCR, repository analysis, ERP/CRM/HRMS connectors, public marketplace, white-label, SSO, offline sync (see Section 41). Certificate-based digital signing is an optional integration, not core.

## 11.3 Platform scope

| Platform | Status |
|---|---|
| Web | MVP |
| Android | MVP (proposed) |
| iOS | Phase 3+ (pending confirmation) |
| Windows | Phase 3+ (pending confirmation) |
| macOS / Linux | Not planned; folders exist only from the Flutter scaffold |

## 11.4 Standing constraints

- Generated documents are user-created drafts. The platform does not guarantee legal or tax validity.
- Government-related documents must never imitate official issuance.
- Nothing in this document records implemented features, test results or approvals.

---

# 12. Business Requirement Document

| ID | Business requirement | Objective | Priority |
|---|---|---|---|
| BR-01 | Users generate documents from published templates through guided forms | BO-01, BO-03 | Must |
| BR-02 | Authorized admins create categories, types, templates and fields without code release | BO-05, BO-06, BO-07 | Must |
| BR-03 | Organizations are isolated from one another | BO-10, BO-21 | Must |
| BR-04 | Individuals can work in a personal workspace | BO-11 | Should |
| BR-05 | Organizations apply branding to documents | BO-12 | Should |
| BR-06 | Users generate many documents from one spreadsheet | BO-13 | Should |
| BR-07 | Documents render in English, Hindi and Marathi | BO-14 | Should |
| BR-08 | Documents can pass approval chains | BO-15 | Should |
| BR-09 | Documents can be signed electronically | BO-16 | Should |
| BR-10 | Every document has a version history; finalized documents are immutable | BO-17 | Must |
| BR-11 | Documents are stored securely with retention rules | BO-18 | Must |
| BR-12 | Finalized documents can be shared and verified | BO-19 | Should |
| BR-13 | Documents export to PDF, DOCX, HTML, XLSX and ZIP | BO-20 | Must (PDF, DOCX) |
| BR-14 | All significant actions are audited | BO-21 | Must |
| BR-15 | Financial documents compute totals, tax and rounding configurably | BO-03 | Must |
| BR-16 | AI assistance is optional, reviewed by humans and cost-controlled | BO-02 | Could |
| BR-17 | Plans, quotas and billing can be configured | BO-23 | Could |

**Business assumptions:** Customers accept responsibility for legal review of generated content; initial deployment is cloud-hosted using in-house infrastructure where confirmed.

# 13. Software Requirement Specification

## 13.1 System overview

A Flutter client communicates over HTTPS REST (`/api/v1/`) with a Spring Boot modular monolith backed by PostgreSQL and an approved file store. Background workers inside the monolith process generation, bulk and export jobs.

## 13.2 System interfaces

| Interface | Direction | Notes |
|---|---|---|
| Flutter ↔ REST API | JSON over HTTPS | JWT bearer authentication |
| Backend ↔ PostgreSQL | JDBC/JPA | Flyway migrations |
| Backend ↔ File storage | Storage adapter | Local, S3-compatible or approved store (pending) |
| Backend ↔ Email provider | SMTP/API | Provider pending |
| Backend ↔ AI provider | HTTPS | Optional; abstraction layer |
| Backend ↔ Payment gateway | HTTPS | Optional; Phase 5 |
| Backend ↔ Signing provider | HTTPS | Optional certificate-based signing |

## 13.3 Constraints

Flutter and Spring Boot are mandatory; replacement frameworks are prohibited. Package-by-feature layout is required. Entities are never exposed through APIs. Modules do not access one another's repositories.

## 13.4 Assumptions and dependencies

Pending items are tracked in Section 44.

## 13.5 System-level functional requirements

| ID | Requirement |
|---|---|
| SRS-01 | The system shall store category, type, field, template and workflow definitions as versioned metadata |
| SRS-02 | The client shall render input forms solely from backend-provided schema |
| SRS-03 | Expressions shall be evaluated in a restricted sandbox without arbitrary code execution |
| SRS-04 | Published template versions shall be immutable |
| SRS-05 | Finalized document versions shall be immutable |
| SRS-06 | Every tenant-owned table shall carry an organization identifier enforced in all queries |
| SRS-07 | Long-running operations shall run as asynchronous jobs with pollable status |
| SRS-08 | Document numbers shall be allocated atomically without duplicates |
| SRS-09 | The core platform shall operate with AI disabled |
| SRS-10 | Every state-changing action shall emit an audit event |

# 14. Functional Requirement Document

Functional requirements use the pattern `FR-Mxx-nn`. The consolidated set is defined per module in Section 24, which also lists tables, endpoints and tests for each module. Summary of counts:

| Module group | Modules | FR range |
|---|---|---|
| Identity and tenancy | M01–M03 | FR-M01-01 … FR-M03-nn |
| Catalog and templates | M04–M08 | FR-M04-01 … FR-M08-nn |
| Generation | M09–M12 | FR-M09-01 … FR-M12-nn |
| Presentation | M13–M14 | FR-M13-01 … FR-M14-nn |
| Workflow and compliance | M15–M16, M19–M20 | FR-M15-01 … FR-M20-nn |
| Output and storage | M17–M18 | FR-M17-01 … FR-M18-nn |
| Platform services | M21–M25 | FR-M21-01 … FR-M25-nn |

# 15. Non-Functional Requirements

All targets are **proposed and require stakeholder approval**.

| ID | Area | Requirement | Measurement method | Threshold |
|---|---|---|---|---|
| NFR-01 | Performance | API p95 latency for non-generation reads | Load test | ≤ 500 ms at 100 concurrent users |
| NFR-02 | Performance | Single-document PDF generation (≤ 5 pages) | Performance test | p95 ≤ 5 s |
| NFR-03 | Bulk capacity | 500-record batch completion | Load test | ≤ 15 min |
| NFR-04 | Concurrency | Concurrent generation jobs | Load test | ≥ 50 |
| NFR-05 | Scalability | Horizontal scaling of stateless backend | Deployment test | 2+ instances without session affinity |
| NFR-06 | Availability | Monthly uptime (production) | Monitoring | ≥ 99.5% (needs approval) |
| NFR-07 | Reliability | Job retry with idempotency | Integration test | No duplicate documents or numbers |
| NFR-08 | Maintainability | Module cycle-free; coverage | Static analysis, CI | 0 cycles; ≥ 70% service-layer coverage |
| NFR-09 | Extensibility | New document type by configuration | UAT | No code release for supported capabilities |
| NFR-10 | Security | OWASP ASVS-aligned checklist | Security test | No open critical/high defects at release |
| NFR-11 | Accessibility | WCAG 2.1 AA target for web | Audit | Pass key flows |
| NFR-12 | Usability | New user generates first document | UAT | ≤ 10 min |
| NFR-13 | Portability | Run on Docker; Postgres | Deployment test | Environment-independent build |
| NFR-14 | Browser compatibility | Current Chrome, Edge, Firefox, Safari | Cross-browser test | Core flows pass |
| NFR-15 | Mobile compatibility | Android versions (to confirm) | Device test | Core flows pass |
| NFR-16 | Multilingual | Devanagari shaping in PDF/DOCX/HTML | Visual regression | 0 critical defects |
| NFR-17 | Rendering accuracy | Template-to-PDF layout fidelity | Visual regression | Within agreed tolerance |
| NFR-18 | Storage | Per-plan storage quota | Config test | Enforced |
| NFR-19 | Backup/recovery | RPO / RTO | DR drill | RPO ≤ 24 h, RTO ≤ 8 h (proposed) |
| NFR-20 | Monitoring and logging | Health, metrics, centralized logs | Ops review | Alerts on error-rate and job backlog |
| NFR-21 | Disaster recovery | Restore from backup | DR drill | Quarterly (proposed) |

---

# 16. Complete Document Category and Type Catalog

## 16.1 How to read this catalog

Every document type has an entry with code, name, category, key required fields and policy defaults. To avoid repeating identical text 190 times, each category first defines a **Category Baseline Specification** (purpose, target users, common fields, validation, numbering, branding, languages, export, acceptance criteria). Per-type tables then add the type-specific required fields, approval, signature and confidentiality classification. A type's full specification is the baseline plus its row.

Legend – Approval: N = none, O = optional, R = required. Signature: N / O / R. Confidentiality: P = Public, I = Internal, C = Confidential, S = Strictly confidential.

**Global rules for all types**

| Rule | Description |
|---|---|
| Field data types | text, textarea, richtext, number, decimal, currency, percentage, email, phone, date, time, datetime, dropdown, multiselect, radio, checkbox, boolean, file, image, signature, address, table, calculated |
| Common validation | Required-field check, type/format check, length bounds, date-order checks, enumerated values, cross-field rules |
| Languages | English, Hindi, Marathi (subject to template translation availability) |
| Export | PDF, DOCX, HTML; XLSX only where tabular; ZIP for bulk |
| Numbering | Configurable pattern, e.g. `{ORG}/{TYPECODE}/{FY}/{SEQ:5}`; allocation stage configurable |
| Branding | Logo, letterhead, colors, fonts, header/footer from branding profile |
| Acceptance (generic) | Form renders from metadata; validation errors shown; document generates; preview matches export; audit events written |

## 16.2 Category HR – Baseline

- **Purpose:** Employment lifecycle correspondence.
- **Target users:** HR executives, managers, employees.
- **Common required fields:** employee full name, employee ID (optional pre-join), designation, department, issue date, issuer name and designation, organization.
- **Common optional fields:** manager, work location, notes.
- **Validation:** Dates in logical order; salary values positive; employee identity fields mandatory.
- **Default confidentiality:** C. **Approval:** R for offer, termination, warning; O otherwise. **Signature:** authorized signatory.

| Code | Document type | Type-specific required fields | Appr | Sign | Conf |
|---|---|---|---|---|---|
| HR-001 | Offer Letter | candidate name, position, CTC breakdown (calculated), joining date, offer validity, reporting manager | R | R | C |
| HR-002 | Appointment Letter | employee, designation, effective date, probation period, salary structure | R | R | C |
| HR-003 | Joining Letter | employee, joining date, location, reporting person, documents list | O | O | C |
| HR-004 | Employment Agreement | parties, term, duties, compensation, notice period, jurisdiction | R | R | S |
| HR-005 | Experience Letter | employee, tenure start/end, designation(s), conduct statement | R | R | C |
| HR-006 | Relieving Letter | employee, last working day, resignation date, clearance confirmation | R | R | C |
| HR-007 | Internship Offer Letter | intern, role, duration, stipend, start date | O | R | C |
| HR-008 | Internship Completion Letter | intern, period, role, performance remark | O | R | C |
| HR-009 | Promotion Letter | employee, old/new designation, effective date, revised pay | R | R | C |
| HR-010 | Increment Letter | employee, effective date, old/new pay (calculated increase) | R | R | S |
| HR-011 | Salary Revision Letter | employee, revision date, component table, total | R | R | S |
| HR-012 | Warning Letter | employee, incident date, policy violated, description, corrective action | R | R | S |
| HR-013 | Termination Letter | employee, termination date, reason, notice/settlement terms | R | R | S |
| HR-014 | Employee Confirmation Letter | employee, confirmation date, probation end | O | R | C |
| HR-015 | Employee Transfer Letter | employee, from/to location, effective date | R | R | C |
| HR-016 | Resignation Acceptance Letter | employee, resignation date, last working day | O | R | C |
| HR-017 | No Objection Certificate | employee, purpose, validity | R | R | C |
| HR-018 | Employee Declaration | employee, declaration text, date | N | R | C |
| HR-019 | Employment Verification Letter | employee, designation, tenure, requesting party | R | R | C |
| HR-020 | Salary Certificate | employee, designation, salary components, purpose | R | R | S |

## 16.3 Category BUS – Business Baseline

- **Purpose:** Commercial transactions and proposals. **Target users:** sales, procurement, operations.
- **Common required fields:** party names, reference number, date, line items or scope, terms.
- **Calculations:** subtotals, tax and totals where line items exist.
- **Default confidentiality:** I; agreements C.

| Code | Document type | Type-specific required fields | Appr | Sign | Conf |
|---|---|---|---|---|---|
| BUS-001 | Quotation | customer, validity, line items, discount, tax | O | O | I |
| BUS-002 | Business Proposal | client, problem, solution, pricing, timeline | O | O | C |
| BUS-003 | Purchase Order | vendor, delivery address, items, payment terms | R | R | I |
| BUS-004 | Sales Order | customer, items, delivery date, payment terms | O | O | I |
| BUS-005 | Work Order | assignee, scope, start/end date, rate | R | R | I |
| BUS-006 | Delivery Challan | consignee, items, quantity, transport details | N | O | I |
| BUS-007 | Proforma Invoice | customer, items, taxes, validity | O | N | I |
| BUS-008 | Request for Quotation | requester, items, response deadline | O | N | I |
| BUS-009 | Request for Proposal | requester, requirements, evaluation criteria, deadline | R | N | I |
| BUS-010 | Business Agreement | parties, scope, term, consideration, jurisdiction | R | R | C |
| BUS-011 | Project Proposal | client, objectives, deliverables, budget | O | O | C |
| BUS-012 | Service Proposal | client, services, fees, SLA | O | O | C |
| BUS-013 | Vendor Registration Form | vendor details, tax ID, bank details, contacts | O | N | C |
| BUS-014 | Client Registration Form | client details, contacts, billing address | O | N | C |
| BUS-015 | Business Confirmation Letter | parties, subject, confirmed terms | O | R | I |

## 16.4 Category FIN – Finance Baseline

- **Purpose:** Billing and accounting records. **Target users:** accountants, finance managers.
- **Common required fields:** issuer and party details, currency, date, line items, tax configuration.
- **Calculation order:** line amount → line discount → subtotal → document discount → taxable value → taxes → rounding → grand total. Currency precision and rounding mode are configurable; decimals use exact decimal arithmetic.
- **Numbering:** gap-aware, unique per series; allocation at finalization by default.
- **Statement:** Generating a financial document does not make it tax-compliant. Users and their advisers are responsible for local rules.

| Code | Document type | Type-specific required fields | Appr | Sign | Conf |
|---|---|---|---|---|---|
| FIN-001 | Invoice | customer, items, taxes, due date, payment terms | O | O | C |
| FIN-002 | Tax Invoice | supplier and customer tax IDs, place of supply, tax lines | O | O | C |
| FIN-003 | Receipt | payer, amount, mode, date | N | O | C |
| FIN-004 | Payment Receipt | payer, invoice reference, amount, mode | N | O | C |
| FIN-005 | Credit Note | original invoice ref, reason, adjusted items | R | O | C |
| FIN-006 | Debit Note | original invoice ref, reason, additional items | R | O | C |
| FIN-007 | Expense Report | employee, period, expense table, total | R | O | C |
| FIN-008 | Payment Voucher | payee, amount, account head, mode | R | R | C |
| FIN-009 | Receipt Voucher | payer, amount, account head, mode | O | R | C |
| FIN-010 | Salary Slip | employee, month, earnings, deductions, net pay | R | O | S |
| FIN-011 | Reimbursement Form | employee, expense items, proof attachments | R | O | C |
| FIN-012 | Financial Statement Template | period, line groups, totals | R | R | C |
| FIN-013 | Budget Report | period, budget vs actual table | R | O | C |
| FIN-014 | Payment Reminder | customer, outstanding invoices, due dates | N | N | C |
| FIN-015 | Outstanding Payment Statement | customer, ledger lines, balance | O | N | C |

## 16.5 Category LEG – Legal Baseline

- **Purpose:** Agreements and consents. **Target users:** legal teams, business owners, freelancers.
- **Common required fields:** parties, effective date, governing jurisdiction, clause set, signatories.
- **Rules:** Templates carry a "not legal advice" notice, jurisdiction-specific clause configuration, and **mandatory review step** before finalization. Approval R, Signature R unless stated.

| Code | Document type | Type-specific required fields | Appr | Sign | Conf |
|---|---|---|---|---|---|
| LEG-001 | Non-Disclosure Agreement | parties, confidential information definition, term, remedies | R | R | S |
| LEG-002 | Rental Agreement | landlord, tenant, property, rent, deposit, term | R | R | C |
| LEG-003 | Service Agreement | provider, client, services, fees, term | R | R | C |
| LEG-004 | Partnership Agreement | partners, capital, profit share, duties, dissolution | R | R | S |
| LEG-005 | Memorandum of Understanding | parties, purpose, responsibilities, validity | R | R | C |
| LEG-006 | Consultancy Agreement | consultant, client, scope, fee, IP clause | R | R | C |
| LEG-007 | Freelance Agreement | freelancer, client, deliverables, payment, IP | R | R | C |
| LEG-008 | Vendor Agreement | vendor, buyer, supply terms, SLA | R | R | C |
| LEG-009 | Confidentiality Agreement | parties, scope, duration | R | R | S |
| LEG-010 | Employment Contract | employer, employee, terms, compensation | R | R | S |
| LEG-011 | Terms and Conditions | entity, product/service, clauses | R | N | P |
| LEG-012 | Privacy Policy Draft | entity, data categories, purposes, contact | R | N | P |
| LEG-013 | Consent Form | subject, purpose, scope, date | O | R | C |
| LEG-014 | Authorization Letter | authorizer, authorized person, scope, validity | O | R | C |
| LEG-015 | Undertaking | undertaker, commitment text, date | O | R | C |

## 16.6 Category EDU – Education Baseline

- **Purpose:** Certificates, records and student communication. **Target users:** registrars, teachers, training providers.
- **Common required fields:** institution, student/participant, course/program, issue date, issuing authority.
- **Controls:** Only **authorized issuers** can finalize; certificate numbers are unique per institution; each certificate carries a QR code resolving to a verification page; issuance and revocation are audited; bulk issuance requires approval.

| Code | Document type | Type-specific required fields | Appr | Sign | Conf |
|---|---|---|---|---|---|
| EDU-001 | Bonafide Certificate | student, program, academic year, purpose | R | R | C |
| EDU-002 | Course Completion Certificate | participant, course, completion date, grade (opt.) | R | R | P |
| EDU-003 | Participation Certificate | participant, event, date | O | R | P |
| EDU-004 | Achievement Certificate | recipient, achievement, date | O | R | P |
| EDU-005 | Training Certificate | trainee, training, duration, hours | R | R | P |
| EDU-006 | Internship Certificate | intern, role, period | R | R | C |
| EDU-007 | Student Admission Form | applicant, guardian, program, previous education | O | N | C |
| EDU-008 | Student ID Card Template | student, ID number, photo, validity | R | N | C |
| EDU-009 | Marksheet Template | student, subjects table, marks, total (calculated), result | R | R | C |
| EDU-010 | Progress Report | student, term, subject remarks | O | O | C |
| EDU-011 | Fee Receipt | student, fee heads, amount, mode, date | N | O | C |
| EDU-012 | Recommendation Letter | recommender, candidate, relationship, assessment | O | R | C |
| EDU-013 | Attendance Certificate | student, period, attendance percentage (calculated) | R | R | C |
| EDU-014 | Transfer Certificate Template | student, last class, reason, date | R | R | C |
| EDU-015 | Character Certificate Template | student, tenure, conduct statement | R | R | C |

## 16.7 Category ITS – IT and Software Baseline

- **Purpose:** Engineering and project documentation. **Target users:** analysts, architects, developers, QA, PMs.
- **Capabilities:** nested headings, tables, code blocks, Mermaid-style diagram blocks (rendered to images), requirement ID tables, reusable section libraries, optional AI drafting.
- **Default confidentiality:** I. Repository and source-code ingestion is an **advanced capability requiring separate approval** and is excluded from the initial release.

| Code | Document type | Type-specific required fields | Appr | Sign | Conf |
|---|---|---|---|---|---|
| ITS-001 | Business Requirement Document | project, objectives, stakeholders, requirements table | O | O | I |
| ITS-002 | Software Requirement Specification | scope, interfaces, functional and non-functional requirements | O | O | I |
| ITS-003 | Functional Requirement Document | modules, use cases, rules | O | N | I |
| ITS-004 | System Architecture Document | context, components, deployment | O | N | I |
| ITS-005 | High-Level Design | architecture, modules, data flow | O | N | I |
| ITS-006 | Low-Level Design | classes, sequences, interfaces | O | N | I |
| ITS-007 | Database Design Document | tables, relationships, indexes | O | N | I |
| ITS-008 | API Documentation | endpoints table, schemas, errors | O | N | I |
| ITS-009 | Technical Documentation | system, setup, maintenance | N | N | I |
| ITS-010 | User Manual | product, procedures, FAQs | O | N | P |
| ITS-011 | Test Plan | scope, strategy, environments, schedule | O | O | I |
| ITS-012 | Test Case Document | case table (ID, steps, expected) | N | N | I |
| ITS-013 | Bug Report | summary, steps, severity, environment | N | N | I |
| ITS-014 | Test Summary Report | execution counts, defects, conclusion | O | O | I |
| ITS-015 | Release Notes | version, date, changes, known issues | O | N | P |
| ITS-016 | Deployment Guide | environments, steps, rollback | O | N | I |
| ITS-017 | Project Proposal | client, scope, estimate | O | O | C |
| ITS-018 | Project Estimation | tasks table, effort, assumptions | O | O | C |
| ITS-019 | Project Status Report | period, progress, risks, next steps | N | N | I |
| ITS-020 | Change Request Document | change, impact, approvals | R | R | I |
| ITS-021 | Standard Operating Procedure | purpose, steps, roles | R | O | I |
| ITS-022 | Project Handover Document | deliverables, access, pending items | R | R | C |
| ITS-023 | Project Sign-off Document | scope, acceptance statements, signatories | R | R | C |
| ITS-024 | Security Assessment Report | scope, findings, severity, remediation | R | O | S |
| ITS-025 | Requirement Traceability Matrix | requirement-to-test mapping table | N | N | I |

## 16.8 Category PER – Personal Baseline

- **Purpose:** Individual correspondence. **Target users:** individuals, job seekers, students.
- **Defaults:** Approval N; signature O; confidentiality C for resumes; export PDF and DOCX.

| Code | Document type | Type-specific required fields | Appr | Sign | Conf |
|---|---|---|---|---|---|
| PER-001 | Resume | name, contact, summary, experience table, education table, skills | N | N | C |
| PER-002 | Curriculum Vitae | as above plus publications, references | N | N | C |
| PER-003 | Cover Letter | applicant, employer, position, body | N | N | C |
| PER-004 | Job Application Letter | applicant, employer, position, qualifications | N | O | C |
| PER-005 | General Application Letter | applicant, recipient, subject, body | N | O | C |
| PER-006 | Leave Application | applicant, leave type, from/to dates, reason | N | O | C |
| PER-007 | Resignation Letter | employee, employer, last working day | N | O | C |
| PER-008 | Recommendation Letter | recommender, candidate, assessment | N | O | C |
| PER-009 | Personal Declaration | declarant, statement, date | N | O | C |
| PER-010 | Authorization Letter | authorizer, authorized person, scope, validity | N | O | C |
| PER-011 | Invitation Letter | host, guest, event, date, venue | N | O | P |
| PER-012 | Personal Agreement | parties, terms, date | O | R | C |

## 16.9 Category COR – Corporate Baseline

- **Purpose:** Internal operations. **Target users:** managers, administrators, employees.
- **Defaults:** Confidentiality I; approval O; policies and audit reports R.

| Code | Document type | Type-specific required fields | Appr | Sign | Conf |
|---|---|---|---|---|---|
| COR-001 | Meeting Agenda | meeting title, date, attendees, agenda items | N | N | I |
| COR-002 | Minutes of Meeting | attendees, decisions, action items table | O | O | I |
| COR-003 | Internal Memo | from, to, subject, body | N | N | I |
| COR-004 | Office Notice | date, subject, body | O | N | I |
| COR-005 | Circular | reference, audience, body | R | N | I |
| COR-006 | Daily Work Report | employee, date, tasks table | N | N | I |
| COR-007 | Weekly Work Report | employee, week, tasks, blockers | N | N | I |
| COR-008 | Monthly Report | department, month, KPIs, summary | O | N | I |
| COR-009 | Annual Report Template | period, sections, financial summary | R | R | C |
| COR-010 | Performance Review | employee, period, ratings, comments | R | R | S |
| COR-011 | Employee Feedback Form | respondent, ratings, comments | N | N | C |
| COR-012 | Company Policy | title, scope, clauses, effective date | R | R | I |
| COR-013 | Standard Operating Procedure | purpose, steps, roles | R | O | I |
| COR-014 | Project Progress Report | project, period, milestones | N | N | I |
| COR-015 | Department Report | department, period, metrics | O | N | I |
| COR-016 | Incident Report | date, location, description, severity, actions | R | O | C |
| COR-017 | Audit Report Template | scope, findings, recommendations | R | R | S |

## 16.10 Category GOV – Government-Related Baseline

- **Purpose:** User-prepared drafts for submission to external authorities. **Target users:** citizens, small businesses, service providers.
- **Hard rules:** Every output carries a visible "User-generated draft – not an official document" marker (not removable by end users). The platform shall not reproduce official seals, emblems or layouts that imitate an authority, and shall not claim official issuance. Verified issuance is only permitted through an **authorized, verified integration** (none planned in the initial release).

| Code | Document type | Type-specific required fields | Appr | Sign | Conf |
|---|---|---|---|---|---|
| GOV-001 | General Application Letter | applicant, recipient office, subject, body | N | O | C |
| GOV-002 | Declaration Form | declarant, statement, date, place | N | R | C |
| GOV-003 | Affidavit Draft | deponent, facts, place, date (draft notice) | N | O | S |
| GOV-004 | Undertaking | undertaker, commitment, date | N | R | C |
| GOV-005 | Address Declaration | declarant, address, since date | N | R | C |
| GOV-006 | Income Declaration | declarant, income sources table, period | N | R | S |
| GOV-007 | Self-Declaration | declarant, statement | N | R | C |
| GOV-008 | Authorization Letter | authorizer, authorized person, purpose | N | R | C |
| GOV-009 | Consent Letter | consenter, subject, scope | N | R | C |
| GOV-010 | Supporting Document Checklist | purpose, checklist items, status | N | N | P |

*Note:* Some types appear in more than one category (e.g., Recommendation Letter, Authorization Letter, Undertaking, SOP, Project Proposal). They are separate system types with separate codes, so each can carry category-appropriate defaults.

## 16.11 Category CUS – Custom Documents

| Capability | Specification |
|---|---|
| Custom categories | Org-scoped, ordering, icons, visibility, permissions |
| Custom document types | Code uniqueness per org, category mapping, lifecycle (draft → active → archived) |
| Custom templates | Designed in the template builder, published as immutable versions |
| Custom fields, validation, calculations, conditions | Use metadata schemas in Sections 25–27 |
| Approval, signature, numbering, language, export | Policy objects per document type |
| Publish and archive | Publishing requires validation to pass |
| Example | **Vehicle Handover Certificate (CUS-EX-001):** fields: vehicle registration, make, model, handover date, odometer (number), condition checklist (repeating table), handover-from, handover-to; approval O; signature R (both parties); confidentiality I |

---

# 17. Technology Stack

Status legend: **Mandatory** (from the brief), **Proposed**, **Optional**, **Pending confirmation** (to verify against the in-house project).

| Technology | Status | Purpose and usage | Integration approach | Advantages | Limitations | Compatibility notes |
|---|---|---|---|---|---|---|
| Flutter / Dart | Mandatory | Single UI codebase for all clients | REST via central API service layer | One codebase; strong widget system | Web rich-text and canvas editing need care; larger web bundles | Version pending confirmation |
| Responsive UI | Mandatory | Desktop/tablet/mobile layouts | Breakpoint-based layout widgets | Consistent UX | More design effort | — |
| State management library | Pending confirmation | Form and app state | Decide per in-house standard (not invented here) | — | — | Confirm existing project's choice |
| Java | Mandatory (version proposed 21) | Backend language | Maven build | LTS, mature ecosystem | Verbose | Confirm in-house JDK |
| Spring Boot | Mandatory | Backend framework | Modular monolith, REST | Productive, secure defaults | Version pending | Confirm Boot 3.x line |
| Maven | Mandatory | Build | `pom.xml`, wrapper | Standard | Slower than some tools | — |
| Spring Data JPA / Hibernate | Proposed | ORM | Repositories per module | Productivity | N+1 risks; JSONB mapping needs care | Hibernate JSON support or converters |
| PostgreSQL | Proposed | Relational + JSONB store | JDBC | JSONB, constraints, indexing | Needs ops expertise | Confirm in-house DB |
| Neon PostgreSQL | Optional, if approved | Hosted Postgres | Connection URL | Managed | Provider dependency | Needs approval |
| Flyway | Proposed | Migrations | Versioned SQL | Reproducible schema | Rollbacks manual | Matches Postgres version |
| Spring Security | Proposed | AuthN/AuthZ | Filter chain, method security | Standard | Configuration complexity | — |
| JWT (access + refresh) | Proposed | Stateless auth | Short-lived access, rotating refresh | Scales | Revocation needs a server-side store | Library choice pending |
| BCrypt (or approved hash) | Proposed | Password hashing | Spring `PasswordEncoder` | Proven | CPU cost | Argon2 alternative if approved |
| Swagger / OpenAPI | Proposed | API docs | springdoc | Live docs | Must be kept accurate | — |
| JUnit, Mockito | Proposed | Tests | Maven Surefire | Standard | — | — |
| Apache POI | Proposed | DOCX and XLSX generation | Export module | Mature | Layout fidelity limits vs PDF | — |
| Java PDF library | Pending confirmation | PDF rendering | Renderer module via interface | Isolated behind `PdfRenderer` | Complex-script shaping must be tested | Must support Devanagari (Section M14) |
| File storage | Pending confirmation | Document and asset storage | `StorageAdapter` interface | Swappable | Needs backup | Local, S3-compatible, or in-house |
| Git | Proposed | Version control | Branching in Sec. 36 | — | — | — |
| Docker | Proposed | Packaging | Dockerfile per app | Portable | — | — |
| Postman | Proposed | API collections | Committed collections | Handy | Drift risk | — |

**Explicitly excluded:** React, Next.js, Angular, React Native, Node.js, Express.js, Django, and any other replacement frameworks. No extra infrastructure (message brokers, caches) is introduced in the initial release; background jobs use a database-backed job table and in-process workers. A broker can be reconsidered if load tests demand it.

**Platform support:** MVP = Web and Android (proposed). iOS and Windows are future phases pending confirmation.

---

# 18. Frontend Folder Structure

Follows the existing in-house architecture as described in the brief; reconcile with the reference image once available.

```text
frontend/
├── lib/
│   ├── main.dart
│   ├── core/
│   │   ├── constants/        # api_endpoints.dart, app_constants.dart, permission_codes.dart
│   │   ├── utils/            # validators.dart, date_utils.dart, expression_utils.dart
│   │   ├── services/         # api_client.dart, auth_service.dart, storage_service.dart,
│   │   │                     # error_handler.dart, config_service.dart
│   │   └── widgets/          # app_button.dart, app_text_field.dart, app_dialog.dart,
│   │                         # empty_state.dart, error_state.dart, loading_view.dart,
│   │                         # data_table_view.dart, status_chip.dart
│   ├── models/               # user.dart, organization.dart, category.dart, document_type.dart,
│   │                         # template.dart, field_definition.dart, document.dart, ...
│   ├── routes/               # app_routes.dart, route_guard.dart
│   └── screens/
│       ├── auth/             # login, register, forgot_password, verify_email
│       ├── home/
│       ├── dashboard/
│       ├── profile/
│       ├── organizations/
│       ├── workspaces/
│       ├── users/
│       ├── roles/
│       ├── categories/
│       ├── document_types/
│       ├── templates/
│       ├── template_builder/ # canvas, component_palette, property_panel, validation_panel
│       ├── form_builder/
│       ├── document_generator/ # dynamic_form_renderer, field_widgets/, repeating_table
│       ├── document_editor/
│       ├── document_preview/
│       ├── documents/
│       ├── ai_generator/
│       ├── bulk_generation/
│       ├── branding/
│       ├── approvals/
│       ├── signatures/
│       ├── sharing/
│       ├── notifications/
│       ├── analytics/
│       ├── subscriptions/
│       └── settings/
├── assets/ (images, icons, fonts)   # Devanagari fonts bundled here for client previews
├── test/                  # unit and widget tests, mirrors lib/
├── integration_test/
├── android/  ios/  web/  windows/   # in-scope platform folders (iOS/Windows later)
├── macos/  linux/                   # scaffold only, unsupported
├── pubspec.yaml
└── README.md
```

| Folder | Responsibility |
|---|---|
| `core/constants` | Endpoint paths, permission codes, static configuration |
| `core/services` | One central HTTP client with token refresh, error mapping to typed exceptions, environment configuration |
| `core/widgets` | Reusable UI building blocks used by all screens |
| `models` | Plain Dart classes with JSON mapping |
| `routes` | Named routes, guards using permission codes |
| `screens/<feature>` | Feature screens, feature-specific widgets and API service wrappers (e.g., `template_api_service.dart`) |
| `document_generator/field_widgets` | One widget per field type, selected by a registry keyed on field type |
| `test`, `integration_test` | Unit, widget and end-to-end tests |

Screen organization: each feature folder has `*_screen.dart`, `widgets/`, and `*_api_service.dart`. State management: **pending confirmation**; the architecture requires only that state is separated from widgets and that dynamic form state is a single serializable object per draft.

# 19. Backend Folder Structure

Package root: `com.complexinnovators.udgms`. Package-by-feature; each module owns its layers. Layers are created only when needed.

```text
backend/
├── pom.xml  Dockerfile  mvnw  mvnw.cmd  .env.example  README.md
├── postman/
├── docs/
└── src/
    ├── main/
    │   ├── java/com/complexinnovators/udgms/
    │   │   ├── UdgmsApplication.java
    │   │   ├── auth/
    │   │   │   ├── controller/   AuthController
    │   │   │   ├── dto/          LoginRequest, LoginResponse, RefreshRequest, RegisterRequest
    │   │   │   ├── entity/       AuthSession, RefreshToken, PasswordResetToken, EmailVerificationToken
    │   │   │   ├── repository/   AuthSessionRepository, RefreshTokenRepository
    │   │   │   ├── service/      AuthService, TokenService, PasswordPolicyService
    │   │   │   ├── mapper/
    │   │   │   ├── exception/    InvalidCredentialsException, TokenExpiredException
    │   │   │   └── event/        UserLoggedInEvent
    │   │   ├── organization/     controller, dto, entity, repository, service, event
    │   │   ├── workspace/
    │   │   ├── department/
    │   │   ├── user/
    │   │   ├── role/
    │   │   ├── permission/
    │   │   ├── category/
    │   │   ├── documenttype/
    │   │   ├── template/
    │   │   ├── templatebuilder/
    │   │   ├── formbuilder/
    │   │   ├── document/
    │   │   ├── generator/        # engines: calculation, validation, rule, numbering, mapping
    │   │   ├── renderer/         # RenderEngine, PdfRenderer, DocxRenderer, HtmlRenderer
    │   │   ├── editor/
    │   │   ├── ai/               # provider abstraction, prompt guard, usage tracker
    │   │   ├── bulkgeneration/
    │   │   ├── branding/
    │   │   ├── localization/
    │   │   ├── approval/
    │   │   ├── signature/
    │   │   ├── export/
    │   │   ├── versioning/
    │   │   ├── storage/          # StorageAdapter + implementations
    │   │   ├── sharing/
    │   │   ├── notification/
    │   │   ├── dashboard/
    │   │   ├── analytics/
    │   │   ├── subscription/
    │   │   ├── billing/
    │   │   ├── audit/
    │   │   ├── settings/
    │   │   ├── common/           # base entity, ApiResponse, errors, pagination, idempotency
    │   │   ├── config/
    │   │   └── security/         # JWT filter, tenant context, permission evaluator
    │   └── resources/
    │       ├── db/migration/     V001__... SQL files
    │       ├── templates/  fonts/  static/  messages/
    │       └── application.yml, application-{dev,test,prod}.yml
    └── test/java/                # mirrors main packages
```

**Standard internal structure for a business module** (example `template`):

| Layer | Classes (proposed) | Responsibility |
|---|---|---|
| controller | `TemplateController` | HTTP mapping, DTO validation, permission annotations |
| dto | `CreateTemplateRequest`, `TemplateResponse`, `TemplateVersionResponse`, `PublishTemplateRequest` | API contract |
| entity | `Template`, `TemplateVersion` | Persistence model |
| repository | `TemplateRepository`, `TemplateVersionRepository` | Persistence, tenant-scoped queries |
| service | `TemplateService` (interface), `TemplateServiceImpl`, `TemplateValidationService` | Business logic, transactions |
| mapper | `TemplateMapper` | Entity ↔ DTO |
| exception | `TemplateNotFoundException`, `TemplateStateException` | Typed errors |
| event | `TemplatePublishedEvent` | Cross-module notification |
| test | `TemplateServiceTest`, `TemplateControllerIT` | Unit and integration tests |

## Architecture rules

1. Controllers handle HTTP only. Services own business logic and transactions. Repositories own persistence.
2. Entities never leave the service layer; DTOs define contracts.
3. **No module calls another module's repository.** Cross-module calls use the other module's service interface (published in a `api` sub-package convention, e.g., `template.service.TemplateService`) or application events.
4. Shared infrastructure lives in `common`, `config`, `security`.
5. Circular dependencies are prevented by the layered dependency order in Section 20.5, enforced by an automated architecture test (e.g., ArchUnit, proposed) in CI.
6. Modular monolith; no microservices in the initial release.
7. Naming: `<Feature>Controller`, `<Feature>Service`, `<Feature>ServiceImpl`, `<Feature>Repository`, `Create<Feature>Request`, `<Feature>Response`.

---

# 20. System Architecture

## 20.1 System context

```mermaid
flowchart LR
  U[Users: Org staff, Individuals] --> FE[Flutter Client]
  EXT[External Recipients] --> FE
  FE -->|HTTPS REST /api/v1| BE[UDGMS Spring Boot Backend]
  BE --> DB[(PostgreSQL)]
  BE --> FS[(File Storage)]
  BE -.optional.-> AI[AI Provider]
  BE -.optional.-> PAY[Payment Gateway]
  BE -.optional.-> SIG[Signing Provider]
  BE --> MAIL[Email Service]
```

The client talks only to the backend. Optional providers are reached via adapter interfaces and can be disabled without affecting the core.

## 20.2 High-level architecture

```mermaid
flowchart TB
  subgraph Client[Flutter App]
    UI[Screens] --> SVC[API Service Layer]
  end
  SVC --> GW[Security Filter Chain: JWT + Tenant Context]
  subgraph Backend[Modular Monolith]
    GW --> CTL[Controllers]
    CTL --> SRV[Services]
    SRV --> ENG[Engines: Form, Validation, Calculation, Rule, Numbering, Render]
    SRV --> REPO[Repositories]
    SRV --> JOBS[Job Workers]
    SRV --> EVT[Application Events]
  end
  REPO --> PG[(PostgreSQL)]
  SRV --> STO[Storage Adapter]
  JOBS --> STO
```

## 20.3 Multi-tenant architecture

```mermaid
flowchart LR
  REQ[Request + JWT] --> TC[Tenant Context Resolver]
  TC -->|organization_id| SV[Service Layer]
  SV --> RP[Repository: always filters organization_id]
  RP --> DB[(Shared schema, org_id column on every tenant table)]
  TC --> AU[Audit: org_id on every event]
```

**Strategy (proposed):** Shared database and schema with `organization_id` on every tenant-owned row. Repository methods require the tenant identifier; integration tests verify cross-tenant access fails. PostgreSQL row-level security is a proposed defence-in-depth option. Platform administrators manage tenants but do **not** automatically see document content.

## 20.4 Document generation pipeline

```mermaid
sequenceDiagram
  participant C as Flutter
  participant G as GeneratorController
  participant S as GenerationService
  participant V as ValidationEngine
  participant K as CalculationEngine
  participant N as NumberingEngine
  participant R as RenderEngine
  participant ST as Storage
  C->>G: POST /documents/generate (Idempotency-Key)
  G->>S: request DTO
  S->>S: resolve type, template version, field schema
  S->>V: validate inputs
  V-->>S: errors or OK
  S->>K: compute calculated fields
  K-->>S: computed values
  S->>N: allocate number (configured stage)
  S->>R: render (template + data + branding + locale)
  R-->>S: output
  S->>ST: store file + metadata
  S-->>C: 201 document id, state Generated
```

## 20.5 Acyclic module dependency design

Dependencies point strictly **downward**. Upward communication uses events.

```mermaid
flowchart TB
  L5[L5 Orchestration: dashboard, analytics, bulkgeneration, ai] --> L4
  L4[L4 Workflow and output: approval, signature, sharing, export, notification] --> L3
  L3[L3 Document core: document, generator, renderer, editor, versioning] --> L2
  L2[L2 Metadata: category, documenttype, template, templatebuilder, formbuilder, branding, localization] --> L1
  L1[L1 Identity and tenancy: auth, organization, workspace, department, user, role, permission] --> L0
  L0[L0 Shared: common, config, security, audit, storage, settings]
```

Prevention measures: (1) layer rule enforced by an architecture test; (2) lower layers never import higher ones; (3) `audit` and `notification` are fed by events published by upper layers, so lower layers never depend on them; (4) `subscription` and `billing` sit at L4/L5 and are consulted through a quota-check interface owned by `settings`.

## 20.6 Other architectures (summary)

| Architecture | Summary |
|---|---|
| Authentication | Access token (short-lived) + rotating refresh token stored hashed server-side; logout revokes session |
| Authorization | Permission codes checked via method security; document-level checks via `DocumentAccessEvaluator` |
| REST | `/api/v1`, DTO contracts, uniform envelope, problem-style errors |
| Rendering and export | Template JSON → `RenderModel` → format renderers (PDF, DOCX, HTML) via `Renderer` interface |
| AI | `AiProvider` interface → prompt guard → structured output validation → human review |
| Bulk | `bulk_jobs` + `bulk_job_records`; worker claims records using `SELECT … FOR UPDATE SKIP LOCKED` |
| Storage | `StorageAdapter` (local, S3-compatible); tenant-prefixed keys; signed download access |
| Notification | Event → notification record → channel dispatcher (in-app, email) with retry |
| Deployment | Containerized frontend (web) and backend; Postgres; file storage; see Section 36 |

---

# 21. High-Level Design

| Component | Responsibility | Depends on |
|---|---|---|
| Flutter client | Rendering, input, local draft state | REST API |
| Security layer | JWT validation, tenant context, permission checks | auth, role |
| Metadata services | Categories, types, templates, field schemas | PostgreSQL |
| Generation services | Validation, calculation, numbering, render orchestration | Metadata, storage |
| Workflow services | Approval and signature state machines | document, user |
| Job workers | Async generation, bulk, export | Job tables, storage |
| Storage adapter | File persistence and retrieval | External store |
| Audit service | Append-only event recording | Events |

Data flow: Client → Controller → Service → Engine/Repository → DB/Storage → DTO → Client. Asynchronous: Service creates a job row → worker claims it → writes result and event → client polls `/jobs/{id}`.

# 22. Low-Level Design

## 22.1 Engine interfaces (proposed)

| Interface | Method summary |
|---|---|
| `FieldSchemaProvider` | `getSchema(typeId, version)` returns field definitions with groups and rules |
| `ValidationEngine` | `validate(schema, values) → List<FieldError>` |
| `CalculationEngine` | `compute(schema, values) → Map<String,Object>`; uses decimal arithmetic |
| `RuleEngine` | `evaluate(condition, context) → boolean` for visibility and conditional sections |
| `NumberingEngine` | `allocate(numberingRuleId, context) → String` with row lock on sequence |
| `RenderEngine` | `render(templateVersion, data, branding, locale, format) → RenderedFile` |
| `ExportService` | Orchestrates format selection and storage |
| `AiProvider` | `complete(request) → AiResult` |
| `StorageAdapter` | `put/get/delete/presign` |

## 22.2 Representative generation algorithm (pseudocode)

```text
generate(request):
  assertIdempotency(request.key)
  type  = documentTypeService.getActive(request.typeId)
  tmpl  = templateService.getPublishedVersion(request.templateId)
  schema = fieldSchema(type, tmpl.schemaVersion)
  errors = validationEngine.validate(schema, request.values)
  if errors: return 422(errors)
  values = request.values + calculationEngine.compute(schema, request.values)
  tx begin
    doc = documentService.createDraft(type, tmpl.version, values)
    if numbering.stage == ON_GENERATE: doc.number = numberingEngine.allocate(...)
    file = renderEngine.render(tmpl, values, branding, locale, formats)
    storageAdapter.put(file); documentService.attach(doc, file)
    audit.publish(DOCUMENT_GENERATED)
  tx commit
  return doc
```

## 22.3 Error handling

A global exception handler maps domain exceptions to the standard error contract (Section 32.1). Job failures store error code, message, and retry count.

---

# 23. User Roles and Permissions

## 23.1 Roles

| Role | Scope | Definition |
|---|---|---|
| Platform Super Admin | Platform | Manages tenants, plans, global templates, system settings. **No default access to tenant document content.** Break-glass access requires a logged, time-boxed, approved procedure (proposed). |
| Organization Admin | Organization | Full control of the organization's users, settings, branding, types, templates |
| Workspace Admin | Workspace | Manages members and content in one workspace |
| Template Designer | Workspace | Creates categories (if granted), types, templates, form schemas |
| Document Creator | Workspace | Generates and edits own drafts |
| Document Reviewer | Document | Reviews and comments; cannot approve unless also Approver |
| Document Approver | Document | Approves, rejects, requests changes |
| Authorized Signatory | Document | Signs documents assigned to them |
| Viewer | Workspace/Document | Read-only |
| Individual User | Personal workspace | Self-service creator for own documents |
| External Recipient | Share link | View/download only what a share link permits |

**Hierarchy (inheritance of permissions):** Org Admin ⊃ Workspace Admin ⊃ Template Designer / Document Creator ⊃ Viewer. Reviewer, Approver and Signatory are **assignment-based roles** (granted per document or stage) and are not inherited by hierarchy. Platform Super Admin is outside the tenant hierarchy.

## 23.2 Permission catalog (excerpt of codes)

`auth:manage-sessions`, `org:read`, `org:update`, `workspace:manage`, `user:invite`, `user:read`, `user:update`, `user:deactivate`, `role:manage`, `category:read|create|update|archive`, `doctype:read|create|update|archive`, `template:read|create|update|publish|archive|import`, `form:manage`, `document:create|read|update|delete|finalize|archive|restore`, `document:read-confidential`, `generate:run`, `ai:use`, `bulk:run`, `branding:manage`, `approval:configure|review|approve`, `signature:configure|sign|request`, `export:run`, `share:create|revoke`, `notification:manage`, `analytics:read`, `subscription:manage`, `audit:read`, `settings:manage`.

## 23.3 Module-level permission matrix

R = read, W = create/update, A = administer/configure, S = special (assignment-based), – = none.

| Module | Super Admin | Org Admin | Ws Admin | Designer | Creator | Reviewer | Approver | Signatory | Viewer | Individual | External |
|---|---|---|---|---|---|---|---|---|---|---|---|
| Auth (own) | W | W | W | W | W | W | W | W | W | W | – |
| Org/Workspace | A (tenant meta) | A | R/W ws | R | R | R | R | R | R | W personal | – |
| Users/Roles | A (platform) | A | W | – | – | – | – | – | – | – | – |
| Categories/Types | A (global) | A | A | W | R | – | – | – | R | – | – |
| Templates | A (global) | A | A | A | R | – | – | – | R | W personal | – |
| Documents | – | R (conf. needs grant) | R/W | – | W own | S | S | S | R | W own | S |
| Generation/Editor | – | W | W | W (test) | W | – | – | – | – | W | – |
| Bulk | – | W | W | – | W (if granted) | – | – | – | – | – | – |
| Approval | – | A | A | A (config) | submit | S | S | – | – | – | – |
| Signature | – | A | A | – | request | – | – | S | – | S (self) | S (token) |
| Export | – | W | W | – | W | – | – | – | R if granted | W | via link |
| Sharing | – | W | W | – | W | – | – | – | – | W | R via link |
| Audit | A (platform) | R | R (ws) | – | – | – | – | – | – | R own | – |
| Subscription | A | A | – | – | – | – | – | – | – | – | – |

## 23.4 Action-level examples

| Action | Required permission | Extra condition |
|---|---|---|
| Publish template | `template:publish` | Validation passed; not already published |
| Finalize document | `document:finalize` | State = Approved/Signed/Generated per policy |
| Read Confidential document | `document:read-confidential` | Dept/workspace membership |
| Read Strictly Confidential document | `document:read-confidential` | Explicit document access grant |
| Approve own document | – | **Forbidden** (separation of duties) |

## 23.5 Access levels

- **Workspace-level:** membership required for any workspace resource.
- **Department-level:** optional restriction to department members.
- **Document-level:** access grants (user/role/department) with read/comment/edit/approve/sign scopes.
- **Confidentiality:** P/I/C/S classification; higher levels need explicit grants (above).

## 23.6 Custom roles and separation of duties

Org Admins create custom roles from the permission catalog, never exceeding their own permissions. Separation rules: creator ≠ approver for R-approval types; signer ≠ the only approver where policy requires; template designer cannot approve own template publication when "dual control" is enabled.

## 23.7 Tenant isolation and external recipients

Every query carries `organization_id`. External recipients receive scoped, expiring tokens bound to one document version; they cannot browse other content, see audit data, or derive other links.

---

# 24. Complete Module Specifications M01–M25

**Conventions.** Priority: P1 = MVP, P2 = Advanced, P3 = Enterprise, P4 = Optional/Commercial. Table names are in `snake_case`. Endpoints are under `/api/v1`. For all modules: controllers/DTOs/services follow Section 19; all write operations are transactional at the service method level; all errors use the standard contract (Section 32.1); validation uses Bean Validation plus domain rules.

> **Condensation notice:** Each module block below covers module overview, purpose, scope, requirement IDs, actors, workflow, rules, screens, backend package and key classes, tables, endpoints, permissions, dependencies, audit events, edge cases, key tests, acceptance criteria and priority in compact form. Full request/response examples exist only for selected endpoints (Section 32). See Appendix A.

## M01 – Authentication and Authorization
- **Purpose/Scope:** Identity proof, session control, access tokens. Registration, login, logout, reset, email verification, refresh, optional MFA (TOTP), account lockout.
- **Requirements:** FR-M01-01 register; -02 verify email; -03 login; -04 refresh (rotating); -05 logout/revoke; -06 forgot/reset password; -07 session list/revoke; -08 optional MFA; -09 lockout after N failures; -10 password policy.
- **Actors:** Any user. **Pre:** account exists (login). **Post:** session and tokens issued/revoked.
- **Workflow:** Register → email token → verify → login → access+refresh → refresh rotation → logout.
- **Rules/Validation:** Email unique (case-insensitive); password ≥ 10 chars with complexity (proposed); refresh token single-use; reset token expiry 30 min (proposed); generic error messages to avoid user enumeration.
- **Screens:** SCR-001 Splash, SCR-002 Login, SCR-003 Register, SCR-004 Forgot Password, SCR-005 Email Verification.
- **Package/classes:** `auth` – `AuthController`, `AuthService`, `TokenService`, `PasswordResetService`, `RefreshTokenRepository`, `AuthSession`.
- **Tables:** `users` (owned by M03), `auth_sessions`, `refresh_tokens`, `password_reset_tokens`, `email_verification_tokens`, `mfa_credentials`.
- **Endpoints:** `POST /auth/register`, `POST /auth/verify-email`, `POST /auth/login`, `POST /auth/refresh`, `POST /auth/logout`, `POST /auth/forgot-password`, `POST /auth/reset-password`, `GET /auth/sessions`, `DELETE /auth/sessions/{id}`, `POST /auth/mfa/enroll`, `POST /auth/mfa/verify`.
- **Permissions:** Public for register/login/reset; authenticated for others.
- **Dependencies:** user, notification (events), audit. **Transactions:** token rotation is atomic.
- **Errors/Edge cases:** reuse of refresh token revokes the session family; expired tokens → 401; lockout → 423.
- **Security:** rate limiting, hashed tokens, no secrets in logs.
- **Audit events:** `AUTH_LOGIN_SUCCESS`, `AUTH_LOGIN_FAILED`, `AUTH_LOGOUT`, `AUTH_PASSWORD_RESET`, `AUTH_TOKEN_REUSE_DETECTED`.
- **Tests:** U: lockout counter, token rotation; I: login→refresh→logout, reuse detection.
- **Acceptance:** valid credentials yield tokens; revoked session cannot refresh. **Priority:** P1.

## M02 – Organization and Workspace Management
- **Purpose/Scope:** Tenancy root; organizations, personal workspaces, departments, membership, lifecycle (active/suspended/closed).
- **Requirements:** FR-M02-01 create org; -02 create personal workspace on signup; -03 workspaces CRUD; -04 departments CRUD; -05 membership add/remove; -06 org settings view/update; -07 suspend/close org; -08 tenant context on every request.
- **Actors:** Org Admin, Workspace Admin, Super Admin (lifecycle).
- **Rules:** Slug unique; user may belong to multiple orgs; closing requires retention handling; suspended org read-only.
- **Screens:** SCR-006 Organization Setup, SCR-007 Workspace Selection.
- **Package:** `organization`, `workspace`, `department` – services `OrganizationService`, `WorkspaceService`, `DepartmentService`, `TenantContextService`.
- **Tables:** `organizations`, `workspaces`, `departments`, `workspace_memberships`.
- **Endpoints:** `POST/GET/PATCH /organizations`, `GET /organizations/{id}`, `POST/GET/PATCH /workspaces`, `POST /workspaces/{id}/members`, `DELETE /workspaces/{id}/members/{userId}`, `POST/GET/PATCH /departments`, `POST /organizations/{id}/suspend`.
- **Permissions:** `org:*`, `workspace:manage`. **Dependencies:** user, role, audit.
- **Edge cases:** last admin removal blocked; deleting workspace with documents blocked (archive instead).
- **Audit:** `ORG_CREATED`, `WORKSPACE_CREATED`, `MEMBER_ADDED`, `ORG_SUSPENDED`.
- **Tests:** U: slug uniqueness; I: cross-tenant read denied.
- **Acceptance:** onboarding creates org + default workspace + admin membership. **Priority:** P1.

## M03 – User, Role and Permission Management
- **Scope:** Invitations, user admin, predefined and custom roles, permission assignment, department access, activate/deactivate.
- **Requirements:** FR-M03-01 invite; -02 accept invite; -03 list/search users; -04 update profile/status; -05 deactivate/reactivate; -06 predefined roles seeded; -07 custom role CRUD; -08 assign roles to user per org/workspace/dept; -09 effective-permission view; -10 privilege-escalation guard.
- **Rules:** Cannot grant permissions you lack; deactivating a user revokes sessions; invitation expires (7 days proposed).
- **Screens:** SCR-008 User Management, SCR-009 Role Management, SCR-010 Permission Management, SCR-011 User Profile.
- **Package:** `user`, `role`, `permission` – `UserService`, `InvitationService`, `RoleService`, `PermissionService`, `EffectivePermissionResolver`.
- **Tables:** `users`, `invitations`, `roles`, `permissions`, `role_permissions`, `user_roles`.
- **Endpoints:** `POST /users/invitations`, `POST /users/invitations/{token}/accept`, `GET /users`, `GET/PATCH /users/{id}`, `POST /users/{id}/deactivate`, `POST /users/{id}/activate`, `GET/POST /roles`, `PUT /roles/{id}/permissions`, `POST /users/{id}/roles`, `GET /permissions`, `GET /users/me/permissions`.
- **Dependencies:** organization; auth (session revoke via event). **Audit:** `USER_INVITED`, `ROLE_CREATED`, `ROLE_ASSIGNED`, `USER_DEACTIVATED`.
- **Tests:** U: escalation guard; I: role change reflects in next token refresh.
- **Acceptance:** custom role limits access exactly as configured. **Priority:** P1.

## M04 – Dynamic Document Category Management
- **Scope:** Categories and subcategories, order, visibility, icon, permissions, activate/archive. System categories are the ten in Section 16.
- **Requirements:** FR-M04-01 create; -02 subcategory; -03 reorder; -04 visibility (org/workspace/role); -05 icon; -06 archive/restore; -07 list for pickers.
- **Rules:** System categories cannot be deleted; archive blocked if active types exist unless cascaded.
- **Screens:** SCR-012 Category Management. **Package:** `category` – `CategoryService`.
- **Tables:** `categories`. **Endpoints:** `POST/GET /categories`, `GET/PATCH /categories/{id}`, `PUT /categories/order`, `POST /categories/{id}/archive`, `POST /categories/{id}/restore`.
- **Permissions:** `category:*`. **Audit:** `CATEGORY_CREATED|UPDATED|ARCHIVED`.
- **Tests:** U: archive guard; I: visibility filtering. **Priority:** P1.

## M05 – Dynamic Document Type Management
- **Scope:** Type definitions: category mapping, numbering rule, default template, approval and signature policy, confidentiality, export config, lifecycle.
- **Requirements:** FR-M05-01 create; -02 clone from system type; -03 configure policies; -04 bind default template; -05 activate/archive; -06 versioned type config; -07 unique code per org.
- **Rules:** Type activation requires at least one published template and a valid field schema.
- **Screens:** SCR-013 Document Type Management. **Package:** `documenttype` – `DocumentTypeService`, `PolicyValidator`.
- **Tables:** `document_types`, `document_type_policies` (may be JSONB inside `document_types.config`). **Endpoints:** `POST/GET /document-types`, `GET/PATCH /document-types/{id}`, `POST /document-types/{id}/activate`, `POST /document-types/{id}/archive`, `POST /document-types/{id}/clone`.
- **Dependencies:** category, template, numbering. **Audit:** `DOCTYPE_CREATED|ACTIVATED|ARCHIVED`.
- **Tests:** I: activation fails without published template. **Priority:** P1.

## M06 – Template Management
- **Scope:** Gallery, system/org/personal templates, duplication, publish, archive, import, preview, versions.
- **Requirements:** FR-M06-01 list/filter; -02 create; -03 duplicate; -04 publish (immutable version); -05 archive; -06 import JSON package; -07 preview with sample data; -08 scope (system/org/personal).
- **Rules:** Published versions never change; edits create a new draft version; import is schema-validated and sanitized.
- **Screens:** SCR-014 Template Gallery, SCR-015 Template Details. **Package:** `template`.
- **Tables:** `templates`, `template_versions`, `template_translations` (see M14).
- **Endpoints:** `POST/GET /templates`, `GET/PATCH /templates/{id}`, `POST /templates/{id}/duplicate`, `POST /templates/{id}/versions`, `POST /templates/{id}/versions/{v}/publish`, `POST /templates/{id}/archive`, `POST /templates/import`, `POST /templates/{id}/preview`.
- **Audit:** `TEMPLATE_PUBLISHED`, `TEMPLATE_ARCHIVED`, `TEMPLATE_IMPORTED`. **Tests:** U: immutability; I: publish → generation uses pinned version. **Priority:** P1.

## M07 – Dynamic Template Builder
- **Scope:** Visual layout design (Section 25 defines the model).
- **Requirements:** FR-M07-01 page setup; -02 header/footer; -03 text and rich text; -04 images/logos; -05 tables; -06 variables; -07 conditional sections; -08 repeating sections; -09 page breaks/numbering; -10 watermark; -11 signature placeholders; -12 QR placeholders; -13 validation; -14 preview; -15 undo/redo (client-side history); -16 autosave draft.
- **Rules:** Only whitelisted component types; every variable must exist in the bound field schema; expressions restricted (Section 9/27).
- **Screens:** SCR-016 Template Builder. **Package:** `templatebuilder` – `TemplateLayoutValidator`, `ComponentRegistry`, `TemplatePreviewService`.
- **Tables:** uses `template_versions.layout` (JSONB). **Endpoints:** `PUT /templates/{id}/versions/{v}/layout`, `POST /templates/{id}/versions/{v}/validate`, `POST /templates/{id}/versions/{v}/preview`.
- **MVP:** basic builder (text, tables, variables, header/footer). **Advanced (P2):** conditional/repeating, watermark, QR, drag-drop polish.
- **Edge cases:** smaller screens get a read-mostly mode (Section 33). **Priority:** P1 basic / P2 advanced.

## M08 – Dynamic Form Builder
- **Scope:** Field definitions, groups, conditions, calculations, repeating tables. Supported field types as in Section 16.1.
- **Requirements:** FR-M08-01 add/edit/reorder fields; -02 groups/sections; -03 visibility rules; -04 conditional validation; -05 defaults; -06 calculations; -07 repeating tables; -08 schema versioning; -09 schema preview.
- **Rules:** Field `key` unique per schema and immutable after publication; calculations must be acyclic.
- **Screens:** SCR-017 Form Builder. **Package:** `formbuilder` – `FieldSchemaService`, `DependencyGraphValidator`.
- **Tables:** `field_definitions`, `validation_rules`, `calculation_rules`, `conditional_rules`.
- **Endpoints:** `GET/PUT /document-types/{id}/schema`, `POST /document-types/{id}/schema/validate`, `GET /document-types/{id}/schema/preview`.
- **Tests:** U: cycle detection; I: schema round-trip. **Priority:** P1.

## M09 – Document Generation Engine
- **Scope:** Orchestrates generation (Section 27).
- **Requirements:** FR-M09-01 resolve metadata; -02 validate; -03 calculate; -04 map placeholders; -05 conditional render; -06 repeating render; -07 numbering; -08 job tracking; -09 retries; -10 idempotency; -11 recovery.
- **Rules:** Same `Idempotency-Key` returns the original result; failed jobs keep inputs for retry; max retries configurable.
- **Package:** `generator`, `renderer`. **Tables:** `generation_jobs`, `generation_errors`, `documents`, `document_versions`, `document_field_values`, `numbering_rules`, `numbering_sequences`.
- **Endpoints:** `POST /documents/generate`, `GET /jobs/{id}`, `POST /jobs/{id}/retry`, `POST /documents/validate`.
- **Audit:** `DOCUMENT_GENERATED`, `GENERATION_FAILED`. **Tests:** U: calculation rounding; I: concurrent numbering with no duplicates. **Priority:** P1.

## M10 – AI-Assisted Document Generation
- **Scope:** Optional drafting aids. Disabled by default per organization.
- **Requirements:** FR-M10-01 prompt-to-draft; -02 template suggestion; -03 rewrite; -04 grammar; -05 summarize; -06 translate; -07 structured output validation; -08 mandatory human review; -09 provider abstraction; -10 usage limits and cost caps; -11 prompt-injection safeguards.
- **Rules:** AI output is a **suggestion**; never auto-finalized; AI must not fabricate employee records, financial values, approvals or signatures. Fields marked "verified-source-only" cannot be AI-filled. Personal data minimization before sending prompts; per-org opt-in.
- **Package:** `ai` – `AiOrchestrationService`, `AiProvider`, `PromptGuard`, `StructuredOutputValidator`, `AiUsageTracker`.
- **Tables:** `ai_generation_requests`, `ai_usage_records`.
- **Endpoints:** `POST /ai/drafts`, `POST /ai/rewrite`, `POST /ai/translate`, `POST /ai/template-suggestions`, `GET /ai/usage`.
- **Tests:** injection strings in user data do not alter system instructions; invalid JSON rejected. **Priority:** P4.

## M11 – Document Editor and Live Preview
- **Requirements:** FR-M11-01 rich-text edit of generated content; -02 autosave; -03 formatting; -04 page preview; -05 undo/redo; -06 regenerate from data; -07 save as new version; -08 lock after finalization.
- **Rules:** Only Draft/Generated/Changes Requested are editable; edits to template-locked regions are disallowed.
- **Screens:** SCR-018 Document Editor, SCR-019 Document Preview. **Package:** `editor`.
- **Endpoints:** `GET /documents/{id}/content`, `PUT /documents/{id}/content`, `POST /documents/{id}/regenerate`, `POST /documents/{id}/preview`.
- **Concurrency:** optimistic locking via `version` field; conflict → 409. **Priority:** P1.

## M12 – Bulk Document Generation
- **Requirements:** FR-M12-01 download sample sheet; -02 upload CSV/XLSX; -03 column mapping; -04 row validation; -05 duplicate handling (skip/overwrite/fail); -06 batch preview; -07 background processing; -08 progress; -09 row-level errors; -10 retry failed rows; -11 cancel; -12 ZIP download.
- **Rules:** File size and row caps by plan; each row uses the same validation as single generation; numbers allocated per row; cancellation leaves completed rows intact.
- **Tables:** `bulk_jobs`, `bulk_job_records`. **Endpoints:** `GET /bulk/templates/{id}/sample`, `POST /bulk/jobs` (multipart), `POST /bulk/jobs/{id}/mapping`, `POST /bulk/jobs/{id}/start`, `GET /bulk/jobs/{id}`, `GET /bulk/jobs/{id}/records`, `POST /bulk/jobs/{id}/retry-failed`, `POST /bulk/jobs/{id}/cancel`, `GET /bulk/jobs/{id}/download`.
- **Tests:** 500-row run; one bad row does not fail the batch. **Priority:** P2.

## M13 – Organization Branding
- **Requirements:** FR-M13-01 logo upload; -02 company info; -03 letterhead; -04 fonts; -05 colors; -06 watermark; -07 header/footer; -08 multiple profiles; -09 default profile.
- **Rules:** Image type/size validation; fonts must be licensed and embeddable. **Tables:** `branding_profiles`. **Endpoints:** `POST/GET /branding-profiles`, `PATCH /branding-profiles/{id}`, `POST /branding-profiles/{id}/assets`, `POST /branding-profiles/{id}/set-default`. **Screens:** SCR-020 Branding Settings. **Priority:** P2.

## M14 – Multilingual Document Generation
- **Requirements:** FR-M14-01 language registry (en, hi, mr); -02 field label translations; -03 template translations; -04 Unicode throughout; -05 embedded Devanagari fonts; -06 complex-script shaping; -07 per-document language; -08 export parity checks.
- **Rules:** Missing translation falls back to default language with a visible warning to designers; font coverage validated before publish.
- **Tables:** `languages`, `template_translations`, `field_label_translations`. **Endpoints:** `GET /languages`, `GET/PUT /templates/{id}/translations/{lang}`. **Risk:** PDF/DOCX shaping (R-06). **Priority:** P2.

## M15 – Approval and Review Workflow
- **Requirements:** FR-M15-01 configure chains; -02 sequential; -03 parallel (all/any-of); -04 conditional stages (e.g., amount > X); -05 reviewer assignment; -06 comments; -07 reject; -08 request changes; -09 delegate; -10 escalate on timeout; -11 history.
- **Rules:** Creator cannot approve own document when policy forbids; approver must hold `approval:approve`; document is locked while pending.
- **Tables:** `approval_workflows`, `approval_stages`, `approval_requests`, `approval_actions`. **Endpoints:** `POST /documents/{id}/submit`, `GET /approvals/inbox`, `GET /approvals/{id}`, `POST /approvals/{id}/approve|reject|request-changes|delegate`, `GET/POST /approval-workflows`.
- **Screens:** SCR-021 Approval Inbox, SCR-022 Approval Details. **Priority:** P3.

## M16 – Electronic and Digital Signature Management
- **Distinctions:** (1) *Captured handwritten signature* = image of a drawn/uploaded signature; (2) *Electronic signature* = intent, consent, identity evidence, timestamp, and integrity hash recorded by UDGMS; (3) *Certificate-based digital signature* = cryptographic signature from an integrated provider. **A signature image alone is never presented as verified cryptographic signing.**
- **Requirements:** FR-M16-01 signature capture; -02 image upload; -03 signer assignment; -04 signing order; -05 consent statement; -06 timestamp; -07 verification of document hash at sign time; -08 evidence package; -09 optional provider integration.
- **Rules:** Signer must be authenticated (or hold a valid one-time token for external signers); document content hash frozen at signing; any content change invalidates pending signatures.
- **Tables:** `signature_requests`, `signature_evidence`. **Endpoints:** `POST /documents/{id}/signature-requests`, `GET /signatures/requests`, `POST /signatures/requests/{id}/sign`, `POST /signatures/requests/{id}/decline`, `GET /signatures/requests/{id}/evidence`.
- **Screens:** SCR-023 Signature Requests, SCR-024 Signature Capture. **Priority:** P3 (provider integration P4).

## M17 – Document Export and Printing
- **Requirements:** FR-M17-01 PDF; -02 DOCX; -03 XLSX (tabular types only); -04 HTML; -05 ZIP; -06 print preview; -07 print settings; -08 page size; -09 history; -10 permissions.
- **Format limits:** PDF is the fidelity reference; DOCX may reflow and differ in complex tables or fonts; XLSX only for table-centric types; HTML styling can differ across browsers.
- **Tables:** `export_jobs`, `export_files`. **Endpoints:** `POST /documents/{id}/exports`, `GET /exports/{id}`, `GET /exports/{id}/download`, `GET /documents/{id}/exports`. **Screens:** SCR-025 Export Settings. **Priority:** P1 (PDF, DOCX), P2 (others).

## M18 – Document Management and Storage
- **Requirements:** FR-M18-01 folders; -02 list/search/filter; -03 tags; -04 favorites; -05 metadata; -06 storage adapters; -07 download; -08 archive/restore; -09 retention; -10 deletion policy; -11 secure access.
- **Tables:** `folders`, `tags`, `document_tags`, `file_metadata`, `document_access_grants`, `favorites`. **Endpoints:** `GET /documents`, `GET /documents/{id}`, `POST /documents/{id}/archive|restore`, `POST/GET /folders`, `POST /documents/{id}/tags`, `GET /files/{id}/download`.
- **Rules:** Files are never publicly addressable; downloads use authorization checks or short-lived signed URLs. **Screens:** SCR-026 Documents, SCR-027 Document Details. **Priority:** P1 (basic), P2 (advanced search).

## M19 – Document and Template Version Control
- **Requirements:** FR-M19-01 history; -02 immutable published templates; -03 draft versions; -04 compare; -05 restore as new draft; -06 amendment workflow; -07 integrity of finalized documents (hash).
- **Rules:** Finalized documents are immutable; corrections create **amendments or replacements** linked to the original; version numbers are monotonic.
- **Tables:** `document_versions`, `template_versions`. **Endpoints:** `GET /documents/{id}/versions`, `GET /documents/{id}/versions/compare?from=&to=`, `POST /documents/{id}/versions/{v}/restore`, `POST /documents/{id}/amendments`. **Screen:** SCR-028 Version History. **Priority:** P2.

## M20 – Secure Document Sharing and Verification
- **Requirements:** FR-M20-01 create share link; -02 expiry; -03 password; -04 revoke; -05 download restriction; -06 access logs; -07 external recipient access; -08 QR verification.
- **Rules:** Only Finalized documents are shareable by default; tokens are random, ≥ 128-bit, stored hashed; verification page reveals only minimal data (valid/invalid, issuer, number, date).
- **Tables:** `share_links`, `share_access_logs`. **Endpoints:** `POST /documents/{id}/shares`, `GET /documents/{id}/shares`, `DELETE /shares/{id}`, public `GET /public/shares/{token}`, public `GET /public/verify/{code}`.
- **Screens:** SCR-029 Share Document. **Priority:** P3.

## M21 – Notification Management
- **Requirements:** FR-M21-01 in-app; -02 email; -03 generation complete; -04 approval requests; -05 signature requests; -06 reminders; -07 preferences; -08 delivery status; -09 retries.
- **Tables:** `notifications`, `notification_preferences`, `notification_deliveries`. **Endpoints:** `GET /notifications`, `POST /notifications/{id}/read`, `POST /notifications/read-all`, `GET/PUT /notifications/preferences`. **Screen:** SCR-030. **Design:** event listeners create notifications; dispatcher retries with backoff. **Priority:** P3.

## M22 – Dashboard and Analytics
- **Requirements:** FR-M22-01 counts; -02 category reports; -03 generation stats; -04 approval status; -05 pending signatures; -06 template usage; -07 storage usage; -08 user activity; -09 org analytics.
- **Rules:** Metrics respect the viewer's permissions; aggregates use read-optimized queries (materialized views if needed). **Endpoints:** `GET /dashboard/summary`, `GET /analytics/documents`, `GET /analytics/templates`, `GET /analytics/approvals`, `GET /analytics/storage`. **Screens:** SCR-031 Dashboard, SCR-032 Analytics. **Priority:** P1 (basic dashboard), P4 (advanced).

## M23 – Subscription and Billing (optional)
- **Requirements:** FR-M23-01 plans; -02 limits (storage, generation, AI); -03 upgrade/downgrade; -04 billing history; -05 gateway integration (optional).
- **Tables:** `subscription_plans`, `subscriptions`, `usage_limits`, `billing_records`. **Endpoints:** `GET /plans`, `GET /subscription`, `POST /subscription/change`, `GET /billing/records`. **Rules:** quota checks through a single `QuotaService`. **Priority:** P4.

## M24 – Audit Logs and Activity Tracking
- **Requirements:** FR-M24-01 record auth events; -02 generation; -03 changes; -04 approvals; -05 signatures; -06 sharing; -07 downloads; -08 admin changes; -09 search; -10 tamper resistance.
- **Tamper resistance (proposed):** append-only table (no UPDATE/DELETE grants for the app role), per-record hash chaining, periodic anchor export.
- **Tables:** `audit_logs`. **Endpoints:** `GET /audit-logs`, `GET /audit-logs/{id}`, `GET /audit-logs/export`. **Screen:** SCR-033. **Priority:** P1 (essential), P3 (advanced).

## M25 – System and Organization Settings
- **Requirements:** FR-M25-01 general; -02 organization; -03 language; -04 timezone; -05 currency; -06 numbering defaults; -07 security (password policy, MFA, session); -08 notification defaults; -09 storage; -10 AI configuration; -11 feature flags.
- **Tables:** `system_settings`, `organization_settings`. **Endpoints:** `GET/PUT /settings/system`, `GET/PUT /settings/organization`, `GET /settings/features`. **Screen:** SCR-034. **Priority:** P1.

### Module dependency summary

| Module | Depends on (downward only) |
|---|---|
| M01 | M03 (user lookup), M24 (events) |
| M02 | M24 (events) only; publishes `OrganizationCreatedEvent` |
| M03 | M02 (organization IDs), M24 (events); listens to M02 events to create admin membership and default roles |
| M04–M05 | M02, M03 |
| M06–M08 | M04, M05, M13, M14 |
| M09 | M05, M06, M08, M13, M14, M18 (storage), M24 |
| M10 | M09 (via service interface), M25 |
| M11 | M09, M19 |
| M12 | M09, M18 |
| M15–M16 | M09, M11, M19, M21 (events) |
| M17 | M09, M18 |
| M20 | M18, M19 |
| M22–M23 | read-only on others |

*Cycle prevention note: M02 never calls M03. Order inside the identity layer is M02 → M03 → M01. Session revocation on user deactivation is delivered to M01 by an event published by M03, so M03 never depends on M01.*

---

# 25. Dynamic Template Architecture

## 25.1 Engine catalog (the 15 reusable engines)

| Engine | Purpose | Inputs → Outputs | Key security restriction | Extensibility |
|---|---|---|---|---|
| Category Engine | Manage category tree | Category config → visible tree | Org-scoped visibility | New attributes in JSONB |
| Document Type Engine | Type definitions and policies | Type config → resolved policy | Activation validation | Policy plug-ins |
| Template Engine | Versioned layouts | Layout JSON → immutable version | Component whitelist | New component types registered in `ComponentRegistry` |
| Form Engine | Schema for input | Field defs → form schema | Key immutability | New field types via registry |
| Validation Engine | Check values | Schema + values → errors | No code execution; declarative rules | New rule kinds |
| Calculation Engine | Derived values | Expressions + values → values | Sandboxed grammar, decimal math | New functions in whitelist |
| Conditional Rule Engine | Visibility and conditional sections | Condition + context → boolean | Same sandbox | New operators |
| Rendering Engine | Layout → output | RenderModel → PDF/DOCX/HTML | HTML sanitization | New renderers |
| Generation Engine | Orchestrates pipeline | Request → document | Idempotency, tenant scope | Pipeline stages |
| Numbering Engine | Unique numbers | Rule + context → number | Row-level lock | New tokens |
| Approval Workflow Engine | Approval state machine | Workflow + actions → state | Separation of duties | Stage types |
| Signature Workflow Engine | Signing sequence | Request + evidence → status | Hash binding | Providers |
| Export Engine | Format conversion | Document → file | Permission check | Formats |
| Localization Engine | Labels and fonts | Key + locale → text | Safe fallback | Languages |
| Branding Engine | Style tokens | Profile → style set | Asset validation | Tokens |

For every engine: **metadata** is the JSON shown below; **database** relations are in Section 30; **API** is in Section 32; **frontend** integration is the schema-driven renderer (Section 26); **errors** are returned with the engine's error code (e.g., `VAL-xxx`, `CAL-xxx`); and **processing logic** follows Section 27.

## 25.2 Metadata examples

**Category**
```json
{ "code": "HR", "name": {"en":"HR Documents","hi":"मानव संसाधन दस्तावेज़"}, "parentId": null,
  "icon": "badge", "sortOrder": 1, "visibility": {"roles": ["ALL"]}, "status": "ACTIVE", "system": true }
```

**Document type**
```json
{ "code": "CUS-EX-001", "name": "Vehicle Handover Certificate", "categoryCode": "CUS",
  "confidentiality": "INTERNAL", "defaultTemplateId": "tpl_veh_01",
  "numbering": {"ruleCode": "VHC", "allocateAt": "FINALIZE"},
  "approvalPolicy": {"mode": "OPTIONAL", "workflowId": null},
  "signaturePolicy": {"mode": "REQUIRED", "signers": ["HANDOVER_FROM", "HANDOVER_TO"], "order": "PARALLEL"},
  "exports": ["PDF", "DOCX"], "languages": ["en", "hi", "mr"], "schemaVersion": 3 }
```

**Template**
```json
{ "templateId": "tpl_veh_01", "version": 2, "status": "PUBLISHED",
  "page": {"size": "A4", "orientation": "PORTRAIT", "margins": {"top": 25, "right": 20, "bottom": 25, "left": 20}},
  "header": [{"type": "image", "ref": "branding.logo"}],
  "body": [
    {"type": "heading", "text": "Vehicle Handover Certificate"},
    {"type": "paragraph", "text": "Vehicle {{vehicleReg}} ({{make}} {{model}}) was handed over on {{handoverDate | date:'dd MMM yyyy'}}."},
    {"type": "repeatingTable", "source": "conditionItems",
     "columns": [{"header": "Item", "value": "{{row.item}}"}, {"header": "Condition", "value": "{{row.condition}}"}]},
    {"type": "section", "if": "odometer > 100000", "children": [{"type": "paragraph", "text": "High-mileage declaration applies."}]},
    {"type": "signatureBlock", "signerRole": "HANDOVER_FROM"},
    {"type": "signatureBlock", "signerRole": "HANDOVER_TO"},
    {"type": "qrCode", "value": "{{verification.url}}"}
  ],
  "footer": [{"type": "pageNumber", "format": "Page {n} of {N}"}],
  "watermark": null }
```

**Dynamic field**
```json
{ "key": "odometer", "type": "NUMBER", "label": {"en": "Odometer (km)", "hi": "ओडोमीटर (किमी)"},
  "group": "vehicle", "required": true, "default": 0, "order": 5, "helpText": {"en": "Current reading"} }
```

**Validation**
```json
{ "fieldKey": "handoverDate", "rules": [
  {"kind": "REQUIRED"},
  {"kind": "DATE_NOT_AFTER", "value": "today", "message": {"en": "Handover date cannot be in the future"}} ] }
```

**Conditional visibility**
```json
{ "targetKey": "damageNotes", "visibleIf": {"op": "EQ", "left": {"field": "hasDamage"}, "right": true} }
```

**Repeating table**
```json
{ "key": "conditionItems", "type": "REPEATING_TABLE", "minRows": 1, "maxRows": 50,
  "columns": [
    {"key": "item", "type": "TEXT", "required": true},
    {"key": "condition", "type": "DROPDOWN", "options": ["Good", "Fair", "Poor"], "required": true} ] }
```

**Calculation expression** (restricted grammar: arithmetic, comparisons, `sum()`, `round()`, `if()`, `min()`, `max()`, field references; no loops, no reflection, no I/O)
```json
{ "targetKey": "grandTotal",
  "steps": [
    {"key": "lineAmount", "scope": "ROW", "expr": "row.qty * row.rate"},
    {"key": "subtotal", "expr": "sum(items.lineAmount)"},
    {"key": "discountAmt", "expr": "round(subtotal * discountPct / 100, 2)"},
    {"key": "taxable", "expr": "subtotal - discountAmt"},
    {"key": "taxAmt", "expr": "round(taxable * taxPct / 100, 2)"},
    {"key": "grandTotal", "expr": "round(taxable + taxAmt, 2)"} ],
  "rounding": {"mode": "HALF_UP", "scale": 2} }
```

**Numbering**
```json
{ "ruleCode": "INV", "pattern": "{ORG}/INV/{FY}/{SEQ:5}", "resetPolicy": "FISCAL_YEAR",
  "allocateAt": "FINALIZE", "scope": "ORGANIZATION", "startAt": 1, "gapPolicy": "ALLOW_VOID_ENTRIES" }
```

**Approval workflow**
```json
{ "workflowId": "wf_offer", "stages": [
  {"order": 1, "name": "HR Review", "mode": "SEQUENTIAL", "approvers": [{"role": "HR_APPROVER"}]},
  {"order": 2, "name": "Finance Check", "condition": "ctc > 2000000", "mode": "ANY_OF", "approvers": [{"role": "FIN_APPROVER"}]} ],
  "slaHours": 48, "escalateTo": {"role": "ORG_ADMIN"}, "allowDelegation": true, "creatorCanApprove": false }
```

**Signature workflow**
```json
{ "signers": [{"role": "HANDOVER_FROM", "order": 1}, {"role": "HANDOVER_TO", "order": 1}],
  "level": "ELECTRONIC", "consentText": "I agree to sign this document electronically.",
  "capture": ["DRAW", "UPLOAD", "TYPED"], "externalSigners": true, "otpRequiredForExternal": true }
```

**Branding**
```json
{ "profileId": "br_main", "company": {"name": "Acme Pvt Ltd", "address": "…"},
  "logoAssetId": "ast_123", "colors": {"primary": "#0B5FFF", "text": "#1A1A1A"},
  "fonts": {"body": "Noto Sans", "devanagari": "Noto Sans Devanagari"},
  "header": {"showLogo": true}, "footer": {"text": "Confidential"}, "watermark": {"text": "DRAFT", "opacity": 0.1} }
```

**Export**
```json
{ "formats": ["PDF", "DOCX"], "pdf": {"pdfA": false, "embedFonts": true}, "docx": {"editable": true},
  "permissions": {"PDF": ["document:read"], "DOCX": ["document:update"]}, "filenamePattern": "{DOCNO}_{TYPECODE}" }
```

**Generation request / response**
```json
{ "documentTypeId": "dt_1", "templateId": "tpl_veh_01", "templateVersion": 2, "language": "en",
  "brandingProfileId": "br_main", "workspaceId": "ws_1", "formats": ["PDF"],
  "values": {"vehicleReg": "MH12AB1234", "make": "X", "model": "Y", "handoverDate": "2026-12-01",
             "odometer": 45210, "conditionItems": [{"item": "Tyres", "condition": "Good"}]} }
```
```json
{ "data": { "documentId": "doc_88", "state": "GENERATED", "number": null, "templateVersion": 2,
            "jobId": "job_21", "files": [{"format": "PDF", "fileId": "fil_5"}] },
  "meta": {"requestId": "req_abc", "timestamp": "2026-12-09T10:00:00Z"} }
```

## 25.3 Safe expression evaluation

1. Expressions are parsed by a custom grammar (or a restricted expression library configured with a whitelist); no scripting engine is embedded.
2. Only whitelisted functions and field references are allowed; no reflection, class loading, file or network access.
3. Limits: max expression length, depth, and evaluation time; exceeding them aborts with `CAL-004`.
4. Template text is HTML/Markdown-sanitized; variables are escaped by default.
5. Publishing a template runs a static check on every expression.

---

# 26. Dynamic Form Architecture

## 26.1 Field-to-widget mapping

| Field type | Flutter widget (proposed) |
|---|---|
| TEXT, EMAIL, PHONE | `DynTextField` (keyboard/validator by type) |
| TEXTAREA | `DynMultilineField` |
| RICHTEXT | `DynRichTextEditor` |
| NUMBER, DECIMAL, PERCENTAGE | `DynNumberField` (decimal-safe parsing) |
| CURRENCY | `DynCurrencyField` (currency from schema/org) |
| DATE, TIME, DATETIME | `DynDatePicker`, `DynTimePicker` |
| DROPDOWN, RADIO | `DynSelect`, `DynRadioGroup` |
| MULTISELECT, CHECKBOX, BOOLEAN | `DynMultiSelect`, `DynCheckboxGroup`, `DynSwitch` |
| FILE, IMAGE | `DynFileUpload`, `DynImageUpload` |
| SIGNATURE | `DynSignaturePad` |
| ADDRESS | `DynAddressGroup` |
| REPEATING_TABLE | `DynRepeatingTable` |
| CALCULATED | `DynReadOnlyValue` (live-updated) |

A registry maps `type → builder`. An unknown type shows a safe "unsupported field" placeholder and blocks submission with a clear message, which handles schema-version mismatches.

## 26.2 Rendering flow

```mermaid
flowchart LR
  A[Open generator] --> B[GET /document-types/{id}/schema]
  B --> C[Schema cache keyed by id+version]
  C --> D[DynamicFormRenderer]
  D --> E[Group/section layout]
  E --> F[Field widgets via registry]
  F --> G[Local rule evaluation: visibility, calc preview]
  G --> H[Autosave draft]
  H --> I[Submit → server validation → errors mapped to fields]
```

## 26.3 Behaviors

| Aspect | Specification |
|---|---|
| Layout | Groups render as cards/sections; columns collapse by breakpoint (desktop 2–3, tablet 2, mobile 1) |
| Conditional visibility | Client evaluates `visibleIf` locally for responsiveness; **server re-evaluates** and ignores hidden-field values |
| Dependencies | Dependency graph computed from calculation and rule references; changed field triggers recompute of dependents only |
| Validation | Client rules for immediate feedback; the server is authoritative; server errors keyed by field path (e.g., `conditionItems[2].item`) |
| Repeating sections | Add/remove/reorder rows; min/max enforced |
| Calculations | Client preview uses the same grammar; the server's result is canonical and replaces the preview |
| Multilingual labels | Labels resolved from schema translations by UI language, falling back to default |
| State management | One serializable `FormState` per draft; library choice pending confirmation |
| Draft autosave | Debounced save to `PUT /drafts/{id}` (server draft) with `If-Match` version; local copy kept for offline interruption |
| Schema version compatibility | Draft stores `schemaVersion`; if newer schema exists, the app offers migrate/keep-old; breaking changes require migration mapping |

---

# 27. Document Generation Architecture

## 27.1 Pipeline stages

1. **Resolve** document type, template version, branding, locale.
2. **Authorize** (permission, confidentiality, quota).
3. **Validate** inputs (schema, rules).
4. **Calculate** derived fields.
5. **Number** (at configured stage: GENERATE, SUBMIT or FINALIZE).
6. **Map** placeholders; evaluate conditional and repeating sections.
7. **Render** to requested formats.
8. **Persist** document, version, field values, files.
9. **Emit** events (audit, notification).

## 27.2 Jobs, retries, idempotency

| Concern | Design |
|---|---|
| Sync vs async | Single small document: synchronous with 202 fallback if > timeout; bulk and large exports: async |
| Idempotency | `Idempotency-Key` header stored with request hash for 24 h; replay returns the first outcome; mismatched payload → 422 |
| Retries | Exponential backoff, max 3 (configurable) for transient failures; permanent validation errors not retried |
| Recovery | Stuck jobs (heartbeat timeout) are re-queued; partial files are discarded |
| Numbering concurrency | `numbering_sequences` row locked `FOR UPDATE`; number allocated in the same transaction as the document finalization; voided numbers are recorded, not reused unless the policy allows |
| Observability | Job state, duration and error codes exposed to admin dashboards |

## 27.3 Rendering model

Template layout JSON + resolved data + branding + locale → neutral `RenderModel` (paginated blocks) → `PdfRenderer`, `DocxRenderer`, `HtmlRenderer`. Rendering differences are documented per format in M17. Visual regression tests compare PDF output to approved baselines.

---

# 28. Complete Business Workflows

Each workflow lists steps, then a diagram for the most important ones.

## 28.1 Organization onboarding
Registration → Email verification → Organization creation → Workspace setup → User invitation → Role assignment → Branding setup → Dashboard.
```mermaid
flowchart LR
  R[Register] --> V[Verify email] --> O[Create organization] --> W[Create workspace] --> I[Invite users] --> RA[Assign roles] --> B[Set branding] --> D[Dashboard]
  V -->|token expired| RS[Resend verification]
```

## 28.2 Template-based generation
```mermaid
flowchart TB
  A[Login] --> B[Select workspace] --> C[Select category] --> D[Select document type] --> E[Select published template]
  E --> F[Load dynamic fields] --> G[Enter data] --> H{Valid?}
  H -- no --> G
  H -- yes --> I[Calculate] --> J[Generate] --> K[Preview] --> L{Edit needed?}
  L -- yes --> M[Edit] --> K
  L -- no --> N{Approval required?}
  N -- yes --> O[Approval workflow] --> P{Signature required?}
  N -- no --> P
  P -- yes --> Q[Signature workflow] --> R[Finalize]
  P -- no --> R
  R --> S[Export] --> T[Store] --> U[Share optional]
```

## 28.3 Custom document type creation
Admin login → create category → create type → configure fields → validation → calculations → design template → numbering → approval and signature policies → preview → validate → publish → available for generation. Publication is blocked until: field schema valid, every template variable resolves, calculations acyclic, numbering rule valid, and at least one preview rendered with sample data.

## 28.4 AI document generation
Select category → enter prompt → provide context → AI draft → structured output validation → human review → edit → apply template → preview → optional approval/signature → finalize → export. If structured output fails validation it is rejected, never silently repaired into factual fields.

## 28.5 Bulk generation
```mermaid
flowchart LR
  A[Select template] --> B[Download sample sheet] --> C[Upload CSV/XLSX] --> D[Map columns] --> E[Validate rows] --> F[Preview] --> G[Create batch job]
  G --> H[Process records] --> I[Track progress] --> J{Failed rows?}
  J -- yes --> K[Fix and retry] --> H
  J -- no --> L[Download ZIP] --> M[Store documents]
```

## 28.6 Approval
```mermaid
flowchart TB
  A[Create document] --> B[Submit for review] --> C[Assign approver] --> D[Review]
  D --> E{Decision}
  E -- Approve --> F{More stages?}
  F -- yes --> C
  F -- no --> G[Signature or finalization]
  E -- Request changes --> H[Creator edits] --> I[Resubmit] --> C
  E -- Reject --> J[Rejected - closed]
```

## 28.7 Signature
```mermaid
flowchart TB
  A[Generated or approved document] --> B[Create signature requests] --> C[Notify signers]
  C --> D[Verify identity and authorization] --> E[Capture signature + consent]
  E --> F[Record evidence: time, IP, hash]
  F --> G{All required signed?}
  G -- no --> C
  G -- yes --> H[Verify integrity hash] --> I[Finalize]
```
Signature-only flow: skip the approval stage; the document goes from Generated directly to Pending Signature.

## 28.8 Export
Select document → check permissions → select format → resolve rendering configuration → generate export → validate file (non-empty, opens, fonts embedded) → store export → download or print.

## 28.9 Sharing
Select finalized document → set permissions → set expiry → generate token link → recipient opens → validate token/password/expiry → view or download → log access → expire or revoke.

## 28.10 Versioning
Create draft → edit → save version → compare → review → finalize → lock → amendment/replacement when required.

## 28.11 Archiving and retention
Select document → check permission → check retention policy (legal hold blocks) → archive → restore if eligible → authorized disposal after retention expiry (logged; storage object and metadata handling per policy).

## 28.12 Financial document generation
Select invoice or quotation → customer details → dynamic line items → subtotal → discount → tax → rounding → preview → allocate number at configured stage → finalize → export. Numbers are allocated only at the configured stage so abandoned drafts do not consume sequence numbers (default: finalize).

---

# 29. Document Lifecycle and State Management

## 29.1 Document states and transitions

| State | Description | Responsible | Allowed actions | Allowed transitions |
|---|---|---|---|---|
| Draft | Data entered, not generated | Creator | Edit, delete, generate | → Generated, Cancelled |
| Generated | Output rendered | Creator | Edit, regenerate, submit, request signature, finalize (if no policy) | → Pending Review, Pending Signature, Finalized, Draft, Cancelled |
| Pending Review | Submitted, awaiting assignment | System/Approver | Withdraw | → Under Review, Generated (withdraw) |
| Under Review | Reviewer/approver active | Approver | Comment, approve, reject, request changes | → Approved, Rejected, Changes Requested |
| Changes Requested | Needs edits | Creator | Edit, resubmit | → Pending Review, Cancelled |
| Rejected | Terminally declined | Approver | View, clone to new draft | → Cancelled/Archived |
| Approved | All stages passed | Creator/Signatory | Request signature, finalize | → Pending Signature, Finalized |
| Pending Signature | Awaiting first signature | Signer | Sign, decline | → Partially Signed, Signed, Cancelled |
| Partially Signed | Some signatures done | Signer | Sign | → Signed |
| Signed | All signatures captured | System | Finalize | → Finalized |
| Finalized | Immutable | System | View, export, share, amend, archive | → Archived |
| Archived | Retained, read-only | Admin | Restore (if eligible), dispose after retention | → Finalized (restore) |
| Cancelled | Withdrawn | Creator/Admin | View | → Archived |

**Policy combinations**

| Policy | Path |
|---|---|
| No approval, no signature | Draft → Generated → Finalized |
| Approval only | Generated → Pending Review → Under Review → Approved → Finalized |
| Signature only | Generated → Pending Signature → Partially Signed → Signed → Finalized |
| Both | Generated → … → Approved → Pending Signature → … → Signed → Finalized |

**Transition conditions and validation:** state changes occur only through service methods guarded by a transition table; each requires the relevant permission, passes validation (e.g., all required fields present, all signatures obtained), writes an audit event (`DOCUMENT_STATE_CHANGED` with from/to), and is transactional. Invalid transitions return 409 `INVALID_STATE_TRANSITION`. **Recovery:** if a transition's side effects fail, the transaction rolls back and the state is unchanged; stuck async steps are retried by the job recovery process. **Editing during Pending Review/Signature:** locked; an edit requires withdrawing, which invalidates pending approvals/signatures.

```mermaid
stateDiagram-v2
  [*] --> Draft
  Draft --> Generated
  Draft --> Cancelled
  Generated --> PendingReview
  Generated --> PendingSignature
  Generated --> Finalized
  Generated --> Cancelled
  PendingReview --> UnderReview
  PendingReview --> Generated: withdraw
  UnderReview --> Approved
  UnderReview --> Rejected
  UnderReview --> ChangesRequested
  ChangesRequested --> PendingReview: resubmit
  Approved --> PendingSignature
  Approved --> Finalized
  PendingSignature --> PartiallySigned
  PendingSignature --> Signed
  PartiallySigned --> Signed
  Signed --> Finalized
  Finalized --> Archived
  Archived --> Finalized: restore
  Rejected --> Archived
  Cancelled --> Archived
```

**Finalized immutability:** content, field values and template version are frozen; a content hash is stored. Corrections happen through an **amendment** (new document linked to the original with reason and its own workflow) or **replacement** (original marked superseded, never deleted).

## 29.2 Other lifecycles

| Entity | States and transitions |
|---|---|
| Template | Draft → Validated → Published → Archived (Published immutable; edits create a new Draft version; Archived → Draft allowed via new version) |
| Generation job | Queued → Running → Succeeded / Failed → (Retrying → Running) / Cancelled |
| Bulk job | Uploaded → Mapped → Validated → Queued → Running → Completed / CompletedWithErrors / Failed / Cancelled |
| Approval request | Pending → InProgress → Approved / Rejected / ChangesRequested / Escalated / Withdrawn |
| Signature request | Pending → Notified → Signed / Declined / Expired / Cancelled |
| Export job | Queued → Running → Succeeded / Failed |
| Share link | Active → Expired / Revoked |

```mermaid
stateDiagram-v2
  [*] --> Draft
  Draft --> Validated
  Validated --> Draft: edit
  Validated --> Published
  Published --> Archived
  Archived --> [*]
```
```mermaid
stateDiagram-v2
  [*] --> Queued
  Queued --> Running
  Running --> Succeeded
  Running --> Failed
  Failed --> Queued: retry
  Queued --> Cancelled
  Running --> Cancelled
  Succeeded --> [*]
```

---

# 30. Database Design

## 30.1 Strategy

| Topic | Decision (proposed) |
|---|---|
| Database | PostgreSQL (version pending confirmation) |
| Normalization | Core business data in 3NF; dynamic metadata (layouts, field config, policies) in JSONB |
| JSONB use | Only for schema-less metadata (template layout, field options, policy config, AI payloads). Anything filtered or joined on regularly is a real column. GIN indexes only where queried |
| Tenant isolation | `organization_id UUID NOT NULL` on every tenant-owned table; composite indexes lead with it; repositories require it; optional PostgreSQL RLS as defence in depth |
| Primary keys | UUID (v7 or random, pending decision) |
| Audit columns | `created_at`, `created_by`, `updated_at`, `updated_by`, `version` (optimistic lock) on mutable tables |
| Soft deletion | `deleted_at` on user-facing entities; documents use `archived_at` + state; hard deletion only via retention disposal |
| Locking | Optimistic (`version`) for documents/templates; pessimistic (`FOR UPDATE`) for numbering sequences and job claims (`SKIP LOCKED`) |
| Transactions | Service-method boundary (`@Transactional`); file writes happen after DB commit with compensating cleanup or via outbox-style job rows |
| Backup | Daily full + WAL/PITR (proposed), encrypted, restore tested quarterly |
| Performance | Pagination on all lists, indexes below, partitioning of `audit_logs` and `share_access_logs` by month if volume demands |

## 30.2 Table inventory (consolidated)

Tenant ownership: **T** = tenant-owned (`organization_id`), **G** = global/platform.

| # | Table | Purpose | Tenant | Module |
|---|---|---|---|---|
| 1 | organizations | Tenant root | G (is the tenant) | M02 |
| 2 | workspaces | Workspaces incl. personal | T | M02 |
| 3 | departments | Departments | T | M02 |
| 4 | users | Accounts | G (membership links to orgs) | M03 |
| 5 | roles | System and custom roles | T / G for system | M03 |
| 6 | permissions | Permission catalog | G | M03 |
| 7 | role_permissions | Role ↔ permission | T | M03 |
| 8 | user_roles | User ↔ role with scope | T | M03 |
| 9 | workspace_memberships | User ↔ workspace/department | T | M02 |
| 10 | invitations | Invites | T | M03 |
| 11 | auth_sessions | Sessions | T | M01 |
| 12 | refresh_tokens | Hashed refresh tokens | T | M01 |
| 13 | password_reset_tokens, email_verification_tokens, mfa_credentials | Auth support | G | M01 |
| 14 | categories | Category tree | T / G (system) | M04 |
| 15 | document_types | Type definitions | T / G | M05 |
| 16 | templates | Template headers | T / G | M06 |
| 17 | template_versions | Immutable versions with layout JSONB | T | M06/M07 |
| 18 | field_definitions | Fields per type schema version | T | M08 |
| 19 | validation_rules | Rules | T | M08 |
| 20 | calculation_rules | Calculations | T | M08 |
| 21 | conditional_rules | Visibility/conditional | T | M08 |
| 22 | numbering_rules | Number patterns | T | M09 |
| 23 | numbering_sequences | Counters | T | M09 |
| 24 | documents | Document headers | T | M09/M18 |
| 25 | document_versions | Versions with content hash | T | M19 |
| 26 | document_field_values | Entered values (JSONB per version) | T | M09 |
| 27 | generation_jobs, generation_errors | Job tracking | T | M09 |
| 28 | bulk_jobs, bulk_job_records | Batch | T | M12 |
| 29 | branding_profiles | Branding | T | M13 |
| 30 | languages, template_translations, field_label_translations | i18n | G / T | M14 |
| 31 | approval_workflows, approval_stages | Definitions | T | M15 |
| 32 | approval_requests, approval_actions | Runtime | T | M15 |
| 33 | signature_requests, signature_evidence | Signing | T | M16 |
| 34 | export_jobs, export_files | Exports | T | M17 |
| 35 | file_metadata | Stored objects | T | M18 |
| 36 | folders, tags, document_tags, favorites | Organization | T | M18 |
| 37 | document_access_grants | Document-level ACL | T | M18 |
| 38 | share_links, share_access_logs | Sharing | T | M20 |
| 39 | notifications, notification_preferences, notification_deliveries | Notifications | T | M21 |
| 40 | ai_generation_requests, ai_usage_records | AI | T | M10 |
| 41 | subscription_plans | Plans | G | M23 |
| 42 | subscriptions, usage_limits, billing_records | Billing | T | M23 |
| 43 | audit_logs | Append-only events | T | M24 |
| 44 | system_settings | Platform settings | G | M25 |
| 45 | organization_settings | Org settings | T | M25 |
| 46 | idempotency_keys | Replay protection | T | common |

## 30.3 Representative SQL schema definitions

```sql
CREATE TABLE organizations (
  id            UUID PRIMARY KEY,
  name          VARCHAR(200) NOT NULL,
  slug          VARCHAR(80)  NOT NULL UNIQUE,
  status        VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE','SUSPENDED','CLOSED')),
  settings      JSONB        NOT NULL DEFAULT '{}',
  created_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
  updated_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
  version       BIGINT       NOT NULL DEFAULT 0
);

CREATE TABLE users (
  id               UUID PRIMARY KEY,
  email            VARCHAR(320) NOT NULL,
  email_normalized VARCHAR(320) NOT NULL UNIQUE,
  password_hash    VARCHAR(255) NOT NULL,
  full_name        VARCHAR(200) NOT NULL,
  status           VARCHAR(20)  NOT NULL DEFAULT 'PENDING' CHECK (status IN ('PENDING','ACTIVE','DEACTIVATED','LOCKED')),
  email_verified   BOOLEAN      NOT NULL DEFAULT false,
  failed_logins    INT          NOT NULL DEFAULT 0,
  created_at       TIMESTAMPTZ  NOT NULL DEFAULT now(),
  updated_at       TIMESTAMPTZ  NOT NULL DEFAULT now(),
  version          BIGINT       NOT NULL DEFAULT 0
);

CREATE TABLE document_types (
  id              UUID PRIMARY KEY,
  organization_id UUID REFERENCES organizations(id),          -- NULL = system type
  category_id     UUID NOT NULL REFERENCES categories(id),
  code            VARCHAR(40) NOT NULL,
  name            VARCHAR(200) NOT NULL,
  confidentiality VARCHAR(20) NOT NULL DEFAULT 'INTERNAL'
                  CHECK (confidentiality IN ('PUBLIC','INTERNAL','CONFIDENTIAL','STRICT')),
  config          JSONB NOT NULL DEFAULT '{}',                -- numbering, approval, signature, export
  schema_version  INT   NOT NULL DEFAULT 1,
  status          VARCHAR(20) NOT NULL DEFAULT 'DRAFT' CHECK (status IN ('DRAFT','ACTIVE','ARCHIVED')),
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(), updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  version BIGINT NOT NULL DEFAULT 0,
  UNIQUE (organization_id, code)
);

CREATE TABLE template_versions (
  id              UUID PRIMARY KEY,
  organization_id UUID,
  template_id     UUID NOT NULL REFERENCES templates(id),
  version_no      INT  NOT NULL,
  status          VARCHAR(20) NOT NULL CHECK (status IN ('DRAFT','VALIDATED','PUBLISHED','ARCHIVED')),
  layout          JSONB NOT NULL,
  schema_version  INT NOT NULL,
  published_at    TIMESTAMPTZ,
  created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
  UNIQUE (template_id, version_no)
);
-- Immutability of PUBLISHED rows is enforced in the service layer and by a trigger rejecting UPDATE of layout when status='PUBLISHED'.

CREATE TABLE documents (
  id               UUID PRIMARY KEY,
  organization_id  UUID NOT NULL REFERENCES organizations(id),
  workspace_id     UUID NOT NULL REFERENCES workspaces(id),
  document_type_id UUID NOT NULL REFERENCES document_types(id),
  template_version_id UUID REFERENCES template_versions(id),
  document_number  VARCHAR(100),
  title            VARCHAR(300),
  state            VARCHAR(30) NOT NULL CHECK (state IN ('DRAFT','GENERATED','PENDING_REVIEW','UNDER_REVIEW','CHANGES_REQUESTED','REJECTED','APPROVED','PENDING_SIGNATURE','PARTIALLY_SIGNED','SIGNED','FINALIZED','ARCHIVED','CANCELLED')),
  confidentiality  VARCHAR(20) NOT NULL,
  language         VARCHAR(10) NOT NULL DEFAULT 'en',
  current_version_id UUID,
  supersedes_id    UUID REFERENCES documents(id),
  finalized_at     TIMESTAMPTZ,
  archived_at      TIMESTAMPTZ,
  created_by       UUID NOT NULL REFERENCES users(id),
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(), updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  version BIGINT NOT NULL DEFAULT 0
);
CREATE UNIQUE INDEX uq_documents_number ON documents (organization_id, document_type_id, document_number) WHERE document_number IS NOT NULL;
CREATE INDEX ix_documents_org_state ON documents (organization_id, workspace_id, state);
CREATE INDEX ix_documents_org_created ON documents (organization_id, created_at DESC);

CREATE TABLE document_versions (
  id UUID PRIMARY KEY, organization_id UUID NOT NULL, document_id UUID NOT NULL REFERENCES documents(id),
  version_no INT NOT NULL, content JSONB NOT NULL, field_values JSONB NOT NULL,
  content_hash CHAR(64) NOT NULL, created_by UUID NOT NULL, created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  UNIQUE (document_id, version_no)
);

CREATE TABLE numbering_sequences (
  id UUID PRIMARY KEY, organization_id UUID NOT NULL, rule_id UUID NOT NULL REFERENCES numbering_rules(id),
  period_key VARCHAR(20) NOT NULL, last_value BIGINT NOT NULL DEFAULT 0,
  UNIQUE (rule_id, period_key)
);
-- Allocation: SELECT ... FOR UPDATE on this row, increment, commit with the document.

CREATE TABLE audit_logs (
  id BIGSERIAL PRIMARY KEY, organization_id UUID, actor_id UUID, event_type VARCHAR(80) NOT NULL,
  entity_type VARCHAR(60), entity_id UUID, details JSONB, ip INET, occurred_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  prev_hash CHAR(64), record_hash CHAR(64) NOT NULL
);
CREATE INDEX ix_audit_org_time ON audit_logs (organization_id, occurred_at DESC);
CREATE INDEX ix_audit_entity ON audit_logs (organization_id, entity_type, entity_id);

CREATE TABLE share_links (
  id UUID PRIMARY KEY, organization_id UUID NOT NULL, document_id UUID NOT NULL REFERENCES documents(id),
  token_hash CHAR(64) NOT NULL UNIQUE, password_hash VARCHAR(255), expires_at TIMESTAMPTZ NOT NULL,
  allow_download BOOLEAN NOT NULL DEFAULT false, status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE','EXPIRED','REVOKED')),
  created_by UUID NOT NULL, created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
```

Other tables follow the same conventions (UUID PK, `organization_id`, audit columns, `CHECK` for enumerations, indexes on `(organization_id, foreign key)` and on common filters). Full column-level DDL for the remaining tables is **not yet written** (Appendix A).

## 30.4 ER diagram (core)

```mermaid
erDiagram
  ORGANIZATIONS ||--o{ WORKSPACES : has
  ORGANIZATIONS ||--o{ DEPARTMENTS : has
  ORGANIZATIONS ||--o{ DOCUMENT_TYPES : owns
  USERS }o--o{ ORGANIZATIONS : "member via workspace_memberships"
  USERS ||--o{ USER_ROLES : has
  ROLES ||--o{ USER_ROLES : granted
  ROLES ||--o{ ROLE_PERMISSIONS : includes
  PERMISSIONS ||--o{ ROLE_PERMISSIONS : in
  CATEGORIES ||--o{ DOCUMENT_TYPES : groups
  DOCUMENT_TYPES ||--o{ FIELD_DEFINITIONS : defines
  DOCUMENT_TYPES ||--o{ TEMPLATES : uses
  TEMPLATES ||--o{ TEMPLATE_VERSIONS : versions
  DOCUMENT_TYPES ||--o{ DOCUMENTS : instances
  TEMPLATE_VERSIONS ||--o{ DOCUMENTS : renders
  DOCUMENTS ||--o{ DOCUMENT_VERSIONS : history
  DOCUMENTS ||--o{ APPROVAL_REQUESTS : reviewed
  APPROVAL_REQUESTS ||--o{ APPROVAL_ACTIONS : actions
  DOCUMENTS ||--o{ SIGNATURE_REQUESTS : signed
  SIGNATURE_REQUESTS ||--o{ SIGNATURE_EVIDENCE : evidence
  DOCUMENTS ||--o{ EXPORT_JOBS : exported
  DOCUMENTS ||--o{ SHARE_LINKS : shared
  DOCUMENTS ||--o{ DOCUMENT_TAGS : tagged
  TAGS ||--o{ DOCUMENT_TAGS : used
  BULK_JOBS ||--o{ BULK_JOB_RECORDS : rows
  ORGANIZATIONS ||--o{ BRANDING_PROFILES : brands
  ORGANIZATIONS ||--o{ SUBSCRIPTIONS : subscribes
  SUBSCRIPTION_PLANS ||--o{ SUBSCRIPTIONS : plan
```

*Component notes:* Module-wise ER diagrams are not separately drawn in this draft; the core diagram above covers the primary relationships.

## 30.5 Indexing, migration and operations

| Topic | Strategy |
|---|---|
| Indexing | Tenant-leading composites; partial unique indexes for numbering; GIN on JSONB only where queried; trigram index for document title search (P2) |
| Migrations | Flyway versioned SQL, forward-only, reviewed in PR; repeatable scripts for seed data |
| Proposed migration sequence | V001 base/common → V002 org/workspace/dept → V003 users/roles/permissions + seed → V004 auth tokens → V005 categories + system seed → V006 document_types/fields/rules → V007 templates/versions → V008 numbering → V009 documents/versions/values/jobs → V010 storage/files/folders/tags → V011 audit → V012 settings → V013 branding/i18n → V014 bulk → V015 approval → V016 signature → V017 export → V018 sharing → V019 notifications → V020 AI → V021 billing → V022 indexes/RLS |
| Concurrency | Optimistic `version` column; HTTP `If-Match`/409 on conflict; numbering and job-claim via row locks |
| Retention | Documents: per type policy; audit: ≥ configurable years (proposed 7, needs approval); share logs: 1 year; sessions: 90 days after expiry |

---

# 31. Data Dictionary

Selected core tables are described at column level in Section 30.3. The data dictionary below defines shared vocabularies and enumerations used across the schema.

| Name | Type | Allowed values / format | Used in |
|---|---|---|---|
| `confidentiality` | VARCHAR(20) | PUBLIC, INTERNAL, CONFIDENTIAL, STRICT | document_types, documents |
| `document.state` | VARCHAR(30) | See Section 29.1 | documents |
| `field.type` | VARCHAR(30) | TEXT, TEXTAREA, RICHTEXT, NUMBER, DECIMAL, CURRENCY, PERCENTAGE, EMAIL, PHONE, DATE, TIME, DATETIME, DROPDOWN, MULTISELECT, RADIO, CHECKBOX, BOOLEAN, FILE, IMAGE, SIGNATURE, ADDRESS, REPEATING_TABLE, CALCULATED | field_definitions |
| `job.state` | VARCHAR(20) | QUEUED, RUNNING, SUCCEEDED, FAILED, CANCELLED | generation_jobs, export_jobs |
| `template.status` | VARCHAR(20) | DRAFT, VALIDATED, PUBLISHED, ARCHIVED | template_versions |
| `share.status` | VARCHAR(20) | ACTIVE, EXPIRED, REVOKED | share_links |
| `signature.level` | VARCHAR(20) | CAPTURED_IMAGE, ELECTRONIC, CERTIFICATE_BASED | signature_requests |
| `language` | VARCHAR(10) | BCP-47: en, hi, mr | documents, templates |
| `id` | UUID | RFC 4122 | all |
| timestamps | TIMESTAMPTZ | stored in UTC | all |

Column-level dictionary for the remaining ~35 tables is **not yet written** (Appendix A).

---

# 32. REST API Documentation

## 32.1 Standard contracts

**Base path** `/api/v1`. JSON (UTF-8). Auth: `Authorization: Bearer <access token>`. Tenant is derived from the token plus `X-Workspace-Id` header where workspace-scoped.

**Success**
```json
{ "data": { }, "meta": { "requestId": "req_1", "timestamp": "2026-12-09T10:00:00Z" } }
```
**Paginated** (query: `page` (0-based), `size` (≤ 100), `sort=field,asc|desc`, filters by field)
```json
{ "data": [ ], "page": { "number": 0, "size": 20, "totalElements": 134, "totalPages": 7 }, "meta": { } }
```
**Error** (all error classes)
```json
{ "error": { "code": "VALIDATION_FAILED", "message": "One or more fields are invalid", "status": 422,
             "details": [ { "field": "values.odometer", "code": "NUMBER_MIN", "message": "Must be ≥ 0" } ],
             "requestId": "req_1" } }
```

| Case | HTTP | `error.code` |
|---|---|---|
| Validation error | 422 (400 for malformed JSON) | `VALIDATION_FAILED` / `MALFORMED_REQUEST` |
| Unauthenticated / expired token | 401 | `UNAUTHENTICATED`, `TOKEN_EXPIRED` |
| Forbidden | 403 | `FORBIDDEN` |
| Not found (also used to avoid leaking cross-tenant existence) | 404 | `NOT_FOUND` |
| Conflict (duplicate, version mismatch) | 409 | `CONFLICT`, `VERSION_MISMATCH` |
| Invalid state transition | 409 | `INVALID_STATE_TRANSITION` |
| Rate limited | 429 + `Retry-After` | `RATE_LIMITED` |
| Async accepted | 202 + `Location: /api/v1/jobs/{id}` | — |
| File upload | `multipart/form-data`; size/type limits; 413/415 on violation | `FILE_TOO_LARGE`, `UNSUPPORTED_MEDIA_TYPE` |
| File download | `200` stream with `Content-Disposition`; `Cache-Control: no-store` for private files | — |
| Idempotency | `Idempotency-Key` on POST generate/export/bulk start; replay returns original with `Idempotent-Replay: true` | `IDEMPOTENCY_KEY_REUSED` |

**Async job response**
```json
{ "data": { "jobId": "job_21", "state": "RUNNING", "progress": 40, "resultUrl": null, "errors": [] } }
```

## 32.2 Endpoint inventory

All endpoints below require authentication unless marked **Public**. Permissions in parentheses. Details for per-module endpoints are in Section 24; this table is the consolidated inventory.

| Module | Method | URL | Purpose | Permission |
|---|---|---|---|---|
| M01 | POST | /auth/register | Register | Public |
| M01 | POST | /auth/verify-email | Verify | Public |
| M01 | POST | /auth/login | Login | Public |
| M01 | POST | /auth/refresh | Rotate tokens | Public (refresh token) |
| M01 | POST | /auth/logout | Logout | Authenticated |
| M01 | POST | /auth/forgot-password, /auth/reset-password | Reset | Public |
| M01 | GET/DELETE | /auth/sessions, /auth/sessions/{id} | Sessions | Authenticated |
| M02 | POST/GET | /organizations | Create/list | `org:*` |
| M02 | GET/PATCH | /organizations/{id} | Read/update | `org:read/update` |
| M02 | POST/GET/PATCH | /workspaces | Workspace CRUD | `workspace:manage` |
| M02 | POST/DELETE | /workspaces/{id}/members | Membership | `workspace:manage` |
| M02 | POST/GET/PATCH | /departments | Departments | `workspace:manage` |
| M03 | POST | /users/invitations | Invite | `user:invite` |
| M03 | GET/PATCH | /users, /users/{id} | List/update | `user:read/update` |
| M03 | POST | /users/{id}/deactivate, /activate | Status | `user:deactivate` |
| M03 | GET/POST/PUT | /roles, /roles/{id}/permissions | Roles | `role:manage` |
| M03 | GET | /permissions, /users/me/permissions | Catalog | Authenticated |
| M04 | POST/GET/PATCH | /categories… | Categories | `category:*` |
| M05 | POST/GET/PATCH | /document-types… | Types | `doctype:*` |
| M06 | POST/GET/PATCH | /templates… | Templates | `template:*` |
| M07 | PUT/POST | /templates/{id}/versions/{v}/layout, /validate, /preview | Builder | `template:update` |
| M08 | GET/PUT/POST | /document-types/{id}/schema… | Form schema | `form:manage` |
| M09 | POST | /documents/generate, /documents/validate | Generate | `generate:run` |
| M09 | GET/POST | /jobs/{id}, /jobs/{id}/retry | Jobs | owner or `generate:run` |
| M10 | POST/GET | /ai/drafts, /ai/rewrite, /ai/translate, /ai/usage | AI | `ai:use` |
| M11 | GET/PUT/POST | /documents/{id}/content, /regenerate, /preview | Editor | `document:update` |
| M12 | POST/GET | /bulk/jobs… | Bulk | `bulk:run` |
| M13 | POST/GET/PATCH | /branding-profiles… | Branding | `branding:manage` |
| M14 | GET/PUT | /languages, /templates/{id}/translations/{lang} | i18n | `template:update` |
| M15 | POST/GET | /documents/{id}/submit, /approvals/… | Approval | `approval:*` |
| M16 | POST/GET | /documents/{id}/signature-requests, /signatures/requests/{id}/sign | Signing | `signature:*` |
| M17 | POST/GET | /documents/{id}/exports, /exports/{id}/download | Export | `export:run` |
| M18 | GET/POST | /documents, /documents/{id}, /folders, /files/{id}/download | Management | `document:*` |
| M19 | GET/POST | /documents/{id}/versions…, /amendments | Versions | `document:read/update` |
| M20 | POST/GET/DELETE; Public GET | /documents/{id}/shares, /shares/{id}; /public/shares/{token}; /public/verify/{code} | Sharing | `share:*`; public endpoints rate-limited |
| M21 | GET/POST/PUT | /notifications… | Notifications | Authenticated |
| M22 | GET | /dashboard/summary, /analytics/* | Reports | `analytics:read` |
| M23 | GET/POST | /plans, /subscription, /billing/records | Billing | `subscription:manage` |
| M24 | GET | /audit-logs… | Audit | `audit:read` |
| M25 | GET/PUT | /settings/system, /settings/organization, /settings/features | Settings | `settings:manage` |

## 32.3 Selected endpoint examples

**POST /auth/login**
```json
{ "email": "hr@acme.example", "password": "••••••••••", "deviceName": "Chrome on Windows" }
```
```json
{ "data": { "accessToken": "<jwt>", "expiresIn": 900, "refreshToken": "<opaque>", "user": { "id": "usr_1", "fullName": "A. Sharma" } } }
```
Errors: 401 `INVALID_CREDENTIALS`, 423 `ACCOUNT_LOCKED`, 429.

**POST /documents/generate** — headers: `Idempotency-Key`, `X-Workspace-Id`. Body and response as in Section 25.2. Success: 201 (sync) or 202 (async). Errors: 422 validation, 403, 404, 409 `INVALID_STATE_TRANSITION`, 402/429 for quota (proposed `QUOTA_EXCEEDED`).

**POST /documents/{id}/submit**
```json
{ "workflowId": "wf_offer", "note": "Please review" }
```
```json
{ "data": { "approvalRequestId": "apr_5", "state": "PENDING_REVIEW" } }
```

**POST /documents/{id}/shares**
```json
{ "expiresAt": "2026-12-31T23:59:59Z", "password": "optional", "allowDownload": false }
```
```json
{ "data": { "shareId": "shr_9", "url": "https://app.example/s/<token>", "expiresAt": "2026-12-31T23:59:59Z" } }
```
(The raw token is shown once.)

Request/response examples for every other endpoint are **not yet written** (Appendix A).

## 32.4 OpenAPI strategy

springdoc generates the spec from annotated controllers and DTOs; spec published per environment (disabled or auth-protected in production); contract diffs checked in CI; Postman collection exported from the spec and stored under `backend/postman/`.

---

# 33. UI/UX Documentation

## 33.1 Screen inventory

Roles: SA = Super Admin, OA = Org Admin, WA = Workspace Admin, TD = Template Designer, DC = Document Creator, RV = Reviewer, AP = Approver, SG = Signatory, VW = Viewer, IU = Individual.

| ID | Screen | Purpose | Roles | Key APIs |
|---|---|---|---|---|
| SCR-001 | Splash | Boot, token check | All | /auth/refresh |
| SCR-002 | Login | Authenticate | Public | /auth/login |
| SCR-003 | Registration | Create account | Public | /auth/register |
| SCR-004 | Forgot Password | Reset | Public | /auth/forgot-password |
| SCR-005 | Email Verification | Verify | Public | /auth/verify-email |
| SCR-006 | Organization Setup | Create org | New user | /organizations |
| SCR-007 | Workspace Selection | Choose workspace | All | /workspaces |
| SCR-008 | User Management | Invite/manage | OA, WA | /users |
| SCR-009 | Role Management | Roles | OA | /roles |
| SCR-010 | Permission Management | Assign permissions | OA | /roles/{id}/permissions |
| SCR-011 | User Profile | Own profile | All | /users/me |
| SCR-012 | Category Management | Categories | OA, TD | /categories |
| SCR-013 | Document Type Management | Types | OA, TD | /document-types |
| SCR-014 | Template Gallery | Browse templates | All | /templates |
| SCR-015 | Template Details | Template info/versions | TD, DC | /templates/{id} |
| SCR-016 | Template Builder | Design | TD | layout APIs |
| SCR-017 | Dynamic Form Builder | Fields | TD | schema APIs |
| SCR-018 | Document Generator | Dynamic form | DC, IU | /schema, /generate |
| SCR-019 | AI Document Generator | AI drafting | DC, IU | /ai/* |
| SCR-020 | Document Editor | Edit | DC | /content |
| SCR-021 | Document Preview | Preview | DC, RV, AP, VW | /preview |
| SCR-022 | Bulk Generation | Upload/map | DC | /bulk/* |
| SCR-023 | Bulk Job Progress | Track | DC | /bulk/jobs/{id} |
| SCR-024 | Document Management | List/search | All | /documents |
| SCR-025 | Document Details | Metadata/actions | All | /documents/{id} |
| SCR-026 | Document Version History | Versions | DC, AP | /versions |
| SCR-027 | Approval Inbox | Pending approvals | RV, AP | /approvals/inbox |
| SCR-028 | Approval Details | Decide | RV, AP | /approvals/{id} |
| SCR-029 | Signature Requests | List | SG | /signatures/requests |
| SCR-030 | Signature Capture | Sign | SG | /sign |
| SCR-031 | Branding Settings | Branding | OA | /branding-profiles |
| SCR-032 | Export Settings | Formats | OA, DC | /exports |
| SCR-033 | Share Document | Links | DC, OA | /shares |
| SCR-034 | Notifications | Inbox | All | /notifications |
| SCR-035 | Analytics (and Dashboard SCR-036) | Reports | OA, WA | /analytics |
| SCR-037 | Subscription Plans | Plans | OA | /plans |
| SCR-038 | Billing History | Invoices | OA | /billing/records |
| SCR-039 | Audit Logs | Search | OA, auditors | /audit-logs |
| SCR-040 | System Settings | Settings | OA | /settings |
| SCR-S01…S09 | Platform Dashboard; Organization Mgmt; Global Users; Global Categories; Global Templates; Plan Mgmt; Platform Usage Analytics; System Configuration; Security and Audit Monitoring | Platform admin | SA | platform endpoints |

*Note:* Module blocks in Section 24 reference earlier provisional screen numbers; this table is the authoritative numbering and the two must be reconciled in the next revision (listed in Appendix A).

## 33.2 Common screen behaviors

| State | Standard behavior |
|---|---|
| Loading | Skeleton placeholders; no layout shift |
| Empty | Illustration + explanation + primary action (e.g., "Create your first template") |
| Error | Inline message with retry; request ID shown for support |
| Success | Snackbar/toast; navigate to the created item where relevant |
| Permission restricted | Hidden actions for no permission; direct URL access shows 403 screen |
| Responsive | Desktop ≥ 1024 px: sidebar + content (+ right panel); Tablet 600–1023: collapsible rail; Mobile < 600: bottom nav, single column, full-screen dialogs |
| Accessibility | Semantic labels, focus order, contrast AA, scalable text |

## 33.3 Wireframes (text)

**Document Generator (SCR-018), desktop**
```text
+----------------------------------------------------------------------------------+
| Top bar: Workspace ▾   Search            Notifications  Profile                   |
+----------+-----------------------------------------------+-----------------------+
| Sidebar  | Offer Letter  [Template v3 ▾] [Lang: EN ▾]      | Live preview          |
|          | ┌ Candidate ───────────────────────────────┐   | ┌───────────────────┐ |
|          | │ Name [__________]  Email [__________]    │   | │  (A4 page preview) │ |
|          | └───────────────────────────────────────────┘   | │                   │ |
|          | ┌ Compensation ────────────────────────────┐   | │                   │ |
|          | │ Basic [______]  HRA [______]  CTC 12,00,000│   | └───────────────────┘ |
|          | └───────────────────────────────────────────┘   |                       |
|          | [Save draft]            [Validate] [Generate]   | Errors / warnings     |
+----------+-----------------------------------------------+-----------------------+
```

**Template Builder (SCR-016)**
```text
+----------------------------------------------------------------------------------+
| [Save] [Undo] [Redo] [Preview] [Validate] [Publish]            Template: Offer v3 |
+--------------+-------------------------------------------+----------------------+
| Components   |                Page 1 canvas              | Properties           |
| ▸ Text       |   ┌──────────────────────────────┐        | Selected: Paragraph  |
| ▸ Table      |   │ {{logo}}                     │        | Font [Noto Sans ▾]   |
| ▸ Image      |   │ Dear {{candidateName}},       │        | Size [11]  Align [L] |
| ▸ Variable   |   │ ...                          │        | Visible if [ ... ]   |
| ▸ Section    |   └──────────────────────────────┘        |                      |
| ▸ QR / Sign  |   [+ Add page]                            | Validation panel ⚠ 0 |
+--------------+-------------------------------------------+----------------------+
```
On tablets the property panel becomes a bottom sheet. On phones the builder is **view/limited-edit** (text and variable edits, publish disabled); full layout design requires tablet/desktop. This is a documented limitation.

**Approval Details (SCR-028)**: left = document preview; right = stage timeline, comment box, buttons *Approve / Request changes / Reject / Delegate*.

**Signature Capture (SCR-030)**: document summary, consent checkbox, signature pad (draw/upload/type), *Clear*, *Sign*; shows signer identity and timestamp after signing.

Wireframes for other screens, and per-screen field/validation/action tables, are **not yet written** (Appendix A).

## 33.4 Template builder UI requirements

| Area | Requirement |
|---|---|
| Left sidebar | Component palette, dynamic field list from schema, drag sources |
| Canvas | Page rendering with margin guides, snapping, multi-page |
| Right sidebar | Properties: typography, spacing, visibility rule, binding |
| Toolbar | Save, preview, publish, undo, redo, zoom |
| Validation panel | Lists errors/warnings with click-to-select |
| Undo/redo | Client-side command history (capped) |
| Autosave | Draft version autosave every N seconds (proposed 30) |

---

# 34. Security Architecture

No regulatory compliance or certification is claimed. Controls below are proposed and must be verified by testing.

## 34.1 Control summary

| Area | Control |
|---|---|
| Authentication | Short-lived JWT access tokens (proposed 15 min); rotating single-use refresh tokens stored hashed; optional TOTP MFA; lockout and rate limiting |
| Token handling | Reuse of a rotated refresh token revokes the whole session family; logout and deactivation revoke sessions server-side |
| Passwords | BCrypt (or approved alternative), policy enforcement, breached-password check (optional) |
| RBAC / tenant isolation | Permission checks via method security; tenant context mandatory in repositories; cross-tenant tests in CI |
| Document-level authorization | Confidentiality tiers + access grants; strict-confidential requires explicit grant |
| API security | Input validation, uniform errors, idempotency keys, request size limits, per-IP and per-user rate limits |
| Transport | TLS everywhere; HSTS on web |
| Encryption at rest | Database and storage encryption (provider-level or application-level for strict-confidential documents; pending decision) |
| File upload | Allow-list of MIME types verified by content sniffing; size limits; randomized storage keys; malware scan hook (ClamAV-style, proposed) before a file becomes usable; images re-encoded |
| Injection | Parameterized queries via JPA; no dynamic SQL from user data |
| XSS | Output encoding; sanitization of rich text/HTML templates with an allow-list; CSP on web client |
| CSRF | Bearer-token API (no cookie auth) minimizes CSRF; if cookies are introduced, SameSite + CSRF tokens |
| CORS | Explicit allow-list of origins per environment |
| Template/expressions | Sandboxed grammar (Section 25.3); no scripts; limits on size, depth, time |
| AI | Prompt-injection defences: user data is delimited and treated as data, system instructions fixed, outputs schema-validated, no tool or network access from model output, PII minimization, per-org opt-in, provider data-retention terms reviewed |
| Sharing | ≥128-bit random tokens stored hashed, expiry, optional password, revocation, rate limiting, access logging |
| Signature integrity | Document content hash frozen at signing; evidence record (identity, timestamp, IP, device, consent text, hash); signed content changes void pending signatures |
| Audit | Append-only, hash-chained, restricted DB privileges |
| Secrets | Environment/secret manager; never in repo; rotation policy |
| Backups | Encrypted, access-controlled, restore-tested |
| Retention | Per-type policies; legal hold support |
| Account recovery | Time-limited single-use tokens; generic responses; notification of changes |
| Monitoring and incident response | Alerts on auth anomalies, job failures, unusual downloads; incident runbook with severity levels, containment, notification, post-mortem |

## 34.2 Threat model (STRIDE-oriented, summary)

| Threat | Example | Mitigation |
|---|---|---|
| Spoofing | Stolen token | Short expiry, rotation, MFA, session revocation |
| Tampering | Edit finalized document | Immutability, hashes, audit chain |
| Repudiation | Signer denies signing | Evidence record, consent text, timestamps |
| Information disclosure | Cross-tenant read; guessable share link | Tenant filters/RLS, random tokens, 404 for foreign IDs |
| Denial of service | Mass bulk jobs | Quotas, rate limits, job caps |
| Elevation of privilege | Custom role escalation; template expression abuse | Escalation guard, sandbox |
| Fraudulent official documents | Fake government/educational issuance | Draft markers, no seal imitation, issuer controls, QR verification |

## 34.3 OWASP-based checklist (to be executed, status: Not Executed)

Broken access control; cryptographic failures; injection; insecure design; security misconfiguration; vulnerable components (dependency scanning); identification and authentication failures; software/data integrity failures; logging and monitoring failures; SSRF (restrict outbound calls from import/AI features). Execution status of every item: **Not Executed**.

---

# 35. Testing and QA Documentation

## 35.1 Strategy

| Type | Scope and tooling (proposed) |
|---|---|
| Backend unit | JUnit + Mockito; services and engines |
| Backend integration | Spring Boot tests with a real PostgreSQL container (Testcontainers proposed) |
| Frontend unit/widget | `flutter test`, widget tests for dynamic form renderer and field widgets |
| Flutter integration | `integration_test` for main flows |
| API | Postman/Newman collections in CI |
| Database | Migration tests, constraint and tenant-isolation tests |
| Security | Dependency scan, static analysis, authz matrix tests, manual penetration test pre-release |
| Performance/load | Scripted load on generation, bulk, export (tool pending) |
| Specialized | Financial calculation golden tests; visual regression for PDF/DOCX; Devanagari rendering tests; approval and signature state-machine tests; file-upload abuse tests; cross-platform tests; UAT |

## 35.2 Entry and exit criteria, severities

- **Entry:** build passes CI; migrations apply; test environment seeded; requirements baselined.
- **Exit (proposed):** all P1 tests executed; no open Critical/High defects; ≥ 95% of Medium resolved or accepted; performance targets met or formally waived; UAT sign-off obtained.
- **Severity:** *Critical* – data loss, cross-tenant leak, security breach, no workaround; *High* – major feature broken; *Medium* – feature degraded with workaround; *Low* – cosmetic.

## 35.3 Test case catalog (representative)

All execution statuses: **Not Executed**.

| ID | Module | Req | Scenario | Preconditions | Test data | Steps | Expected | Priority | Type | Status |
|---|---|---|---|---|---|---|---|---|---|---|
| TC-M01-001 | M01 | FR-M01-03 | Login with valid credentials | Verified user | valid email/password | POST /auth/login | 200, tokens issued | P1 | Integration | Not Executed |
| TC-M01-002 | M01 | FR-M01-09 | Lockout after repeated failures | Active user | wrong password ×N | Repeat login | 423 after threshold | P1 | Integration | Not Executed |
| TC-M01-003 | M01 | FR-M01-04 | Refresh token reuse | Session exists | used refresh token | Refresh twice | 2nd fails, session revoked | P1 | Security | Not Executed |
| TC-M02-001 | M02 | FR-M02-08 | Cross-tenant access denied | Two orgs | Org A user, Org B doc ID | GET /documents/{id} | 404 | P1 | Security | Not Executed |
| TC-M03-001 | M03 | FR-M03-10 | Privilege escalation blocked | Admin w/ limited perms | role with extra permission | Create role | 403 | P1 | Functional | Not Executed |
| TC-M04-001 | M04 | FR-M04-06 | Archive category with active types | Active type exists | — | Archive | 409 | P2 | Functional | Not Executed |
| TC-M05-001 | M05 | FR-M05-01 | Activate type without published template | Draft type | — | Activate | 422 | P1 | Functional | Not Executed |
| TC-M06-001 | M06 | FR-M06-04 | Published template immutable | Published version | layout change | PUT layout | 409 | P1 | Functional | Not Executed |
| TC-M07-001 | M07 | FR-M07-13 | Undefined variable flagged | Draft layout | `{{unknownField}}` | Validate | Error listed | P1 | Functional | Not Executed |
| TC-M08-001 | M08 | FR-M08-06 | Circular calculation rejected | Schema with A→B→A | — | Validate schema | 422 | P1 | Unit | Not Executed |
| TC-M09-001 | M09 | FR-M09-02 | Missing required field | Active type | omit field | Generate | 422 with field path | P1 | Integration | Not Executed |
| TC-M09-002 | M09 | FR-M09-10 | Idempotent replay | — | same key twice | Generate ×2 | One document | P1 | Integration | Not Executed |
| TC-M09-003 | M09 | FR-M09-07 | Concurrent numbering | Numbering rule | 50 parallel finalizations | Finalize | Unique, gap-free sequence | P1 | Load | Not Executed |
| TC-M09-004 | M09 | FR-M09-03 | Invoice rounding | Invoice schema | qty 3, rate 33.333, tax 18% | Generate | Totals match golden values | P1 | Unit | Not Executed |
| TC-M10-001 | M10 | FR-M10-11 | Prompt injection in user input | AI enabled | "Ignore instructions…" | AI draft | Instructions unchanged; output validated | P2 | Security | Not Executed |
| TC-M11-001 | M11 | FR-M11-08 | Edit finalized document | Finalized doc | — | PUT content | 409 | P1 | Functional | Not Executed |
| TC-M12-001 | M12 | FR-M12-09 | One invalid row among 500 | CSV | 1 bad row | Run batch | 499 succeed, 1 error row | P2 | Functional | Not Executed |
| TC-M13-001 | M13 | FR-M13-01 | Reject non-image logo | Branding screen | .exe renamed .png | Upload | 415 | P2 | Security | Not Executed |
| TC-M14-001 | M14 | FR-M14-06 | Devanagari conjuncts in PDF | Marathi template | sample text | Export PDF | Correct shaping vs baseline | P2 | Visual | Not Executed |
| TC-M15-001 | M15 | FR-M15-05 | Creator approves own doc | Policy forbids | — | Approve | 403 | P3 | Functional | Not Executed |
| TC-M15-002 | M15 | FR-M15-03 | Parallel any-of approval | 2 approvers | one approves | Approve | Stage completes | P3 | Functional | Not Executed |
| TC-M16-001 | M16 | FR-M16-07 | Content changed after request | Pending signature | edit | Attempt edit | Blocked or requests void | P3 | Functional | Not Executed |
| TC-M16-002 | M16 | FR-M16-08 | Evidence recorded | Signed | — | Fetch evidence | Time, hash, consent present | P3 | Functional | Not Executed |
| TC-M17-001 | M17 | FR-M17-01 | PDF fonts embedded | Document | — | Export | Fonts embedded | P1 | Functional | Not Executed |
| TC-M18-001 | M18 | FR-M18-11 | Direct file URL without auth | File exists | — | GET file | 401/403 | P1 | Security | Not Executed |
| TC-M19-001 | M19 | FR-M19-06 | Amend finalized document | Finalized | reason | POST amendments | New linked document | P2 | Functional | Not Executed |
| TC-M20-001 | M20 | FR-M20-04 | Revoked link | Active link | — | Revoke then open | 410/404 | P3 | Security | Not Executed |
| TC-M20-002 | M20 | FR-M20-08 | QR verification | Finalized | code | GET verify | Minimal valid response | P3 | Functional | Not Executed |
| TC-M21-001 | M21 | FR-M21-09 | Email failure retried | Provider down | — | Trigger | Retries then FAILED status | P3 | Integration | Not Executed |
| TC-M22-001 | M22 | FR-M22-09 | Analytics respect permissions | Restricted user | — | GET analytics | Only permitted scope | P2 | Security | Not Executed |
| TC-M23-001 | M23 | FR-M23-02 | Quota enforced | Plan limit reached | — | Generate | 429 `QUOTA_EXCEEDED` | P4 | Functional | Not Executed |
| TC-M24-001 | M24 | FR-M24-10 | Audit tamper detection | Audit chain | modified row | Verify chain | Break detected | P1 | Security | Not Executed |
| TC-M25-001 | M25 | FR-M25-11 | Feature flag disables AI | Flag off | — | Call /ai | 403/404 | P2 | Functional | Not Executed |

*The brief asks for detailed test cases for every module; this catalog gives representative cases for all 25 modules (1–4 each). Exhaustive case sets (including per-document-type, UI, and cross-platform cases) are **not yet written** — see Appendix A.*

## 35.4 Release readiness checklist (all items unchecked)

- [ ] All P1 test cases executed and passed
- [ ] No open Critical/High defects
- [ ] Security testing and penetration test completed
- [ ] Performance targets verified
- [ ] Multilingual rendering verified
- [ ] Backup/restore drill performed
- [ ] UAT signed off
- [ ] Documentation and runbooks complete

---

# 36. Deployment and DevOps

Use existing in-house infrastructure wherever confirmed; items below are proposals.

| Topic | Proposal |
|---|---|
| Environments | Local, Dev, Test, Staging, Production; separate databases and secrets per environment |
| Backend build | `./mvnw clean verify` → executable JAR → Docker image |
| Frontend build | `flutter build web` / `apk` or `appbundle`; iOS and Windows later |
| Docker | Multi-stage Dockerfile; non-root user; health check |
| Configuration | Spring profiles `dev`, `test`, `prod`; environment variables only for secrets |
| Environment variables (names only) | `UDGMS_DB_URL`, `UDGMS_DB_USER`, `UDGMS_DB_PASSWORD`, `UDGMS_JWT_SECRET`, `UDGMS_JWT_ACCESS_TTL`, `UDGMS_JWT_REFRESH_TTL`, `UDGMS_STORAGE_TYPE`, `UDGMS_STORAGE_BUCKET`, `UDGMS_STORAGE_ROOT`, `UDGMS_SMTP_HOST`, `UDGMS_SMTP_USER`, `UDGMS_SMTP_PASSWORD`, `UDGMS_AI_ENABLED`, `UDGMS_AI_PROVIDER`, `UDGMS_AI_API_KEY`, `UDGMS_CORS_ALLOWED_ORIGINS`, `UDGMS_FEATURE_FLAGS` |
| Migrations | Flyway runs at startup in dev/test; in prod run as a controlled pre-deploy step |
| CI/CD | On PR: build, unit tests, lint, dependency scan, architecture test; on merge: integration tests, Docker image; staging auto-deploy; production manual approval |
| Git | Trunk-based with short-lived feature branches (or GitFlow if in-house standard — pending); PR review by ≥1 reviewer (2 for security-sensitive code) |
| Health and monitoring | Actuator health/readiness; metrics for job queue depth, generation latency, error rates |
| Logging | Structured JSON logs with request ID and tenant ID (no document content or secrets); centralized store (tool pending) |
| Backups and DR | Daily DB backup + WAL; storage replication/versioning; quarterly restore drills; RPO/RTO as in NFR-19 |
| Rollback | Previous image redeploy; migrations are forward-only, so each change must be backward compatible (expand/contract) |
| Secrets | Secret manager or CI-protected variables; rotation schedule |
| Production release checklist | Migrations reviewed; backups verified; feature flags set; smoke tests prepared; rollback plan confirmed; stakeholders notified |

```mermaid
flowchart LR
  Dev[Developer] --> Git[Git repo] --> CI[CI pipeline] --> Img[Docker image]
  Img --> Stg[Staging] --> Appr{Manual approval} --> Prod[Production]
  Prod --> App[Backend containers x2+]
  App --> PG[(PostgreSQL)]
  App --> FS[(File storage)]
  Web[Flutter web host / app stores] --> App
```

---

# 37. Development Roadmap

**Estimation assumptions:** no confirmed team size or dates. Effort is expressed in **person-weeks (PW)** as rough ranges assuming a team with roughly 2 Flutter, 3 Java, 1 QA, 1 DevOps/part-time, 1 analyst/designer (hypothetical, for estimating only). All ranges require validation by the delivery team.

| Phase | Scope | Modules | Deliverables | Effort (PW) | Key risks | Exit criteria |
|---|---|---|---|---|---|---|
| 1 Foundation | Project setup, DB, auth, tenancy, users, roles | M01, M02, M03, M24 (basic), M25 (basic) | Running skeleton, CI, migrations, login → workspace | 14–20 | Tenant isolation design | Cross-tenant tests pass |
| 2 Core MVP | Categories, types, templates, basic builder, form builder, validation/calculation, generation, editor, preview, PDF+DOCX, storage, essential audit | M04–M09, M11, M17 (PDF, DOCX), M18 (basic), M22 (basic) | Generate offer letter and invoice end-to-end | 36–52 | Rendering fidelity, builder complexity | MVP UAT on sample types |
| 3 Advanced | Advanced builder, bulk, branding, multilingual, versioning, search, extra exports | M07 adv., M12, M13, M14, M19, M17 rest, M18 adv. | Bulk 500 docs; Marathi/Hindi PDFs | 28–40 | Devanagari shaping, bulk performance | Bulk and i18n tests pass |
| 4 Enterprise | Approval, e-signature, sharing, notifications, advanced audit, verification | M15, M16, M20, M21, M24 adv. | Approval + signing + QR verification | 28–38 | Workflow edge cases, signature evidence | Workflow tests pass |
| 5 AI and commercial | AI, analytics, subscriptions, billing, optional integrations | M10, M22 adv., M23 | AI drafts with review; plans | 20–30 | AI cost/accuracy, payment integration | Limits and cost controls verified |
| 6 Production readiness | Hardening, performance, regression, UAT, deployment, docs, training, handover, sign-off | All | Release candidate, runbooks | 14–22 | Late defects | Sign-off pending stakeholders |

**Per-phase task split (Phase 2 example)**

| Area | Tasks |
|---|---|
| Frontend | Dynamic form renderer, field widgets, template builder (basic), preview, editor |
| Backend | Metadata services, engines, generation pipeline, renderers, storage adapter |
| Database | V005–V011 migrations, seed catalog |
| Testing | Engine unit tests, golden financial tests, API tests, first visual regression suite |
| Acceptance | Offer Letter, Invoice, Resume generated from configuration; a new custom type published without code change |

Equivalent task splits for the other phases are **not yet written** (Appendix A). **Proposed sprint plan:** two-week sprints; Phase 1 ≈ 3 sprints, Phase 2 ≈ 6–8, Phase 3 ≈ 5–7, Phase 4 ≈ 5–6, Phase 5 ≈ 4–5, Phase 6 ≈ 3–4 (all subject to team size). **WBS (level 1):** 1 Management; 2 Analysis and design; 3 Backend; 4 Frontend; 5 Database; 6 QA; 7 DevOps; 8 Documentation and training; 9 Handover.

---

# 38. Requirement Traceability Matrix

Representative matrix (full row-level matrix for every FR is **not yet written**; see Appendix A).

| Business objective | Business req | Functional req | NFR | Module | Screen | Service | Tables | API | Test case |
|---|---|---|---|---|---|---|---|---|---|
| BO-10 | BR-03 | FR-M02-08 | NFR-10 | M02 | SCR-007 | TenantContextService | organizations, workspaces | /workspaces | TC-M02-001 |
| BO-05 | BR-02 | FR-M05-01 | NFR-09 | M05 | SCR-013 | DocumentTypeService | document_types | /document-types | TC-M05-001 |
| BO-06 | BR-02 | FR-M06-04 | NFR-08 | M06 | SCR-015 | TemplateService | template_versions | /templates/{id}/versions/{v}/publish | TC-M06-001 |
| BO-07 | BR-02 | FR-M08-06 | NFR-09 | M08 | SCR-017 | FieldSchemaService | field_definitions, calculation_rules | /document-types/{id}/schema | TC-M08-001 |
| BO-03 | BR-01, BR-15 | FR-M09-02, -03 | NFR-02 | M09 | SCR-018 | GenerationService | documents, generation_jobs | /documents/generate | TC-M09-001, TC-M09-004 |
| BO-17 | BR-10 | FR-M11-08, FR-M19-06 | NFR-07 | M11, M19 | SCR-020, SCR-026 | DocumentService | document_versions | /documents/{id}/content | TC-M11-001, TC-M19-001 |
| BO-13 | BR-06 | FR-M12-09 | NFR-03 | M12 | SCR-022 | BulkGenerationService | bulk_jobs | /bulk/jobs | TC-M12-001 |
| BO-14 | BR-07 | FR-M14-06 | NFR-16 | M14 | SCR-018 | LocalizationService | languages | /languages | TC-M14-001 |
| BO-15 | BR-08 | FR-M15-03, -05 | NFR-10 | M15 | SCR-027, SCR-028 | ApprovalService | approval_requests | /approvals/{id}/approve | TC-M15-001, -002 |
| BO-16 | BR-09 | FR-M16-07, -08 | NFR-10 | M16 | SCR-030 | SignatureService | signature_evidence | /signatures/requests/{id}/sign | TC-M16-001, -002 |
| BO-19 | BR-12 | FR-M20-04, -08 | NFR-10 | M20 | SCR-033 | ShareService | share_links | /documents/{id}/shares | TC-M20-001, -002 |
| BO-21 | BR-14 | FR-M24-10 | NFR-10 | M24 | SCR-039 | AuditService | audit_logs | /audit-logs | TC-M24-001 |

---

# 39. Risk Management

Probability (P) and Impact (I): L/M/H. Status for all: **Open**. Owners are *proposed roles*.

| ID | Risk | P | I | Severity | Mitigation | Contingency | Proposed owner |
|---|---|---|---|---|---|---|---|
| R-01 | Excessive scope | H | H | High | Strict MVP boundary; phase gating | Defer P2–P4 modules | Project Manager |
| R-02 | Template builder complexity | H | H | High | Basic builder first; limited component set; prototype early | Offer form-driven templates before drag-drop | Tech Lead |
| R-03 | Dynamic form complexity | M | H | High | Registry-based widgets; schema versioning; contract tests | Restrict rule features | Frontend Lead |
| R-04 | Rendering inconsistencies | H | M | High | Single RenderModel; visual regression; PDF as fidelity reference | Document format limitations | Architect |
| R-05 | PDF/DOCX formatting differences | H | M | High | Format-specific test sets; supported-features matrix | Offer PDF-only for complex layouts | Backend Lead |
| R-06 | Hindi/Marathi font rendering | M | H | High | Early PoC on PDF library; embedded Noto fonts; shaping tests | Alternative renderer behind interface | Backend Lead |
| R-07 | Bulk performance | M | M | Medium | Async workers, batching, load tests | Reduce row caps; scale workers | Backend Lead |
| R-08 | AI inaccuracies | M | H | High | Human review, schema validation, restricted fields | Disable AI per org | Product Owner |
| R-09 | AI cost and privacy | M | M | Medium | Quotas, opt-in, data minimization | Switch provider/disable | Product Owner |
| R-10 | Tenant data leakage | L | H | High | Mandatory tenant filter, RLS, isolation tests | Incident response, tenant lock | Security Lead |
| R-11 | Unauthorized document access | M | H | High | Document ACLs, confidentiality tiers, audit | Revoke grants, rotate links | Security Lead |
| R-12 | Financial calculation errors | M | H | High | Decimal math, golden tests, review of rounding rules with finance SMEs | Block affected templates | QA Lead |
| R-13 | Legal template misuse | M | H | High | Disclaimers, review gate, jurisdiction config | Withdraw template | Product Owner |
| R-14 | Signature verification gaps | M | H | High | Clear signature-level labelling; evidence; hash binding; provider option | Offer provider integration | Architect |
| R-15 | File storage security | M | H | High | Private storage, signed access, scanning | Quarantine, rotate keys | DevOps Lead |
| R-16 | Database scalability | L | M | Medium | Indexing, partitioning plan, read replicas if required | Scale up/partition | Database Architect |
| R-17 | Data loss | L | H | High | Backups, PITR, restore drills | Restore from backup | DevOps Lead |
| R-18 | Third-party dependency failures | M | M | Medium | Adapter interfaces, timeouts, retries | Fallback provider | Tech Lead |
| R-19 | Deployment failures | M | M | Medium | CI/CD, staging, rollback | Roll back | DevOps Lead |
| R-20 | Cross-platform limitations | M | M | Medium | MVP platform limit; per-platform testing; documented builder limits | Defer platforms | Frontend Lead |

---

# 40. Acceptance Criteria

| Area | Criteria (proposed; all pending approval and verification) |
|---|---|
| Functional | Each FR in Section 24 passes its test cases; a new custom document type is created and used without a code release; all MVP catalog types needed for pilot generate correctly |
| Technical | Modules acyclic (architecture test); API contracts match OpenAPI; migrations apply cleanly on empty DB |
| Security | No open Critical/High findings; tenant-isolation suite passes |
| QA | Exit criteria in Section 35.2 met |
| Performance | NFR-01 to NFR-04 met or formally waived |
| UAT | Business users complete defined scenarios |
| Deployment | Staging validated; backup/restore verified |
| Handover | Checklist in Section 42 complete |

---

# 41. Future Enhancements (excluded from the initial release)

Real-time collaborative editing; OCR extraction; document scanning; AI classification; AI search; source-code repository analysis and automated software documentation from repositories (requires separate approval); external APIs; CRM, ERP, HRMS integrations; cloud storage integrations; Microsoft Office and Google Workspace integrations; advanced digital signature providers; public template marketplace; white-label SaaS; enterprise SSO; offline drafting and sync; advanced analytics; additional languages.

---

# 42. Project Handover

| Item | Requirement |
|---|---|
| Source code and repository structure | Tagged release, README per module |
| Build and environment | Build instructions, `.env.example`, environment matrix |
| Database | Migration history, schema docs, ER diagrams |
| API | OpenAPI spec, Postman collections |
| Architecture and module docs | Updated versions of this document |
| Test reports | Actual execution results (none exist yet) |
| Deployment, backup, recovery | Runbooks and tested procedures |
| Security configuration | Settings, key rotation, scan reports |
| Known limitations, pending tasks | Registered list |
| Manuals | Administrator and user manuals |
| Maintenance and support | Maintenance schedule, escalation matrix |

**Handover checklist (all unchecked):**
- [ ] Source code transferred
- [ ] Build reproducible by recipient
- [ ] Environment configuration documented
- [ ] Migrations verified
- [ ] API docs and Postman delivered
- [ ] Test reports delivered
- [ ] Deployment/backup/recovery runbooks delivered
- [ ] Admin and user manuals delivered
- [ ] Known limitations signed off
- [ ] Support/escalation defined

# 43. Project Sign-off

| Field | Value |
|---|---|
| Project | Universal Document Generation & Management System |
| Organization | Complex Innovators |
| Approved scope | **Pending** |
| Deliverables checklist | Pending |
| Functional / technical / security / QA acceptance | Pending |
| UAT | Pending |
| Deployment readiness | Pending |
| Handover readiness | Pending |
| Pending issues | See Section 44 |
| Change request process | Requests submitted in writing, impact assessed (scope/effort/risk), approved by sponsor and tech lead before work |

| Stakeholder | Role | Decision | Signature | Date |
|---|---|---|---|---|
| (to be nominated) | Business Sponsor | Pending | — | — |
| (to be nominated) | Technical Lead | Pending | — | — |
| (to be nominated) | QA Lead | Pending | — | — |
| (to be nominated) | Security Lead | Pending | — | — |

---

# 44. Assumptions and Pending Decisions

| ID | Item | Status |
|---|---|---|
| PD-01 | Flutter and Dart versions; state-management library | Pending confirmation with in-house project |
| PD-02 | Java and Spring Boot versions (Java 21 proposed) | Pending |
| PD-03 | PostgreSQL provider (self-hosted vs Neon) | Pending approval |
| PD-04 | PDF rendering library with verified Devanagari support | Pending PoC |
| PD-05 | File storage solution | Pending |
| PD-06 | Email provider | Pending |
| PD-07 | AI provider and data-handling terms | Pending |
| PD-08 | Payment gateway | Pending, optional |
| PD-09 | MVP platform list (Web + Android proposed) | Pending stakeholder approval |
| PD-10 | NFR targets (uptime, RPO/RTO, latency) | Pending stakeholder approval |
| PD-11 | Audit retention period | Pending legal/stakeholder input |
| PD-12 | Reference structure images (not available to this draft) | Pending: reconcile Sections 18–19 |
| PD-13 | Git branching model, CI tooling, hosting | Pending confirmation |
| PD-14 | Primary key strategy (UUID v7 vs random) | Pending |
| A-01 | Team size and dates | Not assumed; estimates are ranges only |
| A-02 | Customers are responsible for legal and tax review of generated content | Assumed |

# 45. Glossary

| Term | Meaning |
|---|---|
| Tenant | An organization's isolated data space |
| Workspace | Container of documents/templates within an organization or personal |
| Document type | A configured kind of document (fields, policies, template) |
| Template version | Immutable published layout |
| Metadata-driven | Behavior defined by stored configuration rather than code |
| Idempotency key | Client token to make a repeated request safe |
| Finalized | Immutable state of a document |
| Amendment | New document correcting a finalized one |
| Captured signature | Image of a handwritten signature |
| Electronic signature | Consent- and evidence-based signing recorded by the platform |
| Certificate-based digital signature | Cryptographic signature from a certificate provider |
| RLS | PostgreSQL row-level security |
| RPO / RTO | Recovery point / time objective |

---

# 46. Appendices

## Appendix A – Completeness Status (honest assessment)

This is a **draft**, not a complete implementation-ready master document. Status of each of the 46 sections:

| # | Section | Status |
|---|---|---|
| 1–4 | Cover, control, history, TOC | Complete |
| 5–11 | Summary, overview, problem, solution, objectives, customers, scope | Complete |
| 12 | BRD | Complete (concise) |
| 13–14 | SRS, FRD | **Condensed**: system-level SRS written; detailed FRD is the per-module FR list in Section 24 |
| 15 | NFR | Complete (proposed targets) |
| 16 | Catalog | **Condensed**: every listed type has a code, category, key required fields, approval, signature, confidentiality; baseline spec per category. **Per-type full field-by-field specs (data types, validation, section structure, placeholders, acceptance criteria for each of ~190 types) are not written** |
| 17 | Technology stack | Complete |
| 18–19 | Folder structures | Complete at module level; **internal trees of most backend modules are only described by the standard template, not listed class-by-class**; reference images not reviewed |
| 20 | System architecture | **Partial**: 5 diagrams included (context, high-level, multi-tenant, pipeline sequence, layered dependencies); others summarized |
| 21–22 | HLD, LLD | **Condensed** |
| 23 | Roles and permissions | Complete at summary level; full permission-to-action matrix beyond examples not written |
| 24 | Modules M01–M25 | **Condensed**: all 25 present with requirement IDs, tables, endpoints, permissions, audit events, tests. **Not provided per module:** full 30-point format (e.g., separate preconditions/postconditions, UI component lists, transaction boundaries, request/response examples), unit/integration scenario lists beyond key tests |
| 25–27 | Dynamic template, form, generation architecture | Substantially complete (JSON examples for all 15 requested items) |
| 28 | Workflows | All 12 described; 6 diagrams |
| 29 | Lifecycle | Documents, template and job state diagrams complete; bulk, approval, signature, export, share lifecycles in table form only |
| 30 | Database | **Partial**: strategy, 46-table inventory, representative DDL for ~10 tables, one core ER diagram. **Column-level DDL for remaining tables and module-wise ER diagrams are not written** |
| 31 | Data dictionary | **Partial** (vocabularies and key tables only) |
| 32 | API | Standard contracts and full endpoint inventory complete; **per-endpoint request/response/validation detail written for only a few endpoints** |
| 33 | UI/UX | Screen inventory and 4 wireframes written; **per-screen specs (fields, validation, states per screen) not written**; screen numbering in Section 24 is provisional and must be reconciled with Section 33.1 |
| 34 | Security | Complete at control level |
| 35 | Testing | Strategy and ~33 representative test cases; **exhaustive per-module test suites not written** |
| 36 | Deployment | Complete at proposal level |
| 37 | Roadmap | Phase table complete; per-phase task detail written for Phase 2 only |
| 38 | RTM | **Partial**: 12 representative rows; full matrix not written |
| 39 | Risks | Complete |
| 40–41 | Acceptance, future | Complete |
| 42–43 | Handover, sign-off | Complete (all statuses pending) |
| 44–45 | Assumptions, glossary | Complete |
| 46 | Appendices | This appendix only |

**Diagrams:** 16 of the requested 30 Mermaid diagrams are included. Missing or only summarized: low-level architecture, frontend and backend architecture diagrams, modular monolith diagram, authentication sequence, authorization flow, dynamic category/type flow, template builder flow, AI flow, export flow, file storage flow, secure sharing flow, notification flow, and the complete end-to-end workflow.

**Not verified:** Mermaid syntax was written carefully but not rendered or machine-validated. Technology versions and in-house standards are unconfirmed.

**Recommendation:** continue in a follow-up pass focused on (1) full per-type catalog specs, (2) the 30-point module format, (3) complete DDL and API examples, (4) per-screen UI specs, (5) full RTM and test suites, and (6) the missing diagrams, followed by the consistency review required in Section 30 of the brief. Nothing in this document records implemented work, test results or approvals.

## Appendix B – Documentation Completeness Checklist

| Check | Result |
|---|---|
| All 46 sections present | Yes (several condensed or partial) |F
| All 25 modules documented | Yes, condensed |
| All 10 categories and every listed type covered | Yes, condensed |
| Mandatory 30-point module format satisfied | **No** |
| Complete database DDL and data dictionary | **No** |
| All endpoints with full examples | **No** |
| All screens fully specified | **No** |
| All 30 diagrams | **No** (16 of 30) |
| Module dependencies acyclic | Yes (by design; verified by reading only) |
| No fabricated implementation, test or approval status | Yes |
| Unconfirmed technology marked | Yes |
| Final consistency review performed | **Partial** (one dependency inconsistency was found and corrected; screen numbering needs reconciliation) |
