package com.smartta.controller;

import com.smartta.dao.ApplicationDao;
import com.smartta.dao.JobDao;
import com.smartta.dao.MatchResultDao;
import com.smartta.dao.TAProfileDao;
import com.smartta.model.MatchResult;
import com.smartta.model.TAProfile;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link TAController}.
 *
 * <p>
 * Uses the package-private DI constructor and temporary directories so
 * production CSV files are never touched.
 */
class TAControllerTest {

    @TempDir
    Path tempDir;

    private TAProfileDao taDao;
    private TAController controller;
    private MatchResultDao matchResultDao;

    @BeforeEach
    void setUp() throws IOException {
        Path taFile = tempDir.resolve("ta.csv");
        Path jobFile = tempDir.resolve("jobs.csv");
        Path appFile = tempDir.resolve("apps.csv");
        Path matchFile = tempDir.resolve("match_results.csv");
        Files.createFile(taFile);
        Files.createFile(jobFile);
        Files.createFile(appFile);
        Files.createFile(matchFile);

        taDao = new TAProfileDao(taFile.toString());
        JobDao jobDao = new JobDao(jobFile.toString());
        ApplicationDao appDao = new ApplicationDao(appFile.toString());
        matchResultDao = new MatchResultDao(matchFile.toString());
        controller = new TAController(taDao, jobDao, appDao, matchResultDao);
    }

    // ── validateProfileInput ──────────────────────────────────────────────────

    @Test
    void validate_allValid_returnsNull() {
        assertNull(controller.validateProfileInput("Alice", "Java;OOP", "20"));
    }

    @Test
    void validate_emptyName_returnsError() {
        assertNotNull(controller.validateProfileInput("", "Java", "10"));
        assertNotNull(controller.validateProfileInput("  ", "Java", "10"));
        assertNotNull(controller.validateProfileInput(null, "Java", "10"));
    }

    @Test
    void validate_emptySkills_returnsError() {
        assertNotNull(controller.validateProfileInput("Alice", "", "10"));
        assertNotNull(controller.validateProfileInput("Alice", null, "10"));
    }

    @Test
    void validate_nonNumericAvailability_returnsError() {
        String err = controller.validateProfileInput("Alice", "Java", "abc");
        assertNotNull(err);
        assertTrue(err.toLowerCase().contains("number"));
    }

    @Test
    void validate_availabilityBelowZero_returnsError() {
        assertNotNull(controller.validateProfileInput("Alice", "Java", "-1"));
    }

    @Test
    void validate_availabilityAbove40_returnsError() {
        assertNotNull(controller.validateProfileInput("Alice", "Java", "41"));
    }

    @Test
    void validate_availabilityAt0_returnsNull() {
        assertNull(controller.validateProfileInput("Alice", "Java", "0"));
    }

    @Test
    void validate_availabilityAt40_returnsNull() {
        assertNull(controller.validateProfileInput("Alice", "Java", "40"));
    }

    // ── createOrUpdateProfile ────────────────────────────────────────────────

    @Test
    void createProfile_newTA_allFieldsPersisted() throws IOException {
        controller.createOrUpdateProfile("TA099", "Tester", "Python", "cv/t.pdf", 15, "ML;AI");

        TAProfile loaded = taDao.getByStudentID("TA099");
        assertNotNull(loaded);
        assertEquals("Tester", loaded.getName());
        assertEquals("Python", loaded.getSkills());
        assertEquals("cv/t.pdf", loaded.getCvFilePath());
        assertEquals(15, loaded.getAvailability());
        assertEquals("ML;AI", loaded.getPreferredModules());
    }

    @Test
    void updateProfile_preservesPassword() throws IOException {
        taDao.save(new TAProfile("TA100", "User", "mySecret", "Java", "", 5, ""));
        controller.createOrUpdateProfile("TA100", "User Renamed", "Java;Kotlin", "", 10, "OOP");

        TAProfile loaded = taDao.getByStudentID("TA100");
        assertEquals("mySecret", loaded.getPassword(),
                "password must be preserved when updating via controller");
        assertEquals(10, loaded.getAvailability());
    }

