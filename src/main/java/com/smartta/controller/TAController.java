package com.smartta.controller;

import com.smartta.dao.ApplicationDao;
import com.smartta.dao.DataPaths;
import com.smartta.dao.JobDao;
import com.smartta.dao.MatchResultDao;
import com.smartta.dao.MOProfileDao;
import com.smartta.dao.TAProfileDao;
import com.smartta.model.Application;
import com.smartta.model.ApplicationStatus;
import com.smartta.model.Job;
import com.smartta.model.MatchResult;
import com.smartta.model.MOProfile;
import com.smartta.model.TAProfile;
import com.smartta.service.LLMService;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.ArrayList;
import java.util.List;

/**
 * Controller for Teaching Assistant (TA) operations.
 *
 * <p>
 * Responsibilities:
 * <ul>
 * <li>Profile creation and update (with input validation).</li>
 * <li>CV file upload: extension check, copy to data directory, return relative
 * path.</li>
 * <li>Job browsing and application submission (with duplicate guard via the
 * DAO).</li>
 * <li>Application history retrieval for the logged-in TA.</li>
 * </ul>
 *
 * <p>
 * All validation methods return {@code null} on success or a human-readable
 * error string on failure, so the view can display them directly without
 * catching exceptions for expected user errors.
 */
public class TAController {

    private final TAProfileDao taProfileDao;
    private final JobDao jobDao;
    private final ApplicationDao applicationDao;
    private final MatchResultDao matchResultDao;

    /**
     * Production constructor — uses canonical CSV files via {@link DataPaths}.
     */
    public TAController() {
        this.taProfileDao = new TAProfileDao();
        this.jobDao = new JobDao();
        this.applicationDao = new ApplicationDao();
        this.matchResultDao = new MatchResultDao();
    }

    /**
     * Dependency-injection constructor for unit tests.
     *
     * @param taProfileDao   DAO for TA profiles
     * @param jobDao         DAO for jobs
     * @param applicationDao DAO for applications
     */
    public TAController(TAProfileDao taProfileDao, JobDao jobDao, ApplicationDao applicationDao) {
        this(taProfileDao, jobDao, applicationDao, new MatchResultDao());
    }

    public TAController(TAProfileDao taProfileDao, JobDao jobDao, ApplicationDao applicationDao,
            MatchResultDao matchResultDao) {
        this.taProfileDao = taProfileDao;
        this.jobDao = jobDao;
        this.applicationDao = applicationDao;
        this.matchResultDao = matchResultDao;
    }

    /**
     * Validates the user-supplied profile fields before saving.
     *
     * @param name            display name entered by the TA
     * @param skills          skills string entered by the TA
     * @param availabilityStr raw text from the availability input field
     * @return {@code null} if all inputs are valid, or a human-readable error
     *         message suitable for display in a dialog
     */
    public String validateProfileInput(String name, String skills, String availabilityStr) {
        if (name == null || name.trim().isEmpty())
            return "Name must not be empty.";
        if (skills == null || skills.trim().isEmpty())
            return "Skills must not be empty.";
        if (availabilityStr == null || availabilityStr.trim().isEmpty())
            return "Availability must not be empty.";
        int avail;
        try {
            avail = Integer.parseInt(availabilityStr.trim());
        } catch (NumberFormatException e) {
            return "Availability must be a whole number.";
        }
        if (avail < 0 || avail > 40)
            return "Availability must be between 0 and 40 hours/week.";
        return null;
    }

    /**
     * Creates or updates a TA profile with all fields.
     *
     * <p>
     * The existing password is preserved when updating an existing record.
     *
     * @param studentID        student identifier
     * @param name             display name
     * @param skills           semicolon-separated skill tokens
     * @param cvFilePath       relative CV path (empty string if none)
     * @param availability     available hours per week (0–40)
     * @param preferredModules semicolon-separated preferred module names
     * @throws IOException if the CSV file cannot be read or written
     */
    public void createOrUpdateProfile(String studentID, String name, String skills,
            String cvFilePath, int availability, String preferredModules)
            throws IOException {
        TAProfile existing = taProfileDao.getByStudentID(studentID);
        String password = (existing != null) ? existing.getPassword() : "";
        TAProfile profile = new TAProfile(studentID, name, password, skills, cvFilePath,
                availability, preferredModules);
        taProfileDao.save(profile);
    }

