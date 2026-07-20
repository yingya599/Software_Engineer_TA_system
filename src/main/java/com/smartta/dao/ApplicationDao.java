package com.smartta.dao;

import com.smartta.model.Application;
import com.smartta.model.ApplicationStatus;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for {@link Application} entities.
 *
 * <p>
 * Persistence contract:
 * <ul>
 * <li>{@link #save(Application)} performs an insert-or-update keyed on
 * {@code applicationID}. On insert it rejects duplicate
 * {@code (studentID, jobID)} pairs via
 * {@link #isDuplicateApplication(String, String)}.</li>
 * <li>All status strings are written / read through
 * {@link ApplicationStatus}, so the CSV stays consistent.</li>
 * </ul>
 */
public class ApplicationDao {
    private final String filePath;
    private final CsvFileManager fileManager;

    /**
     * Constructs a new ApplicationDao backed by the canonical applications CSV.
     */
    public ApplicationDao() {
        this(DataPaths.applicationsFile());
    }

    /**
     * Secondary constructor for tests: allows injecting a custom file path so
     * tests can use a temporary file without touching production data.
     *
     * @param filePath absolute path to the CSV file to use
     */
    public ApplicationDao(String filePath) {
        this.filePath = filePath;
        this.fileManager = CsvFileManager.getInstance();
    }

    /**
     * Persists an application. If an existing record with the same
     * {@code applicationID} is found it is updated in-place. Otherwise the
     * application is inserted as a new record.
     *
     * <p>
     * <b>Duplicate guard</b>: a new application (no matching
     * {@code applicationID} already on file) is rejected if another record for
     * the same {@code (studentID, jobID)} pair already exists.
     *
     * @param application the application to save
     * @throws IOException           if the file cannot be read or written
     * @throws IllegalStateException if a duplicate {@code (studentID, jobID)}
     *                               pair is detected during an insert
     */
    public void save(Application application) throws IOException {
        List<String> lines = fileManager.readFile(filePath);
        boolean updated = false;

        for (int i = 0; i < lines.size(); i++) {
            Application existing = Application.fromCSV(lines.get(i));
            if (existing.getApplicationID().equals(application.getApplicationID())) {
                lines.set(i, application.toCSV());
                updated = true;
                break;
            }
        }

        if (!updated) {
            if (isDuplicateApplication(application.getStudentID(), application.getJobID())) {
                throw new IllegalStateException(
                        "Duplicate application: student " + application.getStudentID()
                                + " has already applied for job " + application.getJobID());
            }
            lines.add(application.toCSV());
        }

        fileManager.writeFile(filePath, lines);
    }

    /**
     * Returns {@code true} if a record with the given {@code (studentID, jobID)}
     * pair already exists in the file.
     *
     * @param studentID student identifier
     * @param jobID     job identifier
     * @return {@code true} if a duplicate is found
     * @throws IOException if the file cannot be read
     */
    public boolean isDuplicateApplication(String studentID, String jobID) throws IOException {
        for (String line : fileManager.readFile(filePath)) {
            Application a = Application.fromCSV(line);
            if (a.getStudentID().equals(studentID) && a.getJobID().equals(jobID)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Gets an Application by application ID.
     * 
     * @param applicationID The application ID to search for
     * @return The Application with the given application ID, or null if not found
     * @throws IOException If an I/O error occurs
     */
    public Application getByApplicationID(String applicationID) throws IOException {
        List<String> lines = fileManager.readFile(filePath);
        for (String line : lines) {
            Application application = Application.fromCSV(line);
            if (application.getApplicationID().equals(applicationID)) {
                return application;
            }
        }
        return null;
    }

    /**
     * Gets all Applications.
     * 
     * @return A list of all Applications
     * @throws IOException If an I/O error occurs
     */
    public List<Application> getAll() throws IOException {
        List<Application> applications = new ArrayList<>();
        List<String> lines = fileManager.readFile(filePath);
        for (String line : lines) {
            applications.add(Application.fromCSV(line));
        }
        return applications;
    }

    /**
     * Gets Applications for a specific job.
     * 
     * @param jobID The job ID to search for
     * @return A list of Applications for the given job
     * @throws IOException If an I/O error occurs
     */
    public List<Application> getApplicationsByJobID(String jobID) throws IOException {
        List<Application> applications = new ArrayList<>();
        List<String> lines = fileManager.readFile(filePath);
        for (String line : lines) {
            Application application = Application.fromCSV(line);
            if (application.getJobID().equals(jobID)) {
                applications.add(application);
            }
        }
        return applications;
    }

    /**
     * Gets Applications for a specific student.
     * 
     * @param studentID The student ID to search for
     * @return A list of Applications for the given student
     * @throws IOException If an I/O error occurs
     */
    public List<Application> getApplicationsByStudentID(String studentID) throws IOException {
        List<Application> applications = new ArrayList<>();
        List<String> lines = fileManager.readFile(filePath);
        for (String line : lines) {
            Application application = Application.fromCSV(line);
            if (application.getStudentID().equals(studentID)) {
                applications.add(application);
            }
        }
        return applications;
    }
}
