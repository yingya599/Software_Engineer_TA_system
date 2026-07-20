# Test Plan — SmartTA Recruitment System

> EBU6304 Group 57 | Version 1.0 | May 2026

---

## 1. Scope

This plan covers all automated unit/integration tests and the manual acceptance test suite for the SmartTA system. UI rendering tests are excluded from automation (manual only).

---

## 2. Test Objectives

- Verify all domain logic (login, job lifecycle, application status transitions, skill matching, workload)  
- Confirm CSV persistence is correct and backward-compatible with legacy row formats  
- Demonstrate that the system handles invalid inputs and edge cases gracefully  
- Achieve ≥ 90% line coverage on `controller/`, `dao/`, `model/`, `service/`, `util/` packages

---

## 3. Test Environment

| Item | Value |
|---|---|
| JDK | 17 or 21 |
| Build | Maven 3.8+ via `mvnw` |
| Test framework | JUnit 5.10 (Jupiter) |
| Assertions | JUnit 5 `Assertions.*` |
| Isolation | `@TempDir` (JUnit 5) — no production CSVs touched |
| Run command | `./mvnw test --no-transfer-progress` |

---

## 4. Test Classes Summary

### 4.1 Unit Tests (Automated)

| Class | Package | Tests | Focus |
|---|---|---|---|
| `PasswordUtilTest` | `util` | 11 | Hash generation, verify, salt uniqueness, null safety |
| `SkillMatcherTest` | `util` | 11 | Score 0–1, matched/missing sets, semicolon/comma sep, case-insensitive |
| `CsvFileManagerTest` | `dao` | 13 | Read/write/lock, malformed rows, empty file, concurrent access |
| `JobDaoTest` | `dao` | 8 | 7-col round-trip, 6-col backward compat, CRUD, no-duplicate save |
| `TAProfileDaoTest` | `dao` | 9 | Profile CRUD, 5-col legacy compat, update |
| `ApplicationDaoTest` | `dao` | 12 | App CRUD, filter by job/student/status |
| `LoginControllerTest` | `controller` | 20 | Auth success/failure per role, hashed passwords |
| `TAControllerTest` | `controller` | 16 | Apply/withdraw, closed-job guard, duplicate application |
| `MOControllerTest` | `controller` | 13 | validateJobInput, postJob, closeJob state machine, match explain |
| `WorkloadServiceTest` | `service` | 8 | wouldExceed under/over threshold, currentHours, pending not counted |

**Total: 121 automated tests**

### 4.2 Acceptance Tests (Manual)

See [`AcceptanceTests.md`](AcceptanceTests.md) — 10 scenarios, 20+ cases.

---

## 5. Test Design Approach

### 5.1 Equivalence Partitioning
Applied to all input-validation methods (`validateJobInput`, `validateProfile`):
- Valid inputs → no error
- Each required field empty/null → specific error
- Numeric fields with non-numeric text → format error
- Numeric fields at boundary (0, negative) → range error

### 5.2 State Transition Testing
`ApplicationStatus` finite state machine:

```
PENDING → SHORTLISTED ✓
PENDING → REJECTED    ✓
PENDING → ACCEPTED    ✗ (invalid transition)
SHORTLISTED → ACCEPTED  ✓
SHORTLISTED → REJECTED  ✓
ACCEPTED → *            ✗ (terminal)
REJECTED → *            ✗ (terminal)
```

`Job` status state machine:
```
Open → Closed ✓
Closed → * ✗ (IllegalStateException)
```

### 5.3 Boundary Value Analysis
- `estimatedHours = 0` → invalid (BVA lower bound)
- `estimatedHours = 1` → valid
- Workload threshold: test at threshold−1, threshold, threshold+1

### 5.4 Backward Compatibility
Legacy CSV row formats (6-col jobs, 5-col TA profiles) must be loadable without error; missing fields default to empty string or 0.

---

## 6. Regression Strategy

All tests in `src/test/` are run on every `git push` via:

```bash
./mvnw test
```

No test may be deleted or weakened without explicit team agreement. New features must include tests before merging.

---

## 7. Known Gaps & Future Work

| Gap | Priority | Notes |
|---|---|---|
| UI automation (Swing) | Low | Requires AssertJ-Swing or similar; out of scope for coursework |
| `AdminController` unit tests | Medium | Currently covered indirectly via integration |
| CSV concurrency stress test | Low | `CsvFileManagerTest` covers basic locking |
| Deadline format validation | Medium | Currently free-text; could add regex check |
