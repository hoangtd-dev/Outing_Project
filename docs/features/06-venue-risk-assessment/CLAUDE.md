# 06 Venue Risk Assessment

## Revision log
| Round | Date | Content |
|---|---|---|
| R0 | 2026-12-03 | First version, written from original spec §6 (now in the `SYSTEM_REQUIREMENTS.md` appendix) (RA-01..RA-13). Applies Glossary "current assessment", XF-03 (A-44), A-26, A-27, A-28, A-50. Proposes A-70..A-79. |
| R1 | 2026-12-03 | Fixes from review round 1. **#1** BR-3 split into BR-3a/BR-3b. **#2** Interim score formula A-100 (pending Q4); RA-09, BR-5, AC-RA-14 based on A-100; A-75 marked reversible. **#3** RA-13 settled on two layers: warning on action (3 moments) and a standing warning marker on Draft/Published sessions with a venue, recomputed on every view. Display only, no email/notification. Sessions without a venue get no warning. RA-13.1 replaced by the consequences of this model. Warning condition on delete/deactivate: A-108. **#4** A-71 settled as shared by RA-13 and VN-04 (file 05 AC-VN-18): who sees what. A-71's Q column set to "–". **#5** Versioning by the latest version (RA-03.1..RA-03.6), old versions read-only, current Name/Description shown on old assessments, forbidden transitions in §4.2, the consequence "a mistaken draft also locks the version" stated. **#6** Publish table with full preconditions: assessment Active, venue not deleted. Inactive venue can still be answered/Published (A-102). Draft → Draft row states its conditions. **#7** Added AC-RA-27..AC-RA-45. **Recommendations applied:** split A-73 (A-73, A-103..A-107), A-76 (A-76, A-102), A-78 (A-78, A-101), Q column fixed. MC single option moved to Q4. Category group order (A-105). Numeric and Text trim (A-104). Deactivating the current one also warns (A-108). Assessments of deleted venues (A-109, Q40). §8 rewritten as statements, dropped "change answer type". AC-RA-24 names the Driver role, AC-RA-26 names the timezone (A-36). No disagreements. |
| R2 (final) | 2026-12-03 | APPROVED round 2. 6 final recommendations applied: (1) A-100/RA-09: the v1 score carries no risk-level meaning yet, shown with the label "interim, pending Q4"; Q4 adds the question/option direction convention. (2) Rounded once on the final total; BR-5 compares the rounded value. (3) When Q4 is settled, Published scores stay unchanged. (4) A-71 marked a deliberate exception to A-41. (5) RA-03.7: the "used" condition is checked at save time. (6) AC-RA-27 names the actor; §2 states Deactivate includes reactivate. |
| R3 | 2026-12-05 | Translated to English. Per root A-369 there is no separate Risk assessor role in this phase: the Outing coordinator holds every RiskTemplate/RiskAssessment permission. Actors, §2 seed and the negative-permission ACs (AC-RA-03, AC-RA-41) updated accordingly. No other business rule changes. |

## 1. Purpose & Scope
**Purpose:** the Outing coordinator (acting as risk assessor in this phase, A-369) builds versioned risk assessment question templates, uses them to assess venues, computes a risk score and publishes time-limited assessments. Coordinators are warned when a session uses a venue without a current assessment.

**In scope:**
- Template: CRUD, deactivate, create from an existing template (parent), versioning (RA-01..RA-03).
- Template questions: CRUD, reorder, grouping by category, validation by answer type (RA-04..RA-06).
- Venue risk assessment: create, answer, interim risk score, publish, expiry, view/list/delete, deactivate (RA-07..RA-12, RA-14).
- Definition of the current assessment and the RA-13 warning rules. File 07 shows warnings per the rules here. File 05 (VN-04) uses the same display rules (A-71).

