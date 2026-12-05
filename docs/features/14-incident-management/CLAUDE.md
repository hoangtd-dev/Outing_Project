# 14 Incident Management

## Revision log
| Round | Date | Content |
|---|---|---|
| R0 | 2026-12-05 | First version (root R8). Owner of XF-10. A-340..A-345, Q120..Q124. Categories and deadlines from secondary sources, pending legal verification (Q120). The app records the external notification; it never submits to the NDIS Commission. |
| R1 | 2026-12-05 | Root R8.1 (review round 1): record content extended per NDIS incident record expectations (support being provided, the person's involvement and views, contact details of people involved/witnesses, investigation findings, corrective actions) (A-348); deadline computation made exact (A-346: 24 elapsed hours; 5 business days ends at the end of the 5th business day after the awareness day); IN-05 thresholds registered (A-349); follow-up report due date computed (A-347); permissions aligned with root §3.3 (Coordinator Create/View, no Edit; Drafts visible only to the reporter and Administrators, A-315); full state machine with editors per state; incidents live in outing-service. New ACs AC-IN-17..AC-IN-32. No disagreements. |
| R2 | 2026-12-05 | Root R8.2: AC-IN-12 reworded to the open-incident API (end-to-end AC-EV-62 in T07-17); AC-IN-33 added (view audit end-to-end, T14-1). |

---

## 1. Purpose & Scope
**Purpose:** record incidents connected with outings (sessions and routes), classify reportability to the NDIS Commission, track notification deadlines, record that notifications were made, manage investigation and corrective actions to closure.

**In scope:** IN-01..IN-10. **Out of scope:** submitting to the Commission portal; complaints management; incidents unrelated to outings (Q123); WHS regulator notifications (Q124).

---

## 2. Actors & Permissions
| Resource / Feature / Action | Seed role | Scope |
|---|---|---|
| Incident / Incidents / Create | Administrator, Coordinator, Case manager, Driver, Support worker | – |
| Incident / Incidents / View | Administrator (incl. Drafts, A-315), Coordinator: All **non-Draft** incidents. Case manager: non-Draft incidents involving own clients. Driver, Support worker: own reports | A-315, A-341 |
| (implicit) own Draft | The reporter views and edits their own Draft; Administrators can view all Drafts | A-315 |
| Incident / Incidents / Edit (amend, classify fields, investigation, actions) | Administrator | All non-Draft |
| Incident / Incidents / Classify, Record notification, Close | Administrator | All |
| Incident / Incidents / Void | Administrator | All |

All incident content is sensitive; every view is audited (A-307, shared component 13 CC-09).

---

## 3. Data fields
| Field | Required | Type/Length | Validation | Sensitive? |
|---|---|---|---|---|
| Incident number | Auto | Text | Sequential, unique, never reused | No |
| Context | At least one: Session, Route, or "Other outing-related" | References / Location text | Route implies its session; references not deleted | No |
| Timezone | Auto | IANA zone | Session venue timezone, else organisation (A-306) | No |
| Occurred at | Yes | Datetime | Not in future | Yes |
| Became aware at | Yes | Datetime | ≥ Occurred at; not in future. The reporter's awareness, used as proxy for the provider's awareness (A-346) | Yes |
| Location | Yes | Text ≤255 | – | Yes |
| Reported by | Auto | Staff user | – | No |
| Involved clients | No | Clients (non-deleted) | – | Yes |
| Involved staff | No | Staff users | – | Yes |
| Other people involved / witnesses | No | Repeatable: name ≤100, role ≤50, contact phone ≤20, contact email ≤254 | Email format | Yes |
| Incident type | Yes | Injury, Illness/medical, Behaviour of concern, Missing person, Property damage, Vehicle incident, Medication error, Alleged abuse/neglect, Restrictive practice use, Near miss, Other | – | Yes |
| Support being provided at the time | Yes | Text ≤1000 | – | Yes |
| Description | Yes | Text ≤4000 | – | Yes |
| Immediate actions taken | Yes | Text ≤2000 | – | Yes |
| Person's involvement and views | No (required to Close when a client is involved) | Text ≤2000 | – | Yes |
| Emergency services contacted | Yes | Yes/No + which ≤100 | Which required when Yes | Yes |
| Reportable category | On Classify | Not reportable; Death of a person with disability; Serious injury; Abuse or neglect; Unlawful sexual or physical contact with, or assault of, a person with disability; Sexual misconduct; Unauthorised use of a restrictive practice (A-340) | – | Yes |
| Classification reason | On Classify | Text ≤1000 | – | Yes |
| Notification deadline | Auto when reportable | Datetime | A-346 | No |
| Commission notification | On Record notification | Date/time, method ≤50, reference ≤50, notified by | Date/time ≥ Became aware at, not future | Yes |
| Follow-up report due | Auto | Date | A-347 | No |
| Follow-up report submitted | No | Date/time, reference ≤50 | ≥ notification | Yes |
| Final report requested / due / submitted | No | Dates, reference ≤50 | Manual (A-347) | Yes |
| Other notifications | No | Repeatable: who (Family/guardian, Police, Case manager, Other), when, by whom, note ≤255 | – | Yes |
| Investigation findings | Required to Close | Text ≤4000 | – | Yes |
| Corrective actions | No | Repeatable: action ≤500, owner (staff user), due date, completed at | – | Yes |
| Outcome / closure note | On Close | Text ≤2000 | – | Yes |
| Amendments | Auto | Text ≤2000 each, who, when | – | Yes |
| Void reason | On Void | Text ≤255 | – | No |

---

## 4. Status lifecycle
| From → To | Trigger | Actor | Preconditions | Side effects |
|---|---|---|---|---|
| (new) → Draft | Create | Any role with Create | – | Visible only to the reporter and Administrators |
| Draft → Draft | Edit | Reporter (own Draft) | – | – |
| Draft → Submitted | Submit | Reporter | All required fields of §3 except classification/closure fields | In-app notification to Administrators and Coordinators (A-343); audit |
| Submitted → Under review | Classify | Administrator | Category + reason | Deadline and follow-up due computed if reportable |
| Under review → Under review | Re-classify, amend, add investigation/actions/notifications | Administrator | Reason for re-classification | Deadline recomputed from Became aware at; history kept |
| Under review → Closed | Close | Administrator | Reportable: Commission notification recorded; investigation findings; outcome; person's views when a client is involved | Audit |
| Closed → Under review | Reopen | Administrator | Reason ≤255 | Audit |
| Draft / Submitted / Under review → Voided | Void (duplicate / entered in error) | Admin | Reason; if classified reportable: Commission notification recorded or reason states why notification was not required | Kept; excluded from default lists |

**Who edits while Submitted:** nobody edits original fields; Administrators add amendments and classify. The reporter cannot edit after Submit (may add an amendment via an Administrator).
**Forbidden:** Delete in any state (A-344); Closed → Draft/Submitted; Voided → any; Submitted → Draft; editing original Description/Immediate actions after Submit (amendments only); Close without the preconditions.

---

## 5. Functional requirements
- **IN-01** Any user with Create can create an incident from a session, route, stop, booking or feedback screen (pre-filled) or standalone, including while the session is In progress or after Completed/Cancelled.
- **IN-02** Submit in the app. A Draft older than 2 hours after creation shows a warning to its reporter and to Administrators (A-343).
- **IN-03** Classification per A-340. Type "Restrictive practice use" (or an 08 BK-12 entry with authorised = No) with no current authorisation in 13 suggests "Unauthorised use of a restrictive practice".
- **IN-04** Deadline (A-340, A-346, pending Q120): all reportable categories except unauthorised restrictive practice → Became aware at + 24 **elapsed** hours (absolute time; DST changes do not shift it). Unauthorised restrictive practice → end (23:59:59, incident timezone) of the 5th business day after the awareness day; the awareness day is not counted; awareness on a weekend/public holiday starts counting on the next business day (A-345). If several categories apply, the reviewer selects the most serious (earliest deadline).
- **IN-05** Warnings (A-349): 24-hour category with less than 4 hours left; 5-business-day category on the last business day; "Notification overdue" after the deadline until notification is recorded. Shown on the incident list (sortable by deadline) and to reviewers/Coordinators.
- **IN-06** Record the Commission notification; the app sends nothing to the Commission.
- **IN-07** Record other notifications, follow-up and final reports. Follow-up report due = 5 business days after Became aware at for 24-hour categories (A-347, secondary source, Q122); a warning appears when due within 1 business day or overdue.
- **IN-08** Amendments after Submit, keeping the original text.
- **IN-09** Lists: by session, by client (case manager Own), all (Administrators); paginated, sortable by deadline; Voided hidden by default.
- **IN-10** Investigation findings and corrective actions with owner and due date; overdue corrective actions are flagged.

---

## 6. Business rules
- BR-IN-1 Incidents are retained per A-308 and never deleted; client deletion is blocked while involved in a non-Closed, non-Voided incident (XF-10.2).
- BR-IN-2 Session Complete is not blocked by open incidents; warning (XF-10.1).
- BR-IN-3 Incident data excluded from session emails and from exports other than EX-05.
- BR-IN-4 (XF-02.8) A deactivated/deleted reporter's incidents continue normally; Administrators can act on them.

---

## 7. Cross-feature impacts
Upstream: 03, 04, 07, 08 (BK-12), 09, 10 (FB-04.3), 13 (authorisations, view-audit component). Downstream: 04 (delete guard), 07 (Complete warning), 16 (EX-05).

---

## 8. Edge cases
1. Aware 30 hours after occurrence → deadline from awareness.
2. Re-classified to Serious injury 20 hours after awareness → 4 hours left.
3. Business days across weekend and public holiday (A-345).
4. Involved client later deleted → stored name kept.
5. Concurrent classification by two Administrators → one succeeds, the other is told the incident changed.
6. 24-hour deadline across the DST change in Sydney (first Sunday of October) → 24 elapsed hours (local clock shows 1 hour later).

---

## 9. Acceptance criteria
AC-IN-01 [IN-01] Given a driver on an In progress route When creating from a stop Then session, route and client pre-filled; Draft.

AC-IN-02 [IN-01, GEN-07] Given Description 4001 characters or Occurred at in the future Then errors; 4000 characters saves.

AC-IN-03 [§3] Given Became aware at earlier than Occurred at Then error.

AC-IN-04 [IN-04, A-346] Given aware 10/03 09:00 Australia/Sydney When classified Serious injury Then deadline 11/03 09:00 Sydney.

AC-IN-05 [IN-04, A-345, A-346] Given aware Friday 10:00, Unauthorised restrictive practice, no holidays Then deadline the following Friday 23:59:59; if the Monday in between is a public holiday Then the following Monday 23:59:59.

AC-IN-06 [IN-05, A-349] Given a 24-hour incident with 3 hours left Then warning; after the deadline without notification Then "Notification overdue".

AC-IN-07 [IN-06, §4] Given a reportable incident without notification When Close Then blocked; after recording notification with reference Then Close succeeds (with findings and outcome).

AC-IN-08 [§4, A-344] Given any incident When deleting Then not available / blocked; Admin Void without reason Then error.

AC-IN-09 [IN-08] Given Submitted When an Administrator amends the Description Then stored as amendment; the original remains.

AC-IN-10 [§2, A-341] Given case manager A When listing incidents Then only non-Draft incidents involving A's clients; others "not found".

AC-IN-11 [§2, GEN-08] Given a driver When classifying Then "permission denied".

AC-IN-12 [XF-10.1] Given session S with one Under review, one Closed and one Voided incident When the open-incident API is called for S Then it returns only the Under review incident (end-to-end Complete warning: AC-EV-62, T07-17).

AC-IN-13 [XF-10.2] Given client X in an Under review incident When deleting X Then blocked; after Close, normal XF-03 rules.

AC-IN-14 [IN-03] Given type "Restrictive practice use" and no current authorisation Then "Unauthorised use of a restrictive practice" is suggested.

AC-IN-15 [Edge 5] Given concurrent classification Then one succeeds, the other is told it changed.

AC-IN-16 [A-307] Given a coordinator opens a Submitted incident Then a view-audit entry is recorded.

AC-IN-17 [IN-02, A-343] Given a Draft created 2 hours 1 minute ago When the reporter opens the dashboard Then a "Draft not submitted" warning.

AC-IN-18 [§4] Given a Draft missing Support being provided When Submit Then error naming the field.

AC-IN-19 [§2, A-315] Given a Draft by driver D When a coordinator or case manager lists incidents Then it is not listed and direct access is "not found"; an Administrator sees it.

AC-IN-20 [§4] Given Submitted When the reporter edits the Description Then "permission denied".

AC-IN-21 [§4] Given a Closed incident When Reopen with reason Then Under review; without reason Then error.

AC-IN-22 [§4] Given a reportable incident without notification When Admin Voids with reason "duplicate of INC-12; notified under INC-12" Then Voided; a Voided incident cannot be reopened.

AC-IN-23 [§3] Given a notification date/time before Became aware at, or in the future Then error.

AC-IN-24 [IN-07, A-347] Given aware Monday 10:00, Serious injury When classified Then follow-up report due the following Monday; within 1 business day a warning.

AC-IN-25 [IN-07] Given a family/guardian notification recorded When viewing Then who/when/by whom listed.

AC-IN-26 [IN-10] Given a corrective action due yesterday not completed Then flagged overdue; Close without investigation findings Then blocked.

AC-IN-27 [§4] Given a client involved When Close without "Person's involvement and views" Then blocked.

AC-IN-28 [GEN-06] Given an incident number that does not exist, or one outside the user's scope When accessed Then "not found".

AC-IN-29 [§3] Given witness email "abc" Then error; Location 256 characters Then error; 255 saves.

AC-IN-30 [Edge 6, A-346] Given aware 03/10 (Saturday) 03:00 Sydney before the DST change on Sunday 04/10 at 02:00 Then deadline = 04/10 04:00 local (24 elapsed hours).

AC-IN-31 [IN-04, A-346] Given aware Saturday 10:00, Unauthorised restrictive practice Then deadline Friday of the next week 23:59:59 (Monday counts as day 1).

AC-IN-33 [A-307, 13 CC-09] Given an Administrator opens incident INC-7 When the outing-service view-audit store is read Then it holds an entry (Administrator, time, INC-7, context "incident").

AC-IN-32 [BR-IN-4, XF-02.8] Given the reporter is deactivated When an Administrator classifies and closes the incident Then both succeed.

---

## 10. Assumptions
Root: A-306, A-307, A-308, A-315, A-340..A-349.

## 11. Open questions
Q120, Q121, Q122, Q123, Q124, Q125.
