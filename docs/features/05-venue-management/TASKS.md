# 05 Venue Management: Task breakdown

## Revision log
| Round | Date | Content |
|---|---|---|
| R0 | 2026-12-05 | First version, per feature 05 `CLAUDE.md` R3. Phase Q9 tasks (T05-7, T05-8) wait for Q9. |
| R1 | 2026-12-05 | Tasks-review R1: T05-2 venue lookup API and deactivated/reactivated events; T05-6 address-change event; T05-3 uses T07-2's session-by-venue API; T05-5 integration tests only. Partial disagreement: T05-6 does not depend on T09-4 (event + contract test only). |
| R2 | 2026-12-05 | Root R8: T05-9 venue timezone added. |
| R3 | 2026-12-05 | Root R8.1: **translated to English**; revision rows in chronological order (review #31); T05-9 extended with the timezone-change warning (AC-VN-45). |
| R4 | 2026-12-05 | Root R8.2: AC-VN-45 split; T05-9 owns AC-VN-45 (warning + event); AC-VN-46 (route reset) is owned by T09-13. |

## Tasks
| ID | Name | Scope | Difficulty | Estimated files | Depends on |
|---|---|---|---|---|---|
| T05-1 | venue-crud | VN-01 (create, view, list, edit), §3 catalogue fields at defaults, A-61, A-62, A-152, BR-3, BR-5, VN-03 for unlinked venues. AC-VN-01, 02, 03, 15, 19, 41 | 2 | 10 non-test; tests: 5 | – (03 auth/seed done) |
| T05-2 | venue-deactivate-lookup | D-4, A-24, A-51, §4.1 Active ↔ Inactive, BR-4. Venue lookup API (Active, not deleted, Name, address, timezone after T05-9) for 06, 07, 09. Deactivated/reactivated events. AC-VN-31, 34, 35, 37 | 2 | 5 non-test; tests: 5 | T05-1 |
| T05-3 | venue-delete-guard | VN-01 (delete), BR-2, XF-03, A-45, A-153, concurrency. Deleted event. AC-VN-04, 05, 06, 20, 29, 30, 42 | 4 | 5 non-test; tests: 6 | T05-1, T05-2, T07-2, T06-5 |
| T05-4 | venue-current-assessment-view | VN-04, VN-04.1..04.3, A-26, A-50, A-71, A-101. AC-VN-16, 17, 18, 21, 36 | 3 | 5 non-test; tests: 4 | T05-1, T06-7 |
| T05-5 | venue-selection-integration-tests | Integration tests only: BR-1, XF-05.4, A-150, A-102. AC-VN-07, 28, 38, 39 | 2 | 0 non-test; tests: 4 | T05-2, T07-2, T07-3, T07-11, T06-4 |
| T05-6 | venue-address-change-event | BR-1.1, XF-05.3, A-151 (event with affected sessions; warning). AC-VN-40 end-to-end at T09-11 | 3 | 3 non-test; tests: 4 | T05-1 |
| T05-7 | catalogue-import (Phase Q9) | VN-02, VN-02.1, A-63, A-140. AC-VN-08, 09, 12, 32 | 3 | 5 non-test; tests: 5 | T05-1, Q9 |
| T05-8 | catalogue-sync (Phase Q9) | VN-02.2..02.5, VN-03, VN-03.1, A-64, A-140, A-141, A-142, A-143. AC-VN-10, 11, 13, 14, 22, 23, 24, 25, 26, 27, 33 | 4 | 7 non-test; tests: 9 | T05-7, T05-6 |
| T05-9 | venue-timezone | VN-05, A-306: Timezone field (allowed Australian zones incl. Broken_Hill and Lord_Howe), lookup/event fields, warning and timezone-changed event. AC-VN-43, 44, 45 | 3 | 7 non-test (migration, entity field, DTO fields, validator, lookup field, event payload, warning DTO); tests: 4 | T05-2, T05-6 |

## Coverage
- VN-01..VN-05 and children, BR-1..BR-5: each in exactly one task (VN-01 split: create/view/list/edit T05-1, delete T05-3).
- AC-VN-01..45: each in exactly one task; AC-VN-40 verified end-to-end at T09-11; AC-VN-46 owned by T09-13.
- Providers: venue lookup (T05-2, extended by T05-9), venue events (T05-2, T05-3, T05-6, T05-9).