**Out of scope:**
- The official risk score formula and low/med/high thresholds (Q4). v1 uses the interim formula A-100.
- Behaviour of the Booking-related flag (Q5). v1 only stores the field.
- Syncing global templates from an external catalogue (Q9). Global is only a label.
- Blocking session Publish without a current assessment (Q6). v1 only warns (A-26).
- Email/notification for RA-13 warnings or for assessments about to expire.
- Editing an assessment after publish (A-27), assessment approval workflow, file/photo attachments.
- Default Valid until period (Q6).
- Multiple choice with several selected options (A-73, pending Q4).

## 2. Actors & Permissions
| Resource / Feature / Action | Description | Seed (root §3.2) |
|---|---|---|
| RiskTemplate / Templates & questions / Create, View, Edit, Deactivate, Delete | RA-01..RA-06 (incl. questions) | Coordinator all; Admin: V |
| RiskAssessment / Assessments / Create, View, Delete | RA-07, RA-12 | Coordinator all; Admin: V |
| RiskAssessment / Assessments / Answer | RA-07, RA-08 (enter/edit answers, OutingCo reference, Expert analysis, Valid until while draft) | Coordinator |
| RiskAssessment / Assessments / Publish | RA-10 | Coordinator |
| RiskAssessment / Assessments / Deactivate | RA-14, covers both deactivate and reactivate (A-70) | Coordinator |

- In this document "assessor" means the user acting with these permissions (seed: Outing coordinator, A-369).
- Scope: All. No sensitive fields (no client personal data).
- **Current assessment status display (A-71), shared by RA-13 (07) and VN-04 (05):**
  - Anyone who can view the session (`Session / Sessions / View`) or the venue (`Venue / Venues / View`) sees an **indicator**: whether a current assessment exists, and if so its Valid until (or "never expires" when empty). No RiskAssessment permission needed.
  - Assessment details (risk score, answers, Expert analysis, OutingCo reference, Published at) and the link to open the assessment are shown only with `RiskAssessment / Assessments / View`.

## 3. Data fields

### 3.1 Template
Name, Description, Global, Active are **template-level** (shared by all versions). The question list is **version-level**.

| Field | Required | Type/Length | Default | Validation | Unique scope | Sensitive? |
|---|---|---|---|---|---|---|
| Name | Yes | Text ≤100 | – | GEN-07 | Not unique (A-72) | No |
| Description | No | Long text | Empty | – | – | No |
| Global | Yes | Yes/No | No | Only a label in v1 (Q9) | – | No |
| Parent template | No | Template reference | Empty | Set by the system when created from another template (RA-02). Not editable | – | No |
| Version | Yes | Integer | 1 | Set by the system per RA-03 | – | No |
| Active | Yes | Yes/No | Yes | GEN-03 | – | No |

### 3.2 Template question (belongs to one template version)
| Field | Required | Type/Length | Default | Validation | Unique scope | Sensitive? |
|---|---|---|---|---|---|---|
| Question | Yes | Text ≤200 | – | GEN-07 | – | No |
| Help text | No | Text ≤500 | Empty | – | – | No |
| Answer type | Yes | Yes/No \| Multiple choice \| Text \| Numeric \| Scale | Yes/No | – | – | No |
| Options | Conditional | MC: ordered list of choices; Scale: (min, max) | Empty | MC: ≥2 options (RA-06), no duplicates after trim, case-insensitive (A-103). Scale: integers, min < max (A-103). Other types: no options | Option unique within a question | No |
| Weight | Yes | Number, 2 decimals, ≤999.99 | 1.00 | ≥ 0 (A-103) | – | No |
| Required | Yes | Yes/No | Yes | – | – | No |
| Booking-related | Yes | Yes/No | No | Stored only, no behaviour yet (A-28, pending Q5) | – | No |
| Category | No | Text ≤60 | Empty | – | – | No |
| Order | Yes | Sequence number | End of list | System keeps it contiguous 1..n | Within a template version | No |