    /**
     * Legacy overload retained for backward compatibility.
     * Preserves existing {@code availability} and {@code preferredModules} values.
     *
     * @param studentID  student identifier
     * @param name       display name
     * @param skills     semicolon-separated skill tokens
     * @param cvFilePath relative CV path (empty string if none)
     * @throws IOException if the CSV file cannot be read or written
     */
    public void createOrUpdateProfile(String studentID, String name, String skills, String cvFilePath)
            throws IOException {
        TAProfile existing = taProfileDao.getByStudentID(studentID);
        int availability = (existing != null) ? existing.getAvailability() : 0;
        String preferredModules = (existing != null) ? existing.getPreferredModules() : "";
        createOrUpdateProfile(studentID, name, skills, cvFilePath, availability, preferredModules);
    }

    /**
     * Validates, copies and registers a CV file for the given TA.
     *
     * <p>
     * The file is copied to
     * {@code <dataDirectory>/cv/<studentID>_<originalFilename>} and the
     * returned string is the path relative to the data directory, e.g.
     * {@code cv/TA001_resume.pdf}.
     *
     * @param studentID  the TA's student ID (used as filename prefix)
     * @param sourceFile the file chosen by the user via
     *                   {@link javax.swing.JFileChooser}
     * @return relative path string to store in {@link TAProfile#getCvFilePath()}
     * @throws IllegalArgumentException if the file extension is not
     *                                  {@code .pdf} or {@code .txt}
     * @throws IOException              if the file cannot be copied
     */
    public String uploadCv(String studentID, File sourceFile) throws IOException {
        return uploadCv(studentID, sourceFile, DataPaths.dataDirectory());
    }

    /**
     * Package-private overload used by unit tests to redirect the target
     * directory without touching the real data folder.
     *
     * @param studentID     the TA's student ID
     * @param sourceFile    the file to upload
     * @param targetDataDir root data directory under which the {@code cv/}
     *                      sub-folder will be created
     * @return relative path {@code cv/<studentID>_<filename>}
     * @throws IllegalArgumentException if the extension is invalid
     * @throws IOException              if copying fails
     */
    String uploadCv(String studentID, File sourceFile, Path targetDataDir) throws IOException {
        String fname = sourceFile.getName().toLowerCase();
        if (!fname.endsWith(".pdf") && !fname.endsWith(".txt")) {
            throw new IllegalArgumentException(
                    "CV must be a .pdf or .txt file (got: " + sourceFile.getName() + ").");
        }
        Path cvDir = targetDataDir.resolve("cv");
        Files.createDirectories(cvDir);
        String destName = studentID + "_" + sourceFile.getName();
        Files.copy(sourceFile.toPath(), cvDir.resolve(destName), StandardCopyOption.REPLACE_EXISTING);
        return "cv/" + destName;
    }

    /**
     * Gets a TA profile by student ID.
     * 
     * @param studentID The student's ID
     * @return The TA profile
     * @throws IOException If an I/O error occurs
     */
    public TAProfile getProfile(String studentID) throws IOException {
        return taProfileDao.getByStudentID(studentID);
    }

    /**
     * Gets all open jobs.
     * 
     * @return A list of open jobs
     * @throws IOException If an I/O error occurs
     */
    public List<Job> getOpenJobs() throws IOException {
        return jobDao.getOpenJobs();
    }

    /**
     * Applies for a job.
     * 
     * @param studentID The student's ID
     * @param jobID     The job's ID
     * @throws IOException If an I/O error occurs
     */
    public void applyForJob(String studentID, String jobID) throws IOException {
        Job job = jobDao.getByJobID(jobID);
        if (job == null)
            throw new IOException("Job not found: " + jobID);
        if ("Closed".equalsIgnoreCase(job.getStatus()))
            throw new IOException("Cannot apply: job \"" + job.getModuleName() + "\" is already Closed.");
        String moduleName = job.getModuleName();

        String applicationID = "APP" + System.currentTimeMillis();
        String submissionTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
        Application application = new Application(applicationID, studentID, jobID, moduleName,
                ApplicationStatus.PENDING, submissionTime);
        applicationDao.save(application);
    }

    /**
     * Gets applications for a specific student.
     * 
     * @param studentID The student's ID
     * @return A list of applications
     * @throws IOException If an I/O error occurs
     */
    public List<Application> getStudentApplications(String studentID) throws IOException {
        return applicationDao.getApplicationsByStudentID(studentID);
    }

    public List<MatchResult> getSavedJobMatches(String studentID) throws IOException {
        return matchResultDao.getByStudentID(studentID);
    }

