package com.smartta;

import com.smartta.dao.ApplicationDao;
import com.smartta.dao.JobDao;
import com.smartta.dao.TAProfileDao;
import com.smartta.controller.MOController;
import com.smartta.controller.TAController;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Shared base class for integration-style tests that need multiple DAOs.
 *
 * <h3>Usage</h3>
 * Extend this class, then call the factory helpers:
 * 
 * <pre>
 * class MyTest extends BaseTest {
 *     &#64;Test
 *     void example() throws IOException {
 *         JobDao dao = jobDao();
 *         // ...
 *     }
 * }
 * </pre>
 *
 * <h3>Isolation guarantee</h3>
 * Every test method gets a fresh {@link #tmp} directory via JUnit 5's
 * {@link TempDir}. No production CSV files are read or written.
 *
 * <h3>Seed data</h3>
 * Call {@link #seedJobs()}, {@link #seedTaProfiles()}, or
 * {@link #seedApplications()} to pre-populate the temp CSVs with
 * realistic sample rows before exercising higher-level logic.
 */
public abstract class BaseTest {

    /** JUnit 5 injects a fresh temporary directory for every test. */
    @TempDir
    protected Path tmp;

    // ── Resolved paths (set by setUp) ─────────────────────────────────────
    protected Path jobsCsv;
    protected Path appsCsv;
    protected Path taCsv;
    protected Path moCsv;
    protected Path adminCsv;

    /**
     * Creates all five empty CSV files in the temp directory before each test.
     * Subclasses may {@code @Override} this but should call {@code super.setUp()}.
     */
    @BeforeEach
    public void setUp() throws IOException {
        jobsCsv = tmp.resolve("jobs.csv");
        appsCsv = tmp.resolve("applications.csv");
        taCsv = tmp.resolve("ta_profiles.csv");
        moCsv = tmp.resolve("mo_profiles.csv");
        adminCsv = tmp.resolve("admin_profiles.csv");
        for (Path p : new Path[] { jobsCsv, appsCsv, taCsv, moCsv, adminCsv }) {
            Files.createFile(p);
        }
    }

    // ── DAO factory helpers ──────────────────────────────────────────────

    /** @return a fresh {@link JobDao} pointing at the temp CSV. */
    protected JobDao jobDao() {
        return new JobDao(jobsCsv.toString());
    }

    /** @return a fresh {@link ApplicationDao} pointing at the temp CSV. */
    protected ApplicationDao applicationDao() {
        return new ApplicationDao(appsCsv.toString());
    }

    /** @return a fresh {@link TAProfileDao} pointing at the temp CSV. */
    protected TAProfileDao taProfileDao() {
        return new TAProfileDao(taCsv.toString());
    }

    /**
     * @return a fresh {@link MOController} wired to all three temp DAOs.
     *         Uses package-private DI constructor.
     */
    protected MOController moController() {
        return new MOController(jobDao(), applicationDao(), taProfileDao());
    }

    /**
     * @return a fresh {@link TAController} wired to temp DAOs.
     */
    protected TAController taController() {
        return new TAController(taProfileDao(), jobDao(), applicationDao());
    }

    // ── Seed helpers ─────────────────────────────────────────────────────

    /**
     * Writes three realistic job rows to {@link #jobsCsv}.
     * Row format: {@code jobID,module,skills,hours,postedBy,status,deadline}
     */
    protected void seedJobs() throws IOException {
        Files.writeString(jobsCsv,
                "J001,Software Engineering,Java;OOP;Testing,8,MO001,Open,2026-08-31\n" +
                        "J002,Web Development,Servlet;HTML;Java,6,MO001,Open,\n" +
                        "J003,Database Systems,SQL;Java,4,MO002,Closed,2026-07-01\n");
    }

    /**
     * Writes two realistic TA profile rows to {@link #taCsv}.
     * Row format: 7-column with availability and preferredModules.
     */
    protected void seedTaProfiles() throws IOException {
        Files.writeString(taCsv,
                "TA001,Alice,pass1,Java;OOP;Testing,,20,SE\n" +
                        "TA002,Bob,pass2,Python;ML,,15,\n");
    }

    /**
     * Writes two realistic application rows to {@link #appsCsv}.
     * Requires {@link #seedJobs()} to have been called first so IDs match.
     */
    protected void seedApplications() throws IOException {
        Files.writeString(appsCsv,
                "APP001,TA001,J001,Software Engineering,Pending,2026-05-01 09:00:00\n" +
                        "APP002,TA002,J002,Web Development,Shortlisted,2026-05-02 10:00:00\n");
    }
}