### 3.3 Venue risk assessment
| Field | Required | Type/Length | Default | Validation | Unique scope | Sensitive? |
|---|---|---|---|---|---|---|
| Venue | Yes | Venue reference | – | On create: venue Active, not deleted (GEN-03) | – | No |
| Template (version) | Yes | Template + version reference | – | On create: template Active, not deleted, ≥1 question; always bound to the latest version (A-106) | – | No |
| OutingCo reference | No | Text ≤100 (A-74, length not in spec) | Empty | GEN-07 | Not unique | No |
| Risk score | Yes at publish | Number, 2 decimals, ≤999.99 | Empty while draft | Computed by the system per A-100. Never entered manually (A-75) | – | No |
| Expert analysis | No | Long text | Empty | – | – | No |
| Published at | No | Datetime | Empty | Set by the system on Publish. Empty = draft (A-27) | – | No |
| Valid until | No | Date | Empty | Saving a draft checks only the format. On Publish: if present, ≥ the publish date (A-76, timezone A-36). Empty = never expires (A-50) | – | No |
| Active | Yes | Yes/No | Yes | GEN-03 | – | No |

### 3.4 Answer (per question in an assessment)
| Field | Required | Type/Length | Validation |
|---|---|---|---|
| Question | Yes | A question of the template version bound to the assessment | At most 1 answer per question in an assessment |
| Value | Required at Publish if the question is Required; non-Required questions may be empty (A-107) | By answer type | Yes/No: Yes or No. MC: exactly 1 option from the list (A-73). Text: long text, trimmed; whitespace only = unanswered (A-104). Numeric: number, negatives allowed, at most 2 decimals (A-104). Scale: integer within [min, max] (RA-08) |

## 4. Status lifecycle

### 4.1 Assessment (A-27)
Status derived from data: **Draft** (no Published at) → **Published**. Plus an Active flag and soft delete. "Expired" is not a stored status: a Published assessment with Valid until < the comparison date (RA-11).

| From → To | Trigger | Actor | Preconditions | Side effects |
|---|---|---|---|---|
| (new) → Draft | Start assessment (RA-07) | `RiskAssessment / Assessments / Create` (seed: Coordinator) | Venue Active, not deleted; template Active, not deleted, latest version has ≥1 question (A-106) | Bound to the latest version; that version becomes "used" (A-77); audit |
| Draft → Draft | Answer/edit answers, edit OutingCo reference, Expert analysis, Valid until | `… / Answer` | Assessment Active (A-78), not deleted; venue not deleted (A-102). Inactive or deleted template, Inactive venue: **can still be answered** (A-44, A-102) | Interim risk score recomputed; audit |
| Draft → Published | Publish (RA-10) | `… / Publish` | (1) Assessment Active (A-78); (2) venue not deleted (Inactive allowed, A-102); (3) template not deleted (Inactive allowed, A-44); (4) every Required question has a valid answer; (5) Valid until empty or ≥ the publish date (A-76); (6) risk score per A-100 ≤ 999.99 (A-75) | Sets Published at, stores the risk score; assessment locked (A-27); may become current (the RA-13 session marker updates itself); audit |
| Active → Inactive | Deactivate (RA-14) | `… / Deactivate` | If the assessment meets A-108: warning, user confirms | No longer current; audit |
| Inactive → Active | Reactivate (RA-14, A-51) | `… / Deactivate` | Not deleted | May become current again; audit |
| Any → Deleted | Delete (RA-12) | `… / Delete` | If it meets A-108: warning, user confirms (XF-03, A-44) | Hidden from lists, answers hidden with it; no longer current; audit |

Forbidden transitions:
- Published → Draft (no unpublish). Editing answers or fields of a Published assessment (A-27). To change, create a new assessment.
- Answering or Publishing an Inactive assessment (A-78). Reactivate first.
- Answering or Publishing a draft of a deleted venue (A-102).
- Publishing when the template has been deleted (A-44).
- Changing the venue or template/version of a created assessment.

### 4.2 Template
| From → To | Trigger | Actor | Preconditions | Side effects |
|---|---|---|---|---|
| Active → Inactive | Deactivate | `RiskTemplate / Templates & questions / Deactivate` | – | Not selectable for new assessments; existing drafts can still be answered/Published (A-44); audit |
| Inactive → Active | Reactivate (A-51) | `… / Deactivate` | Not deleted | audit |
| Any → Deleted | Delete | `… / Delete` | – (allowed even when used, XF-03) | Old assessments unchanged; drafts on this template cannot be Published; child templates show the parent as "deleted" (A-44); audit |
| Version n → n+1 | First question change while version n (latest) is used (RA-03.2) | `… / Edit` | Template not deleted | Version n unchanged, read-only; the change goes into n+1; audit |
| Version n → n (direct edit) | Question change while version n (latest) is not used (RA-03.3) | `… / Edit` | Template not deleted | Version not incremented; audit |

