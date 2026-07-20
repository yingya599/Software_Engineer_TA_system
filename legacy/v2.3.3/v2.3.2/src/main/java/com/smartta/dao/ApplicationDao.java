package com.smartta.dao;

import com.smartta.model.Application;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Application entities.
 */
public class ApplicationDao {
    private static final String FILE_PATH = DataPaths.APPLICATIONS;
    private CsvFileManager fileManager;

    /**
     * Constructs a new ApplicationDao.
     */
    public ApplicationDao() {
        this.fileManager = CsvFileManager.getInstance();
    }

    /**
     * Saves an Application to the CSV file.
     * @param application The Application to save
     * @throws IOException If an I/O error occurs
     */
    public void save(Application application) throws IOException {
        List<String> lines = fileManager.readFile(FILE_PATH);
        boolean updated = false;

        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            Application existingApplication = Application.fromCSV(line);
            if (existingApplication.getApplicationID().equals(application.getApplicationID())) {
                lines.set(i, application.toCSV());
                updated = true;
                break;
            }
        }

        if (!updated) {
            lines.add(application.toCSV());
        }

        fileManager.writeFile(FILE_PATH, lines);
    }

    /**
     * Gets an Application by application ID.
     * @param applicationID The application ID to search for
     * @return The Application with the given application ID, or null if not found
     * @throws IOException If an I/O error occurs
     */
    public Application getByApplicationID(String applicationID) throws IOException {
        List<String> lines = fileManager.readFile(FILE_PATH);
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
     * @return A list of all Applications
     * @throws IOException If an I/O error occurs
     */
    public List<Application> getAll() throws IOException {
        List<Application> applications = new ArrayList<>();
        List<String> lines = fileManager.readFile(FILE_PATH);
        for (String line : lines) {
            applications.add(Application.fromCSV(line));
        }
        return applications;
    }

    /**
     * Gets Applications for a specific job.
     * @param jobID The job ID to search for
     * @return A list of Applications for the given job
     * @throws IOException If an I/O error occurs
     */
    public List<Application> getApplicationsByJobID(String jobID) throws IOException {
        List<Application> applications = new ArrayList<>();
        List<String> lines = fileManager.readFile(FILE_PATH);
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
     * @param studentID The student ID to search for
     * @return A list of Applications for the given student
     * @throws IOException If an I/O error occurs
     */
    public List<Application> getApplicationsByStudentID(String studentID) throws IOException {
        List<Application> applications = new ArrayList<>();
        List<String> lines = fileManager.readFile(FILE_PATH);
        for (String line : lines) {
            Application application = Application.fromCSV(line);
            if (application.getStudentID().equals(studentID)) {
                applications.add(application);
            }
        }
        return applications;
    }

    /**
     * Deletes an Application by application ID.
     * @param applicationID The application ID to delete
     * @throws IOException If an I/O error occurs
     */
    public void delete(String applicationID) throws IOException {
        List<String> lines = fileManager.readFile(FILE_PATH);
        List<String> remaining = new ArrayList<>();
        for (String line : lines) {
            Application app = Application.fromCSV(line);
            if (!app.getApplicationID().equals(applicationID)) {
                remaining.add(line);
            }
        }
        fileManager.writeFile(FILE_PATH, remaining);
    }

    /**
     * Checks if a student has already applied for a specific job.
     * @param studentID The student ID
     * @param jobID The job ID
     * @return true if a duplicate application exists
     * @throws IOException If an I/O error occurs
     */
    public boolean hasDuplicateApplication(String studentID, String jobID) throws IOException {
        List<String> lines = fileManager.readFile(FILE_PATH);
        for (String line : lines) {
            Application app = Application.fromCSV(line);
            if (app.getStudentID().equals(studentID) && app.getJobID().equals(jobID)) {
                return true;
            }
        }
        return false;
    }
}