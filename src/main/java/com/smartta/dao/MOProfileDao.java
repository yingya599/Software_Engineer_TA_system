package com.smartta.dao;

import com.smartta.model.MOProfile;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for MOProfile entities.
 */
public class MOProfileDao {
    private final String filePath;
    private final CsvFileManager fileManager;

    public MOProfileDao() {
        this(DataPaths.moProfilesFile());
    }

    /** Secondary constructor for tests: inject a custom file path. */
    public MOProfileDao(String filePath) {
        this.filePath = filePath;
        this.fileManager = CsvFileManager.getInstance();
    }

    public void save(MOProfile profile) throws IOException {
        List<String> lines = fileManager.readFile(filePath);
        boolean updated = false;

        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            MOProfile existing = MOProfile.fromCSV(line);
            if (existing != null && existing.getMoID().equals(profile.getMoID())) {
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

    public MOProfile getByMoID(String moID) throws IOException {
        List<String> lines = fileManager.readFile(filePath);
        for (String line : lines) {
            MOProfile profile = MOProfile.fromCSV(line);
            if (profile != null && profile.getMoID().equals(moID)) {
                return profile;
            }
        }
        return null;
    }

    /**
     * Deletes a MOProfile by MO ID.
     *
     * @param moID The MO ID to delete
     * @return {@code true} if a profile was removed
     * @throws IOException If an I/O error occurs
     */
    public boolean delete(String moID) throws IOException {
        List<String> lines = fileManager.readFile(filePath);
        boolean removed = lines.removeIf(line -> {
            MOProfile p = MOProfile.fromCSV(line);
            return p != null && p.getMoID().equals(moID);
        });
        if (removed)
            fileManager.writeFile(filePath, lines);
        return removed;
    }

    /**
     * @return all MO profiles currently persisted (never {@code null}).
     */
    public List<MOProfile> getAll() throws IOException {
        List<MOProfile> profiles = new ArrayList<>();
        for (String line : fileManager.readFile(filePath)) {
            MOProfile profile = MOProfile.fromCSV(line);
            if (profile != null)
                profiles.add(profile);
        }
        return profiles;
    }
}
