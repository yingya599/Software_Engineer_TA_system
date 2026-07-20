# SmartTA — CSV Data Format

> Owner: **Member 5** (Persistence Layer & Skill Matching).  
> Location of the canonical files: `src/main/java/com/smartta/data/`  
> Configurable via `config.properties` key `data.dir`.

All five files share the same conventions:

- **Encoding**: UTF-8, no BOM. Reader strips BOM defensively.
- **Line ending**: platform-default on write, any of `\r\n` / `\n` accepted on read.
- **Field separator**: comma `,`.
- **Skill list separator inside a single cell**: semicolon `;` (e.g. `Java;OOP;Testing`).
  Commas inside skill cells are **not** allowed because most legacy DAOs use
  fixed-arity `String.split(",", N)`.
- **Quoting**: RFC 4180 compatible. The new
  `CsvFileManager.encodeRow(...)` / `parseRow(...)` API quotes any field
  containing `,`, `"`, `\n` or `\r`, and escapes `"` as `""`. Existing
  per-entity DAOs still produce unquoted rows for backwards compatibility,
  but any new field that may carry a comma should be routed through the
  row-level API.
- **Empty cells**: kept (trailing empty fields are preserved by the parser).
- **Header row**: none. The schema is implicit and documented below.
- **Row order**: not significant; uniqueness is enforced on the primary key
  by the DAO `save(...)` (insert-or-update semantics).

---

## `admin_profiles.csv`

| # | Column     | Type   | Notes                                       |
|---|------------|--------|---------------------------------------------|
| 0 | adminID    | string | Primary key. Must start with `AD`.          |
| 1 | name       | string | Display name.                               |
| 2 | password   | string | Plain text in v1.0; will be hashed by Member 3 (`PasswordUtil`). |

**Example**

```
AD001,System Administrator,admin123
```

---

## `ta_profiles.csv`

| # | Column      | Type   | Notes                                                |
|---|-------------|--------|------------------------------------------------------|
| 0 | studentID   | string | Primary key. Must start with `TA`.                   |
| 1 | name        | string | May contain non-ASCII letters and apostrophes; must not contain commas. |
| 2 | password    | string | See note above on hashing.                           |
| 3 | skills      | string | `;`-separated list. May be empty.                    |
| 4 | cvFilePath  | string | Relative path to a `.pdf` / `.txt` CV. May be empty. |

**Examples**

```
TA001,Alice Zhang,ta123,Java;OOP;Testing,
TA004,David O'Brien,ta123,Java;Python;C++;SQL;HTML;CSS;Servlet;Networking;Concurrency;JVM;Testing,cv/david_obrien.pdf
TA005,Eve Martinez,ta123,,
```

---

## `mo_profiles.csv`

| # | Column   | Type   | Notes                                  |
|---|----------|--------|----------------------------------------|
| 0 | moID     | string | Primary key. Must start with `MO`.     |
| 1 | name     | string |                                        |
| 2 | password | string | See note above on hashing.             |

**Example**

```
MO001,Prof. Chen,mo123
```

---

## `jobs.csv`

| # | Column          | Type    | Notes                                                |
|---|-----------------|---------|------------------------------------------------------|
| 0 | jobID           | string  | Primary key.                                         |
| 1 | moduleName      | string  | Must not contain commas.                             |
| 2 | requiredSkills  | string  | `;`-separated. Used as `required` by `SkillMatcher`. |
| 3 | estimatedHours  | int     | Non-negative integer. Used in workload calculation.  |
| 4 | postedBy        | string  | The `moID` that posted the job.                      |
| 5 | status          | enum    | `Open` or `Closed`. Closed jobs reject new applications. |

**Example**

```
J001,Software Engineering,Java;OOP;Testing,8,MO001,Open
J006,Computer Networks,C++;Networking,3,MO003,Closed
```

---

## `applications.csv`

| # | Column         | Type   | Notes                                                       |
|---|----------------|--------|-------------------------------------------------------------|
| 0 | applicationID  | string | Primary key. Convention: `A` + zero-padded number.          |
| 1 | studentID      | string | FK → `ta_profiles.studentID`.                               |
| 2 | jobID          | string | FK → `jobs.jobID`.                                          |
| 3 | moduleName     | string | Denormalised copy of the job's module for display speed.    |
| 4 | status         | enum   | `Pending` / `Shortlisted` / `Accepted` / `Rejected`.        |
| 5 | submissionTime | string | `yyyy-MM-dd HH:mm` (24-hour clock).                         |

**Example**

```
A001,TA001,J001,Software Engineering,Accepted,2026-04-10 10:30
A005,TA005,J005,Machine Learning,Rejected,2026-04-13 08:55
```

---

## Seed dataset coverage matrix

The current seed CSVs intentionally cover the following test scenarios:

| Scenario                                 | Where                                                   |
|------------------------------------------|---------------------------------------------------------|
| Empty `skills` cell                      | `TA005`                                                 |
| Long skills list                         | `TA004` (11 skills)                                     |
| Apostrophe in name                       | `TA004` (`David O'Brien`)                               |
| Both `Open` and `Closed` jobs            | `J001` (Open), `J004` / `J006` (Closed)                 |
| High-hour job                            | `J005` (10h)                                            |
| Low-hour job                             | `J008` (2h)                                             |
| Skill mismatch leading to rejection      | `A005` (TA005 empty skills → ML)                        |
| All four `status` values                 | A001 Accepted / A002 Pending / A003 Shortlisted / A005 Rejected |
| Workload **boundary at threshold (15h)** | `TA006`'s Accepted apps sum to 21h (Accepted: 8+7+6) — overload |
| Multiple applications per TA             | `TA001` (A001, A009), `TA006` (A006, A007, A008)        |

The Admin → Workload tab should mark `TA006` as `OVERLOADED` after launch.