Forbidden transitions:
- Editing anything of a deleted template (a deleted template returns "not found", GEN-06).
- Editing questions of a version that is not the latest (RA-03.5).
- Editing Version or Parent template manually.

## 5. Functional requirements
- **RA-01** The assessor creates/views/lists/edits/deactivates/deletes templates.
- **RA-02** Create a new template from an existing one (e.g. a local copy of a global template). The copy takes Name (editable), Description, and every question of the source's latest version. Version = 1, Global = No, Parent = source template. The source may be Active or Inactive, never deleted (A-79).
- **RA-03** Editing a used template creates a new version. Old assessments keep the questions of the version they used.
  - RA-03.1 "Used" is **per version**: a version referenced by at least one assessment (draft or Published, incl. deleted). Consequence: a mistaken draft, even deleted, also locks that version (A-77).
  - RA-03.2 Only question changes (add, edit any field, delete, reorder) on the latest used version create version n+1 (A-77).
  - RA-03.3 An unused latest version is edited directly, without incrementing. So after creating n+1, later edits change n+1 directly until n+1 is used.
  - RA-03.4 A draft assessment on an old version keeps the old version; it never moves to the new version automatically.
  - RA-03.5 Only the latest version is editable. Old versions are read-only.
  - RA-03.6 Name, Description, Global, Active are template-level: editing them does not create a version, and old assessments show the current values (consequence of A-77).
  - RA-03.7 The "used" condition is checked when the change is saved, not when the form opens. If an assessment is created on that version during the edit, the save creates a new version (A-77).
- **RA-04** Add/view/edit/reorder/delete template questions (subject to RA-03).
- **RA-05** Questions are shown by Order, grouped by Category. Group order: by the smallest Order of the questions in the group. The "No category" group is always last (A-105).
- **RA-06** A Multiple choice question must have ≥2 options.
- **RA-07** The assessor starts an assessment for a venue by choosing an Active template. Every question of the version is presented for answering. Non-Required questions may be left empty (A-107). A venue may have several assessments, incl. several drafts.
- **RA-08** Each answer is stored per question and must match the answer type (§3.4).
- **RA-09** The risk score is computed by the system with the interim formula A-100 (pending Q4). While draft, the interim score is shown. On Publish, the score is stored. No manual entry or override (A-75). In v1 the score carries no risk-level meaning and is always shown with the label "interim, pending Q4". When Q4 settles the formula, Published scores stay unchanged (A-100).
- **RA-10** Publish only when the preconditions of §4.1 hold, incl. every Required question answered. Records Published at.
- **RA-11** An assessment has Valid until. Expired assessments stay in history but are no longer current. Empty Valid until = never expires (A-50).
- **RA-12** Staff with permission view/list/delete assessments and answers. The assessment list is filtered by venue (A-42). Answers are deleted only with the assessment, never individually after publish. Assessments of a deleted venue have no entry point via lists (A-109, pending Q40).
- **RA-13** A coordinator is warned when a session uses a venue without a current assessment. Current: Glossary (A-26, pending Q29; A-50, pending Q6). Two warning layers, warn only, never block:
  - RA-13.1 **On action:** assigning/changing the venue, changing the session date (XF-05.2), Publishing the session. If after the action the venue has no current assessment for the session date, a warning is shown and the action still completes.
  - RA-13.2 **Standing marker:** a Draft or Published session with a venue without a current assessment for the session date always shows a warning marker when viewed (detail and list). It is recomputed on every view, so it updates itself when assessments are deleted, deactivated, expire over time, or a new one is published.
  - RA-13.3 Sessions without a venue, or In progress/Completed/Cancelled sessions: no warning.
  - RA-13.4 Warnings are only shown in the interface, no email or notification.
  - RA-13.5 Displayed content per A-71.
