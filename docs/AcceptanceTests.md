# Acceptance Tests

> Format: **Given / When / Then**  
> Each row is a complete, independently executable acceptance criterion.

---

## AT-01  Login & Role Routing

| Step | Description |
|------|-------------|
| **Given** | The application is running and the login screen is displayed |
| **When** | User enters username `MO001` and password `mo123`, then clicks Login |
| **Then** | MO Workspace opens with title containing `MO001`; TA Workspace and Admin Workspace are not shown |

| Step | Description |
|------|-------------|
| **Given** | Login screen is displayed |
| **When** | User enters wrong password `wrongpw` for `MO001` |
| **Then** | An error dialog is shown; no workspace opens |

---

## AT-02  Post a Job (MO)

| Step | Description |
|------|-------------|
| **Given** | MO is logged in and on the "Post Job" tab |
| **When** | MO fills Module=`Networks`, Skills=`C++;Networking`, Hours=`6`, Deadline=`2026-09-01` and clicks "Post Job" |
| **Then** | Success dialog appears; "Manage Jobs" table gains a new row with Status=`Open` and Deadline=`2026-09-01` |

| Step | Description |
|------|-------------|
| **Given** | MO is on the "Post Job" tab |
| **When** | MO leaves Hours blank and clicks "Post Job" |
| **Then** | Validation warning dialog appears; no job is saved |

---

## AT-03  Close a Job (Open → Closed)

| Step | Description |
|------|-------------|
| **Given** | An Open job `J001` exists in MO's "Manage Jobs" table |
| **When** | MO selects row J001 and clicks "Close Selected Job", then confirms |
| **Then** | Status column for J001 becomes `Closed`; CSV file reflects `Closed` |

| Step | Description |
|------|-------------|
| **Given** | Job `J001` is already Closed |
| **When** | MO selects J001 and clicks "Close Selected Job" |
| **Then** | Dialog says "Job is already Closed"; no confirmation prompt; status unchanged |

---

## AT-04  Application Blocked on Closed Job (TA)

| Step | Description |
|------|-------------|
| **Given** | Job `J004` has status `Closed`; TA `TA001` is logged in |
| **When** | TA attempts to apply for job `J004` |
| **Then** | Error message displayed: `Cannot apply: job "J004" is already Closed.` |

---

## AT-05  TA Applies for Open Job

| Step | Description |
|------|-------------|
| **Given** | Job `J001` is Open; TA `TA001` has not applied before |
| **When** | TA selects `J001` and clicks "Apply" |
| **Then** | Application appears in TA's application list with status `Pending`; MO's Applications tab shows the new entry |

---

## AT-06  Inline Status Update (MO)

| Step | Description |
|------|-------------|
| **Given** | MO has an application row with status `Pending` in the Applications table |
| **When** | MO clicks the Status cell, selects `Shortlisted` from the dropdown, then clicks elsewhere |
| **Then** | Row status shows `Shortlisted`; restarting the app and reloading shows `Shortlisted` (persisted) |

| Step | Description |
|------|-------------|
| **Given** | Application status is `Pending` |
| **When** | MO tries to set status directly to `Accepted` (skipping Shortlisted) |
| **Then** | Error dialog shown (`Invalid transition`); status reverts to `Pending` |

---

## AT-07  Workload Warning on Accept (MO)

| Step | Description |
|------|-------------|
| **Given** | TA `TA001` already has 13 accepted hours; threshold = 15; new job has 5 hours |
| **When** | MO changes application status to `Accepted` |
| **Then** | Warning dialog: "would exceed workload threshold. Continue?" with Yes/No |

| Step | Description |
|------|-------------|
| **Given** | Same scenario, warning dialog is shown |
| **When** | MO clicks **No** |
| **Then** | Application status reverts to previous value; no CSV change |

| Step | Description |
|------|-------------|
| **Given** | Same scenario, warning dialog is shown |
| **When** | MO clicks **Yes** |
| **Then** | Status persists as `Accepted` |

---

## AT-08  Match Score Column (MO)

| Step | Description |
|------|-------------|
| **Given** | Job `J001` requires `Java;OOP`; TA `TA001` has skills `Java;Python` |
| **When** | MO views applications for J001 |
| **Then** | Match Score column shows a score string containing `Score:` and lists matched/missing skills |

---

## AT-09  MO Dashboard Statistics

| Step | Description |
|------|-------------|
| **Given** | MO has 3 Open jobs, 1 Closed job, 2 Pending apps, 1 Accepted app |
| **When** | MO opens the Dashboard tab |
| **Then** | Stat cards show: Open Jobs=3, Closed Jobs=1, Total Jobs=4, Pending=2, Accepted=1 |
| **And** | "Recent Job Postings" table shows the latest jobs (most recent first) |

---

## AT-10  Admin Workload Dashboard

| Step | Description |
|------|-------------|
| **Given** | Admin `admin001` is logged in and on the Workload tab |
| **When** | Admin views the workload table |
| **Then** | Each TA row shows their total accepted hours and an "Over Threshold" flag if hours > 15 |