    /**
     * Resolves a MO ID to the MO's display name.
     * Falls back to the raw ID if the profile cannot be found.
     *
     * @param moId the MO identifier stored in a {@link Job}
     * @return the MO's display name, or {@code moId} on failure
     */
    public String getMoName(String moId) {
        try {
            MOProfile mo = new MOProfileDao().getByMoID(moId);
            return (mo != null) ? mo.getName() : moId;
        } catch (IOException e) {
            return moId;
        }
    }

    // ── LLM integration ───────────────────────────────────────────────────

    public boolean isLLMConfigured() {
        return LLMService.isConfigured();
    }

    public void saveLLMApiKey(String key) throws IOException {
        LLMService.saveKey(key);
    }

    /**
     * Calls the LLM to score this TA against every currently open job.
     * Results are sorted by score descending.
     *
     * @param studentID the TA's student ID
     * @return list of match results, one per open job
     * @throws IOException          if the profile cannot be read or API key is
     *                              missing
     * @throws InterruptedException if interrupted during the HTTP call
     */
    public List<MatchResult> evaluateAllJobMatches(String studentID)
            throws IOException, InterruptedException {
        TAProfile ta = taProfileDao.getByStudentID(studentID);
        if (ta == null)
            throw new IOException("TA profile not found. Please save your profile first.");

        String apiKey = LLMService.loadKey();
        LLMService llm = new LLMService(apiKey);

        List<Job> openJobs = jobDao.getOpenJobs();
        List<MatchResult> results = new ArrayList<>();
        for (Job job : openJobs) {
            MatchResult mr = llm.evaluateTAJobMatch(ta, job);
            results.add(mr);
        }
        results.sort((a, b) -> b.getScore() - a.getScore());
        matchResultDao.saveForStudent(studentID, results);
        return results;
    }

    // ── CV template helpers ────────────────────────────────────────────────────

    private static final String[] REQUIRED_SECTIONS = {
            "[PERSONAL INFO]", "[EDUCATION]", "[SKILLS]",
            "[RELEVANT MODULES]", "[TA EXPERIENCE]", "[AVAILABILITY]"
    };

    /**
     * Validates that a {@code .txt} CV file conforms to the SmartTA template.
     * Non-{@code .txt} files pass unconditionally.
     *
     * @param cvFile the file to validate
     * @return {@code null} if valid, or a human-readable error message
     * @throws IOException if the file cannot be read
     */
    public String validateCvTemplate(File cvFile) throws IOException {
        if (!cvFile.getName().toLowerCase().endsWith(".txt"))
            return null;
        String content = new String(Files.readAllBytes(cvFile.toPath()),
                java.nio.charset.StandardCharsets.UTF_8);
        List<String> errors = new ArrayList<>();
        for (String section : REQUIRED_SECTIONS) {
            if (!content.contains(section))
                errors.add("missing section " + section);
        }
        if (!errors.isEmpty()) {
            return "CV does not match the SmartTA template:\n  " + String.join("\n  ", errors);
        }
        if (extractCvField(content, "Student ID:").isEmpty())
            errors.add("Student ID");
        if (extractCvField(content, "Name:").isEmpty())
            errors.add("Name");
        if (extractCvField(content, "Email:").isEmpty())
            errors.add("Email");
        String hrs = extractCvField(content, "Hours per week:");
        if (hrs.isEmpty()) {
            errors.add("Hours per week");
        } else {
            try {
                Integer.parseInt(hrs);
            } catch (NumberFormatException e) {
                errors.add("Hours per week must be a number (got: \"" + hrs + "\")");
            }
        }
        if (!errors.isEmpty()) {
            return "CV is missing required field(s):\n  " + String.join("\n  ", errors);
        }
        return null;
    }

    private static String extractCvField(String content, String label) {
        int idx = content.indexOf(label);
        if (idx < 0)
            return "";
        String rest = content.substring(idx + label.length());
        int end = rest.indexOf('\n');
        return (end < 0 ? rest : rest.substring(0, end)).trim();
    }

    /**
     * Copies the bundled SmartTA CV template to the given destination file.
     *
     * @param dest the target file (created or overwritten)
     * @throws IOException if the resource is missing or copying fails
     */
    public void saveCvTemplateToFile(File dest) throws IOException {
        try (java.io.InputStream in = TAController.class.getResourceAsStream("/cv_template.txt")) {
            if (in == null)
                throw new IOException("CV template resource not found in JAR.");
            Files.copy(in, dest.toPath(), StandardCopyOption.REPLACE_EXISTING);
        }
    }
}