- **RA-14** `[NEW: from GEN-03]` Deactivate/reactivate assessments. Warn before deactivating per A-108.

## 6. Business rules
- BR-1 Current assessment: Published, not deleted, Active, Valid until ≥ the session date (or empty). If several, the latest Published at. Ties on Published at → the later-created one (A-101). Without a session context (VN-04), compare against today in the organisation timezone (Glossary, A-36).
- BR-2 A Published assessment is fully locked (A-27).
- BR-3a An Inactive or deleted template cannot be chosen for a new assessment (RA-07, GEN-03).
- BR-3b RA-02 copy source: an Inactive template may be used, a deleted one may not (A-79).
- BR-4 An Inactive or deleted venue cannot be chosen for a new assessment. Existing drafts of an Inactive venue can still be answered and Published. Drafts of a deleted venue cannot (A-102).
- BR-5 A risk score per A-100 (compared on the rounded value) above 999.99 cannot be Published; error reported (A-75).
- BR-6 An answer invalid for its answer type is not saved (GEN-07).
- BR-7 Warning on deleting/deactivating an assessment (A-108): shown when the assessment is current as of today, **or** current for any Draft/Published session using that venue. The warning states the number of affected sessions.

## 7. Cross-feature impacts
**Upstream:** 03 (permissions), 05 (venue: Active, soft delete), 07 (Session View for A-71).

**Downstream:**
- 05 VN-04: shows the current assessment indicator (against today) per A-71. File 05 AC-VN-18 must match A-71.
- 07: RA-13.1 warning when assigning/changing the venue, changing the date, Publishing a session (XF-05.2, A-26). Standing marker RA-13.2. 07 only references the definition and rules here.
- XF-03: delete/deactivate of templates and assessments per root (A-44).

## 8. Edge cases & error conditions
- Two assessments with the same Published at: the later-created one is current (A-101).
- A template gets a new version while a draft on the old version is being answered: the draft keeps the old version (RA-03.4).
- Template deleted while drafts exist: drafts can still be answered but Publish is refused, with a message to recreate with an active template (A-44).
- Changing Scale min/max or MC options on a used version: creates a new version (RA-03.2).
- Template version without questions: Start assessment blocked (A-106).
- Venue deleted while drafts exist: drafts cannot be answered or Published (A-102), and have no entry point via lists (A-109).
- Venue Inactive while drafts exist: drafts can still be answered and Published (A-102).
- Valid until equal to the session date: still current (≥).
- An assessment expiring over time: the RA-13.2 marker appears on the session after the Valid until date, without anyone acting.
- A Required Text question with whitespace only: treated as unanswered (A-104).
- Deleted assessment or template, or no view permission: "not found" (GEN-06, A-41).

## 9. Acceptance criteria
AC-RA-01 [RA-01]
Given a user with Create template
When creating a template with a 100-character Name
Then saved, Version = 1, Active = Yes, Global = No

AC-RA-02 [RA-01, GEN-07]
Given a user with Create template
When creating a template with an empty or 101-character Name
Then per-field error on Name, not saved

AC-RA-03 [RA-01, GEN-08]
Given a user with the Administrator role (template View only)
When creating, editing or deleting a template
Then refused with "permission denied"

AC-RA-04 [RA-02]
Given template A with 5 questions
When creating template B from A
Then B has the same 5 questions as A, Version = 1, Global = No, Parent = A

AC-RA-05 [RA-02, A-44, BR-3b]
Given template B has parent A, and A was deleted
When viewing B
Then the parent is shown as "deleted"; A is not in the copy source list

AC-RA-06 [RA-03, RA-03.2]
Given template T version 1 is used by assessment X
When editing the content of a question of T
Then T becomes version 2; X still shows the questions of version 1

AC-RA-07 [RA-03.3, RA-03.6]
Given template T version 1 has no assessments
When editing a question
Then T stays version 1. And Given T version 1 is used, When only the Name is edited, Then the version does not change and X shows the new Name

