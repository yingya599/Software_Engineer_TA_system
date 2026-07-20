package com.smartta.dao;

import com.smartta.model.TAProfile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for TAProfile entities.
 */
public class TAProfileDao {
    private final String filePath;
    private final CsvFileManager fileManager;

    /** Constructs a new TAProfileDao backed by the canonical TA profiles CSV. */
    public TAProfileDao() {
        this(DataPaths.taProfilesFile());
    }

    /** Secondary constructor for tests: inject a custom file path. */
    public TAProfileDao(String filePath) {
        this.filePath = filePath;
        this.fileManager = CsvFileManager.getInstance();
    }

    /**
     * Saves a TAProfile to the CSV file.
     * 
     * @param profile The TAProfile to save
     * @throws IOException If an I/O error occurs
     */
    public void save(TAProfile profile) throws IOException {
        List<String> lines = fileManager.readFile(filePath);
        boolean updated = false;

        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            TAProfile existingProfile = TAProfile.fromCSV(line);
            if (existingProfile.getStudentID().equals(profile.getStudentID())) {
                lines.set(i, profile.toCSV());
                updated = true;
                break;
            }
        }

        if (!updated) {
            lines.add(profile.toCSV());
        }

        fileManager.writeFile(filePath, lines);
    }

    /**
     * Gets a TAProfile by student ID.
     * 
     * @param studentID The student ID to search for
     * @return The TAProfile with the given student ID, or null if not found
     * @throws IOException If an I/O error occurs
     */
    public TAProfile getByStudentID(String studentID) throws IOException {
        List<String> lines = fileManager.readFile(filePath);
        for (String line : lines) {
            TAProfile profile = TAProfile.fromCSV(line);
            if (profile.getStudentID().equals(studentID)) {
                return profile;
            }
        }
        return null;
    }

    /**
     * Deletes a TAProfile by student ID.
     *
     * @param studentID The student ID to delete
     * @return {@code true} if a profile was removed
     * @throws IOException If an I/O error occurs
     */
    public boolean delete(String studentID) throws IOException {
        List<String> lines = fileManager.readFile(filePath);
        boolean removed = lines.removeIf(line -> TAProfile.fromCSV(line).getStudentID().equals(studentID));
        if (removed)
            fileManager.writeFile(filePath, lines);
        return removed;
    }

    /**
     * Gets all TAProfiles.
     * 
     * @return A list of all TAProfiles
     * @throws IOException If an I/O error occurs
     */
    public List<TAProfile> getAll() throws IOException {
        List<TAProfile> profiles = new ArrayList<>();
        List<String> lines = fileManager.readFile(filePath);
        for (String line : lines) {
            profiles.add(TAProfile.fromCSV(line));
        }
        return profiles;
    }
}
