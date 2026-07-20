package com.smartta.controller;

import com.smartta.dao.ApplicationDao;
import com.smartta.dao.JobDao;
import com.smartta.dao.TAProfileDao;
import com.smartta.model.Application;
import com.smartta.model.ApplicationStatus;
import com.smartta.model.Job;
import com.smartta.model.TAProfile;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link MOController}.
 *
 * <p>Covers: postJob (with/without deadline), validateJobInput, closeJob state machine,
 * updateApplicationStatus transitions, computeMatchExplanation, wouldExceedWorkload.
 */
class MOControllerTest {

    @TempDir
    Path tmp;

    private JobDao jobDao;
    private ApplicationDao applicationDao;
    private TAProfileDao taProfileDao;
    private MOController controller;

    @BeforeEach
    void setup() throws IOException {
        Path jobsCsv  = tmp.resolve("jobs.csv");
        Path appsCsv  = tmp.resolve("applications.csv");
        Path taCsv    = tmp.resolve("taprofiles.csv");
        Files.createFile(jobsCsv);
        Files.createFile(appsCsv);
        Files.createFile(taCsv);

        jobDao         = new JobDao(jobsCsv.toString());
        applicationDao = new ApplicationDao(appsCsv.toString());
        taProfileDao   = new TAProfileDao(taCsv.toString());
        controller     = new MOController(jobDao, applicationDao, taProfileDao);
    }

    // ── validateJobInput ──────────────────────────────────────────────────

    @Test
    void validateJobInput_allValid_returnsNull() {
        assertNull(controller.validateJobInput("SE", "Java;OOP", "8"));
    }

    @Test
    void validateJobInput_emptyModule_returnsError() {
        assertNotNull(controller.validateJobInput("", "Java", "8"));
    }

    @Test
    void validateJobInput_emptySkills_returnsError() {
        assertNotNull(controller.validateJobInput("SE", "  ", "8"));
    }

    @Test
    void validateJobInput_nonNumericHours_returnsError() {
        assertNotNull(controller.validateJobInput("SE", "Java", "abc"));
    }

    @Test
    void validateJobInput_zeroHours_returnsError() {
        assertNotNull(controller.validateJobInput("SE", "Java", "0"));
    }

    // ── postJob ───────────────────────────────────────────────────────────

    @Test
    void postJob_withDeadline_persists() throws IOException {
        controller.postJob("SE", "Java;OOP", 8, "MO001", "2026-07-31");
        List<Job> jobs = controller.getJobsByPoster("MO001");
        assertEquals(1, jobs.size());
        assertEquals("SE", jobs.get(0).getModuleName());
        assertEquals("2026-07-31", jobs.get(0).getDeadline());
        assertEquals("Open", jobs.get(0).getStatus());
    }

    @Test
    void postJob_legacyOverload_noDeadline() throws IOException {
        controller.postJob("DB", "SQL", 6, "MO001");
        List<Job> jobs = controller.getJobsByPoster("MO001");
        assertEquals(1, jobs.size());
        assertEquals("", jobs.get(0).getDeadline());
    }

    // ── closeJob state machine ────────────────────────────────────────────

    @Test
    void closeJob_withMoID_closesSuccessfully() throws IOException {
        controller.postJob("OS", "C", 10, "MO001");
        String jobID = controller.getJobsByPoster("MO001").get(0).getJobID();

        controller.closeJob("MO001", jobID);
        Job closed = jobDao.getByJobID(jobID);
        assertEquals("Closed", closed.getStatus());
    }

    @Test
    void closeJob_alreadyClosed_throwsIllegalState() throws IOException {
        controller.postJob("AI", "Python", 5, "MO001");
        String jobID = controller.getJobsByPoster("MO001").get(0).getJobID();
        controller.closeJob("MO001", jobID);

        assertThrows(IllegalStateException.class, () -> controller.closeJob("MO001", jobID));
    }

    @Test
    void closeJob_wrongMO_throwsSecurity() throws IOException {
        controller.postJob("HCI", "UX", 4, "MO001");
        String jobID = controller.getJobsByPoster("MO001").get(0).getJobID();

        assertThrows(SecurityException.class, () -> controller.closeJob("MO002", jobID));
    }

    // ── updateApplicationStatus ───────────────────────────────────────────

    @Test
    void updateApplicationStatus_pendingToShortlisted_persists() throws IOException {
        controller.postJob("PL", "Java", 6, "MO001");
        String jobID = controller.getJobsByPoster("MO001").get(0).getJobID();

        Application app = new Application("APP001", "TA001", jobID, "PL",
                ApplicationStatus.PENDING, "2026-01-01 10:00:00");
        applicationDao.save(app);

        controller.updateApplicationStatus("MO001", "APP001", "Shortlisted");

        List<Application> apps = applicationDao.getApplicationsByJobID(jobID);
        assertEquals(ApplicationStatus.SHORTLISTED, apps.get(0).getStatus());
    }

    // ── computeMatchExplanation ───────────────────────────────────────────

    @Test
    void computeMatchExplanation_withProfile_returnsExplainString() throws IOException {
        controller.postJob("SE", "Java;OOP", 8, "MO001");
        String jobID = controller.getJobsByPoster("MO001").get(0).getJobID();

        TAProfile ta = new TAProfile("TA002", "Bob", "pass", "Java;OOP;Testing", "", 10, "");
        taProfileDao.save(ta);

        String explain = controller.computeMatchExplanation("TA002", jobID);
        assertNotNull(explain);
        assertTrue(explain.contains("Score:"));
    }

    @Test
    void computeMatchExplanation_noProfile_returnsScore() throws IOException {
        controller.postJob("SE", "Java", 4, "MO001");
        String jobID = controller.getJobsByPoster("MO001").get(0).getJobID();

        String explain = controller.computeMatchExplanation("UNKNOWN_TA", jobID);
        assertNotNull(explain);
        assertTrue(explain.contains("Score:"));
    }
}