    @Test
    void legacyOverload_preservesAvailabilityAndPreferredModules() throws IOException {
        taDao.save(new TAProfile("TA101", "Old", "pw", "C++", "", 30, "Systems;OS"));
        // Use the 4-arg legacy overload
        controller.createOrUpdateProfile("TA101", "Old Renamed", "C++;Rust", "");

        TAProfile loaded = taDao.getByStudentID("TA101");
        assertEquals(30, loaded.getAvailability(), "legacy overload must preserve availability");
        assertEquals("Systems;OS", loaded.getPreferredModules(), "legacy overload must preserve preferredModules");
    }

    @Test
    void getSavedJobMatches_returnsPersistedMatches() throws IOException {
        MatchResult result = new MatchResult();
        result.setStudentId("TA099");
        result.setJobId("J001");
        result.setModuleName("Database Systems");
        result.setEstimatedHours(6);
        result.setScore(88);
        result.setLevel("Excellent");
        result.setStrengths(java.util.Arrays.asList("Strong SQL", "Relevant modules"));
        result.setConcerns(java.util.Collections.singletonList("Limited availability"));
        result.setSummary("Strong overall fit.");

        matchResultDao.saveForStudent("TA099", java.util.Collections.singletonList(result));

        java.util.List<MatchResult> saved = controller.getSavedJobMatches("TA099");
        assertEquals(1, saved.size());
        assertEquals("J001", saved.get(0).getJobId());
        assertEquals(88, saved.get(0).getScore());
        assertEquals("Strong overall fit.", saved.get(0).getSummary());
    }

    // ── uploadCv ─────────────────────────────────────────────────────────────

    @Test
    void uploadCv_invalidExtension_throwsIllegalArgument() throws IOException {
        File docFile = tempDir.resolve("resume.doc").toFile();
        Files.writeString(docFile.toPath(), "fake doc content");

        assertThrows(IllegalArgumentException.class,
                () -> controller.uploadCv("TA099", docFile, tempDir));
    }

    @Test
    void uploadCv_validPdf_returnsRelativePath() throws IOException {
        File pdf = tempDir.resolve("resume.pdf").toFile();
        Files.writeString(pdf.toPath(), "%PDF-1.4 fake content");

        String rel = controller.uploadCv("TA099", pdf, tempDir);
        assertEquals("cv/TA099_resume.pdf", rel);
    }

    @Test
    void uploadCv_validTxt_returnsRelativePath() throws IOException {
        File txt = tempDir.resolve("cv.txt").toFile();
        Files.writeString(txt.toPath(), "My curriculum vitae");

        String rel = controller.uploadCv("TA099", txt, tempDir);
        assertEquals("cv/TA099_cv.txt", rel);
    }

    @Test
    void uploadCv_copiesFileToDataDir() throws IOException {
        File pdf = tempDir.resolve("source.pdf").toFile();
        Files.writeString(pdf.toPath(), "PDF content here");

        controller.uploadCv("TA099", pdf, tempDir);

        Path expected = tempDir.resolve("cv").resolve("TA099_source.pdf");
        assertTrue(Files.exists(expected), "copied CV file must exist in cv/ sub-directory");
        assertEquals("PDF content here", Files.readString(expected));
    }

    @Test
    void uploadCv_replacesExisting_doesNotDuplicate() throws IOException {
        File pdf = tempDir.resolve("cv.pdf").toFile();
        Files.writeString(pdf.toPath(), "version 1");
        controller.uploadCv("TA099", pdf, tempDir);

        Files.writeString(pdf.toPath(), "version 2");
        controller.uploadCv("TA099", pdf, tempDir);

        Path dest = tempDir.resolve("cv").resolve("TA099_cv.pdf");
        assertEquals("version 2", Files.readString(dest),
                "re-uploading the same filename must overwrite the old copy");
    }
}
