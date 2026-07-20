package com.smartta.dao;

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
 * Unit tests for {@link TAProfileDao}.
 *
 * <p>Each test gets its own temporary CSV file so production data is never
 * touched and tests are completely isolated from each other.
 */
class TAProfileDaoTest {

    @TempDir
    Path tempDir;

    private Path csvFile;
    private TAProfileDao dao;

    @BeforeEach
    void setUp() throws IOException {
        csvFile = tempDir.resolve("ta_profiles_test.csv");
        Files.createFile(csvFile);
        dao = new TAProfileDao(csvFile.toString());
    }

    // ── Backward compatibility ────────────────────────────────────────────────

    @Test
    void fromCSV_legacyFiveColumns_defaultsApplied() {
        TAProfile p = TAProfile.fromCSV("TA001,Alice,pass123,Java;OOP,cv/TA001_cv.pdf");
        assertEquals("TA001",              p.getStudentID());
        assertEquals("Alice",              p.getName());
        assertEquals("Java;OOP",           p.getSkills());
        assertEquals("cv/TA001_cv.pdf",    p.getCvFilePath());
        assertEquals(0,                    p.getAvailability(),
                "legacy row should default availability to 0");
        assertEquals("",                   p.getPreferredModules(),
                "legacy row should default preferredModules to empty string");
    }

    @Test
    void save_legacyProfileUpgradedOnWrite() throws IOException {
        // Seed with a 5-column legacy row
        Files.writeString(csvFile, "TA001,Alice,pass123,Java;OOP,cv/cv.pdf\n");

        TAProfile loaded = dao.getByStudentID("TA001");
        assertNotNull(loaded);
        assertEquals(0, loaded.getAvailability());
        assertEquals("", loaded.getPreferredModules());

        // Update with new fields and re-read
        loaded.setAvailability(12);
        loaded.setPreferredModules("Software Engineering");
        dao.save(loaded);

        TAProfile reloaded = dao.getByStudentID("TA001");
        assertNotNull(reloaded);
        assertEquals(12, reloaded.getAvailability());
        assertEquals("Software Engineering", reloaded.getPreferredModules());
    }

    // ── 7-column CSV round-trip ───────────────────────────────────────────────

    @Test
    void save_newProfile_sevenColumnRoundTrip() throws IOException {
        TAProfile profile = new TAProfile(
                "TA002", "Bob", "secret", "Python;ML", "cv/TA002_bob.pdf", 20, "ML;AI");
        dao.save(profile);

        TAProfile loaded = dao.getByStudentID("TA002");
        assertNotNull(loaded);
        assertEquals("TA002",           loaded.getStudentID());
        assertEquals("Bob",             loaded.getName());
        assertEquals("secret",          loaded.getPassword());
        assertEquals("Python;ML",       loaded.getSkills());
        assertEquals("cv/TA002_bob.pdf",loaded.getCvFilePath());
        assertEquals(20,                loaded.getAvailability());
        assertEquals("ML;AI",           loaded.getPreferredModules());
    }

    @Test
    void save_updateExisting_overwritesAllFields() throws IOException {
        TAProfile original = new TAProfile("TA003", "Carol", "pw", "Java", "", 5, "");
        dao.save(original);

        TAProfile updated = new TAProfile("TA003", "Carol Updated", "pw", "Java;Kotlin", "cv/cv.pdf", 15, "OOP");
        dao.save(updated);

        List<TAProfile> all = dao.getAll();
        assertEquals(1, all.size(), "no duplicate row should be created on update");

        TAProfile loaded = dao.getByStudentID("TA003");
        assertEquals("Carol Updated", loaded.getName());
        assertEquals(15,              loaded.getAvailability());
        assertEquals("OOP",           loaded.getPreferredModules());
    }

    // ── CV path persistence ───────────────────────────────────────────────────

    @Test
    void save_cvRelativePath_persistedAndReloaded() throws IOException {
        TAProfile p = new TAProfile("TA004", "Dave", "pw", "C++", "cv/TA004_dave.pdf", 8, "");
        dao.save(p);

        TAProfile loaded = dao.getByStudentID("TA004");
        assertEquals("cv/TA004_dave.pdf", loaded.getCvFilePath());
    }

    @Test
    void save_emptyCvPath_persistedAsEmpty() throws IOException {
        TAProfile p = new TAProfile("TA005", "Eve", "pw", "Haskell", "", 0, "");
        dao.save(p);

        TAProfile loaded = dao.getByStudentID("TA005");
        assertEquals("", loaded.getCvFilePath());
    }

    // ── getAll ────────────────────────────────────────────────────────────────

    @Test
    void getAll_multipleProfiles_allReturned() throws IOException {
        dao.save(new TAProfile("TA010", "A", "p", "Java", "", 0, ""));
        dao.save(new TAProfile("TA011", "B", "p", "SQL",  "", 0, ""));
        dao.save(new TAProfile("TA012", "C", "p", "C++",  "", 0, ""));

        assertEquals(3, dao.getAll().size());
    }

    // ── getByStudentID ────────────────────────────────────────────────────────

    @Test
    void getByStudentID_nonExistent_returnsNull() throws IOException {
        assertNull(dao.getByStudentID("DOES_NOT_EXIST"));
    }

    // ── availability boundary ─────────────────────────────────────────────────

    @Test
    void availability_boundaryValues_roundTrip() throws IOException {
        dao.save(new TAProfile("TA020", "Max", "pw", "Java", "", 0, ""));
        dao.save(new TAProfile("TA021", "Min", "pw", "Java", "", 40, ""));

        assertEquals(0,  dao.getByStudentID("TA020").getAvailability());
        assertEquals(40, dao.getByStudentID("TA021").getAvailability());
    }
}
