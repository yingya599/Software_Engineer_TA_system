package com.smartta.dao;

import com.smartta.model.Job;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link JobDao}.
 *
 * <p>Covers: save/list round-trip (with deadline), backward-compat 6-column rows,
 * status update (Open → Closed), getByJobID, getJobsByPoster.
 */
class JobDaoTest {

    @TempDir
    Path tmp;

    private JobDao dao;

    @BeforeEach
    void setup() throws IOException {
        Path csv = tmp.resolve("jobs.csv");
        Files.createFile(csv);
        dao = new JobDao(csv.toString());
    }

    // ── round-trip with deadline ───────────────────────────────────────────

    @Test
    void saveAndGetAll_roundTrip_withDeadline() throws IOException {
        Job job = new Job("J001", "SE", "Java;OOP", 8, "MO001", "Open", "2026-07-31");
        dao.save(job);

        List<Job> all = dao.getAll();
        assertEquals(1, all.size());
        Job loaded = all.get(0);
        assertEquals("J001", loaded.getJobID());
        assertEquals("SE", loaded.getModuleName());
        assertEquals("2026-07-31", loaded.getDeadline());
        assertEquals("Open", loaded.getStatus());
    }

    @Test
    void saveAndGetAll_roundTrip_noDeadline() throws IOException {
        Job job = new Job("J002", "DB", "SQL", 6, "MO001", "Open");
        dao.save(job);

        Job loaded = dao.getAll().get(0);
        assertEquals("J002", loaded.getJobID());
        assertEquals("", loaded.getDeadline());
    }

    // ── backward compat: 6-column legacy row ──────────────────────────────

    @Test
    void fromCSV_legacySixColumns_deadlineDefaultsToEmpty() throws IOException {
        Path csv = tmp.resolve("legacy.csv");
        Files.writeString(csv, "J003,Algorithms,Java,10,MO002,Open\n");
        JobDao legacyDao = new JobDao(csv.toString());

        List<Job> all = legacyDao.getAll();
        assertEquals(1, all.size());
        assertEquals("", all.get(0).getDeadline());
        assertEquals("Open", all.get(0).getStatus());
    }

    // ── getByJobID ─────────────────────────────────────────────────────────

    @Test
    void getByJobID_found() throws IOException {
        dao.save(new Job("J010", "AI", "Python", 5, "MO001", "Open", ""));
        Job found = dao.getByJobID("J010");
        assertNotNull(found);
        assertEquals("AI", found.getModuleName());
    }

    @Test
    void getByJobID_notFound_returnsNull() throws IOException {
        assertNull(dao.getByJobID("GHOST"));
    }

    // ── getJobsByPoster ────────────────────────────────────────────────────

    @Test
    void getJobsByPoster_filtersCorrectly() throws IOException {
        dao.save(new Job("J1", "M1", "Java", 4, "MO001", "Open"));
        dao.save(new Job("J2", "M2", "SQL",  4, "MO002", "Open"));
        dao.save(new Job("J3", "M3", "OOP",  4, "MO001", "Closed"));

        List<Job> mo1Jobs = dao.getJobsByPoster("MO001");
        assertEquals(2, mo1Jobs.size());
        assertTrue(mo1Jobs.stream().allMatch(j -> j.getPostedBy().equals("MO001")));
    }

    // ── status update (Open → Closed) ─────────────────────────────────────

    @Test
    void closeJob_persistsStatusChange() throws IOException {
        dao.save(new Job("J020", "OS", "C", 12, "MO001", "Open", ""));
        Job job = dao.getByJobID("J020");
        job.setStatus("Closed");
        dao.save(job);

        Job reloaded = dao.getByJobID("J020");
        assertEquals("Closed", reloaded.getStatus());
    }

    // ── multiple saves don't duplicate ────────────────────────────────────

    @Test
    void saveTwice_doesNotDuplicate() throws IOException {
        Job job = new Job("J030", "HCI", "UX", 3, "MO003", "Open", "");
        dao.save(job);
        dao.save(job);
        assertEquals(1, dao.getAll().size());
    }
}