AC-RA-08 [RA-04, RA-05, A-105]
Given a template with questions Order 1 (category "Fire"), Order 2 (no category), Order 3 (category "Access"), Order 4 (category "Fire")
When viewing the template
Then display order: group "Fire" (1, 4), group "Access" (3), group "No category" (2) last

AC-RA-09 [RA-06]
Given a Multiple choice question with 1 option
When saving
Then error "at least 2 options required"; with 2 different options it saves

AC-RA-10 [RA-04, GEN-07]
Given a 201-character question, or 501-character Help text, or 61-character Category, or Weight 1000.00
When saving
Then per-field errors; boundary values 200/500/60/999.99 save

AC-RA-11 [RA-07, BR-3a, GEN-03]
Given an Inactive template
When starting a new assessment
Then the template is not in the selection list; choosing it directly is refused

AC-RA-12 [RA-07, BR-4]
Given an Inactive venue
When starting a new assessment for it
Then refused

AC-RA-13 [RA-08, A-104]
Given a Scale [1,5] question and a Numeric question
When entering 6 for Scale, or "abc" or 1.234 for Numeric
Then per-question errors; 5 for Scale and -12.5 for Numeric save

AC-RA-14 [RA-09, A-100]
Given a draft: Q1 Yes/No weight 2.00 answered Yes; Q2 MC 3 options weight 1.50, option 2 chosen; Q3 Scale [1,5] weight 1.00 answered 5; Q4 Text weight 3.00; Q5 Numeric weight 4.00
When viewing the assessment
Then interim risk score = 2×1 + 1.5×0.5 + 1×1 = 3.75; there is no manual risk score input

AC-RA-15 [RA-10]
Given a draft with 1 Required question unanswered
When Publishing
Then refused, the missing question is identified; Published at stays empty

AC-RA-16 [RA-10, A-27]
Given the §4.1 preconditions hold
When Publishing
Then Published at = now, the risk score is stored; afterwards every answer edit is refused

AC-RA-17 [RA-10, A-44]
Given a draft on a deleted template
When Publishing
Then refused, with a message to create a new assessment with an active template. With an Inactive (not deleted) template, Publish succeeds

AC-RA-18 [RA-11, RA-13.2, A-50]
Given venue V has a Published assessment with Valid until = 2027-01-10; Published sessions at V on 2027-01-10 and on 2027-01-11
When viewing both sessions
Then the 10 Jan session has no warning marker; the 11 Jan session has one. With empty Valid until, neither has one

AC-RA-19 [BR-1, A-26]
Given venue V has 2 valid Published assessments with different Published at
When determining the current assessment
Then the one with the latest Published at is chosen

AC-RA-20 [RA-13.1]
Given venue V has no current assessment
When a coordinator assigns V to a session or Publishes a session using V
Then a warning is shown; the action still completes

AC-RA-21 [RA-13.2, BR-7, XF-03]
Given assessment X is current for Published session S at venue V, and V has no other assessment
When deleting X
Then a warning states 1 affected session; after confirmation, S shows the warning marker

AC-RA-22 [RA-14, GEN-03, BR-7]
Given assessment X is current as of today
When deactivating X
Then a warning is shown first; after confirmation, X is no longer current and stays in the list marked inactive

AC-RA-23 [RA-12, GEN-06]
Given a deleted assessment
When accessing it directly
Then "not found"; not in the list

AC-RA-24 [RA-12, GEN-08, A-41]
Given a user with the Driver role (no RiskAssessment / Assessments / View)
When opening an assessment directly
Then "not found"

AC-RA-25 [RA-01, XF-03]
Given a used template
When deleting the template
Then deleted; old assessments still show their questions and answers in full

AC-RA-26 [VN-04, BR-1, A-36]
Given a venue whose only Published assessment has Valid until = yesterday in the organisation timezone
When viewing the venue
Then the indicator shows "No current assessment"; the assessment stays in history

