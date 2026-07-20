package com.smartta.dao;

import com.smartta.model.AdminProfile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for {@link AdminProfile} entities, backed by
 * {@code data/admin_profiles.csv}.
 */
public class AdminProfileDao {
    private final String filePath;
    private final CsvFileManager fileManager;

    public AdminProfileDao() {
        this(DataPaths.adminProfilesFile());
    }

    /** Secondary constructor for tests: inject a custom file path. */
    public AdminProfileDao(String filePath) {
        this.filePath = filePath;
        this.fileManager = CsvFileManager.getInstance();
    }

    /**
     * Inserts a new admin or updates the existing one identified by
     * {@code adminID}.
     */
    public void save(AdminProfile profile) throws IOException {
        List<String> lines = fileManager.readFile(filePath);
        boolean updated = false;
        for (int i = 0; i < lines.size(); i++) {
            AdminProfile existing = AdminProfile.fromCSV(lines.get(i));
            if (existing != null && existing.getAdminID().equals(profile.getAdminID())) {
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
     * @return the admin with the given ID, or {@code null} if not found.
     */
    public AdminProfile getByAdminID(String adminID) throws IOException {
        List<String> lines = fileManager.readFile(filePath);
        for (String line : lines) {
            AdminProfile profile = AdminProfile.fromCSV(line);
            if (profile != null && profile.getAdminID().equals(adminID)) {
                return profile;
            }
        }
        return null;
    }

    /**
     * @return all admin profiles currently persisted (never {@code null}).
     */
    public List<AdminProfile> getAll() throws IOException {
        List<AdminProfile> admins = new ArrayList<>();
        for (String line : fileManager.readFile(filePath)) {
            AdminProfile profile = AdminProfile.fromCSV(line);
            if (profile != null)
                admins.add(profile);
        }
        return admins;
    }
}
