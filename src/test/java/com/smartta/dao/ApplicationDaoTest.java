package com.smartta.dao;

import com.smartta.model.Application;
import com.smartta.model.ApplicationStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link ApplicationDao}.
 *
 * Uses the package-private file-path constructor so tests run against a
 * temporary CSV file and never touch production data.
 */
class ApplicationDaoTest {

    @TempDir
    Path tempDir;

    private ApplicationDao dao;

    private static Application makeApp(String appId, String studentId, String jobId, ApplicationStatus status) {
        return new Application(appId, studentId, jobId, "TestModule", status, "2024-01-01 10:00:00");
    }

    @BeforeEach
    void setUp() {
        String tempFile = tempDir.resolve("applications.csv").toString();
        dao = new ApplicationDao(tempFile);
    }

    @Test
    void getAll_emptyFileReturnsEmptyList() throws IOException {
        assertTrue(dao.getAll().isEmpty());
    }

    @Test
    void save_insertsNewApplication() throws IOException {
        Application app = makeApp("APP001", "TA001", "JOB001", ApplicationStatus.PENDING);
        dao.save(app);

        List<Application> all = dao.getAll();
        assertEquals(1, all.size());
        assertEquals("APP001", all.get(0).getApplicationID());
        assertEquals(ApplicationStatus.PENDING, all.get(0).getStatus());
    }

    @Test
    void save_updatesExistingApplication() throws IOException {
        Application app = makeApp("APP001", "TA001", "JOB001", ApplicationStatus.PENDING);
        dao.save(app);

        app.transitionTo(ApplicationStatus.SHORTLISTED);
        dao.save(app);

        List<Application> all = dao.getAll();
        assertEquals(1, all.size(), "update must not create a second row");
        assertEquals(ApplicationStatus.SHORTLISTED, all.get(0).getStatus());
    }

    @Test
    void save_duplicateStudentJobPairThrows() throws IOException {
        dao.save(makeApp("APP001", "TA001", "JOB001", ApplicationStatus.PENDING));

        Application dup = makeApp("APP002", "TA001", "JOB001", ApplicationStatus.PENDING);
        assertThrows(IllegalStateException.class, () -> dao.save(dup),
                "Saving a duplicate (studentID, jobID) pair must throw");
    }

    @Test
    void save_sameStudentDifferentJobAllowed() throws IOException {
        dao.save(makeApp("APP001", "TA001", "JOB001", ApplicationStatus.PENDING));
        dao.save(makeApp("APP002", "TA001", "JOB002", ApplicationStatus.PENDING));
        assertEquals(2, dao.getAll().size());
    }

    @Test
    void getByApplicationID_returnsCorrectRecord() throws IOException {
        dao.save(makeApp("APP001", "TA001", "JOB001", ApplicationStatus.PENDING));
        dao.save(makeApp("APP002", "TA002", "JOB002", ApplicationStatus.ACCEPTED));

        Application found = dao.getByApplicationID("APP002");
        assertNotNull(found);
        assertEquals("TA002", found.getStudentID());
        assertEquals(ApplicationStatus.ACCEPTED, found.getStatus());
    }

    @Test
    void getByApplicationID_missingReturnsNull() throws IOException {
        assertNull(dao.getByApplicationID("NOTEXIST"));
    }

    @Test
    void getApplicationsByStudentID_filtersCorrectly() throws IOException {
        dao.save(makeApp("APP001", "TA001", "JOB001", ApplicationStatus.PENDING));
        dao.save(makeApp("APP002", "TA002", "JOB002", ApplicationStatus.PENDING));
        dao.save(makeApp("APP003", "TA001", "JOB003", ApplicationStatus.REJECTED));

        List<Application> ta1Apps = dao.getApplicationsByStudentID("TA001");
        assertEquals(2, ta1Apps.size());
        assertTrue(ta1Apps.stream().allMatch(a -> "TA001".equals(a.getStudentID())));
    }

    @Test
    void getApplicationsByJobID_filtersCorrectly() throws IOException {
        dao.save(makeApp("APP001", "TA001", "JOB001", ApplicationStatus.PENDING));
        dao.save(makeApp("APP002", "TA002", "JOB001", ApplicationStatus.SHORTLISTED));
        dao.save(makeApp("APP003", "TA003", "JOB002", ApplicationStatus.PENDING));

        List<Application> job1Apps = dao.getApplicationsByJobID("JOB001");
        assertEquals(2, job1Apps.size());
    }

    @Test
    void statusRoundTrip_preservedAcrossReadWrite() throws IOException {
        dao.save(makeApp("APP001", "TA001", "JOB001", ApplicationStatus.SHORTLISTED));

        Application loaded = dao.getByApplicationID("APP001");
        assertNotNull(loaded);
        assertEquals(ApplicationStatus.SHORTLISTED, loaded.getStatus());
        assertEquals("Shortlisted", loaded.getStatus().getDisplayName());
    }

    @Test
    void isDuplicateApplication_returnsTrueForExistingPair() throws IOException {
        dao.save(makeApp("APP001", "TA001", "JOB001", ApplicationStatus.PENDING));
        assertTrue(dao.isDuplicateApplication("TA001", "JOB001"));
    }

    @Test
    void isDuplicateApplication_returnsFalseForNewPair() throws IOException {
        dao.save(makeApp("APP001", "TA001", "JOB001", ApplicationStatus.PENDING));
        assertFalse(dao.isDuplicateApplication("TA001", "JOB002"));
        assertFalse(dao.isDuplicateApplication("TA002", "JOB001"));
    }
}
