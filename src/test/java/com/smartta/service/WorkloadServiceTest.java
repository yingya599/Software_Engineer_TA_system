package com.smartta.service;

import com.smartta.BaseTest;
import com.smartta.model.Application;
import com.smartta.model.ApplicationStatus;
import com.smartta.model.Job;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link WorkloadService}.
 *
 * <p>Extends {@link BaseTest} for isolated temp-file DAOs.
 * Covers: wouldExceed returns false when under threshold,
 * returns true when over, handles missing job/profile gracefully.
 */
class WorkloadServiceTest extends BaseTest {

    // ── helper ────────────────────────────────────────────────────────────

    private WorkloadService service() {
        return new WorkloadService(applicationDao(), jobDao());
    }

    // ── wouldExceed: under threshold ─────────────────────────────────────

    @Test
    void wouldExceed_noExistingWork_smallJob_returnsFalse() throws IOException {
        // threshold default = 15; adding 5h job → 5 ≤ 15 → false
        var jDao = jobDao();
        jDao.save(new Job("J1", "SE", "Java", 5, "MO1", "Open", ""));
        var svc = new WorkloadService(applicationDao(), jDao);
        assertFalse(svc.wouldExceed("TA001", "J1"));
    }

    @Test
    void wouldExceed_existingAccepted_totalUnder_returnsFalse() throws IOException {
        var jDao = jobDao();
        var aDao = applicationDao();
        jDao.save(new Job("J1", "SE", "Java", 6, "MO1", "Open", ""));
        jDao.save(new Job("J2", "DB", "SQL",  4, "MO1", "Open", ""));
        // TA already has J1 accepted (6h); adding J2 (4h) → 10 ≤ 15
        aDao.save(new Application("APP1", "TA001", "J1", "SE", ApplicationStatus.ACCEPTED, "2026-01-01 10:00:00"));
        var svc = new WorkloadService(aDao, jDao);
        assertFalse(svc.wouldExceed("TA001", "J2"));
    }

    // ── wouldExceed: over threshold ───────────────────────────────────────

    @Test
    void wouldExceed_totalExceedsThreshold_returnsTrue() throws IOException {
        var jDao = jobDao();
        var aDao = applicationDao();
        // Accepted: 8 + 6 = 14h already; adding 3h → 17 > 15
        jDao.save(new Job("J1", "SE",  "Java", 8, "MO1", "Open", ""));
        jDao.save(new Job("J2", "Web", "HTML", 6, "MO1", "Open", ""));
        jDao.save(new Job("J3", "OS",  "C",    3, "MO1", "Open", ""));
        aDao.save(new Application("APP1", "TA001", "J1", "SE",  ApplicationStatus.ACCEPTED, "2026-01-01 10:00:00"));
        aDao.save(new Application("APP2", "TA001", "J2", "Web", ApplicationStatus.ACCEPTED, "2026-01-01 11:00:00"));
        var svc = new WorkloadService(aDao, jDao);
        assertTrue(svc.wouldExceed("TA001", "J3"));
    }

    // ── edge cases ────────────────────────────────────────────────────────

    @Test
    void wouldExceed_unknownJob_returnsFalse() throws IOException {
        // extra=0 for unknown job, so 0 ≤ threshold → false
        assertFalse(service().wouldExceed("TA001", "GHOST"));
    }

    @Test
    void wouldExceed_onlyPendingApps_notCounted() throws IOException {
        var jDao = jobDao();
        var aDao = applicationDao();
        jDao.save(new Job("J1", "SE", "Java", 12, "MO1", "Open", ""));
        jDao.save(new Job("J2", "DB", "SQL",   6, "MO1", "Open", ""));
        // Pending apps are NOT counted toward workload
        aDao.save(new Application("APP1", "TA001", "J1", "SE", ApplicationStatus.PENDING, "2026-01-01 10:00:00"));
        var svc = new WorkloadService(aDao, jDao);
        assertFalse(svc.wouldExceed("TA001", "J2"));  // 0+6=6 ≤ 15
    }

    // ── currentHours ─────────────────────────────────────────────────────

    @Test
    void currentHours_sumAcceptedOnly() throws IOException {
        var jDao = jobDao();
        var aDao = applicationDao();
        jDao.save(new Job("J1", "SE",  "Java", 8, "MO1", "Open", ""));
        jDao.save(new Job("J2", "Web", "HTML", 5, "MO1", "Open", ""));
        jDao.save(new Job("J3", "OS",  "C",    4, "MO1", "Open", ""));
        aDao.save(new Application("APP1", "TA001", "J1", "SE",  ApplicationStatus.ACCEPTED,   "2026-01-01 10:00:00"));
        aDao.save(new Application("APP2", "TA001", "J2", "Web", ApplicationStatus.REJECTED,   "2026-01-01 10:00:00"));
        aDao.save(new Application("APP3", "TA001", "J3", "OS",  ApplicationStatus.SHORTLISTED,"2026-01-01 10:00:00"));
        var svc = new WorkloadService(aDao, jDao);
        assertEquals(8, svc.currentHours("TA001"));
    }
}