AC-RA-27 [RA-14, A-51]
Given an Inactive, non-deleted assessment
When a coordinator with Deactivate reactivates it
Then Active = Yes; if it meets BR-1 it is current again

AC-RA-28 [RA-14, A-78]
Given an Inactive draft with every Required answer
When answering more or Publishing
Then refused, with a message to reactivate first

AC-RA-29 [RA-03.4]
Given draft N bound to template T version 1; T later becomes version 2
When opening N
Then N still shows the questions of version 1 and can be Published on version 1

AC-RA-30 [RA-03.1, A-77]
Given T version 1 is referenced only by a deleted draft
When editing a question of T
Then T becomes version 2

AC-RA-31 [RA-03.3, RA-03.5]
Given T already has an unused version 2
When editing questions twice more
Then T stays version 2. And When trying to edit a question of version 1, Then refused

AC-RA-32 [A-76]
Given a draft with Valid until = yesterday (organisation timezone)
When Publishing
Then refused on the Valid until field. With Valid until = today, Publish succeeds

AC-RA-33 [A-74]
Given a draft
When saving a 100-character OutingCo reference, then a 101-character one
Then 100 saves; 101 gives a per-field error

AC-RA-34 [A-103]
Given editing a question
When entering Weight -0.01, or Scale min 5 max 5, or MC options "Yes" and "yes "
Then per-field errors; Weight 0.00 saves

AC-RA-35 [A-106]
Given an Active template whose latest version has no questions
When starting an assessment
Then refused

AC-RA-36 [A-102]
Given a draft of a deleted venue
When answering or Publishing
Then refused

AC-RA-37 [A-102]
Given a draft of an Inactive venue with every Required answer
When Publishing
Then Publish succeeds

AC-RA-38 [BR-5, A-100]
Given a template with 1 Yes/No question weight 999.99 and 1 Yes/No question weight 1.00, both answered Yes
When Publishing
Then refused because the risk score 1000.99 > 999.99. If the second is answered No, the score = 999.99 and Publish succeeds

AC-RA-39 [RA-13.1, XF-05.2]
Given a Published session at venue V, V's current assessment has Valid until = 2027-01-10, session date 2027-01-05
When changing the session date to 2027-01-12
Then a warning is shown; the change is still saved

AC-RA-40 [RA-13.3]
Given a Draft session without a venue
When viewing the session
Then no RA-13 warning marker

AC-RA-41 [RA-07, RA-10, GEN-08]
Given a user with the Administrator role (assessment View only)
When answering or Publishing an assessment
Then refused with "permission denied"

AC-RA-42 [RA-01, GEN-06]
Given a deleted template
When accessing it directly
Then "not found"

AC-RA-43 [A-71]
Given a user with the Case manager role who has Session View but not RiskAssessment View; the venue has a current assessment with Valid until 2027-03-01
When viewing the session
Then they see "current assessment, Valid until 2027-03-01"; no risk score and no link to the assessment

AC-RA-44 [A-104, RA-10]
Given a Required Text question with whitespace only
When Publishing
Then refused, that question is reported as unanswered

AC-RA-45 [RA-13.2]
Given a Published session with a warning marker because the venue has no current assessment
When a coordinator publishes a valid assessment for that venue
Then on the next view the session no longer has the warning marker

## 10. Assumptions
Root references: A-26, A-27, A-28, A-36, A-41, A-42, A-44, A-50, A-51, A-52, A-369. Proposed by this file and registered in root §7: A-70..A-79, A-100..A-109.

## 11. Open questions
- Q4 Risk score formula, thresholds, override (RA-09; A-28, A-75, A-100). Additional sub-questions: Multiple choice single or multiple options (A-73); is Numeric scored; question/option direction convention (is Yes and the last option higher or lower risk).
- Q5 Booking-related (A-28).
- Q6 Default validity; should session Publish be blocked without a current assessment (A-26, A-50, A-76).
- Q9 Source of global templates (Global is only a label).
- Q29 Current evaluated against the session date or today (A-26, A-101).
- Q40 Where to view assessments of a deleted venue (e.g. a system-wide assessment list), or accept no access (A-109). Not blocking.
