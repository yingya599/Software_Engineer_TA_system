package com.smartta.dao;

import com.smartta.model.MOProfile;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for MOProfile entities.
 */
public class MOProfileDao {
    private static final String FILE_PATH = DataPaths.MO_PROFILES;
    private CsvFileManager fileManager;

    public MOProfileDao() {
        this.fileManager = CsvFileManager.getInstance();
    }

    public void save(MOProfile profile) throws IOException {
        List<String> lines = fileManager.readFile(FILE_PATH);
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

        fileManager.writeFile(FILE_PATH, lines);
    }

    public MOProfile getByMoID(String moID) throws IOException {
        List<String> lines = fileManager.readFile(FILE_PATH);
        for (String line : lines) {
            MOProfile profile = MOProfile.fromCSV(line);
            if (profile != null && profile.getMoID().equals(moID)) {
                return profile;
            }
        }
        return null;
    }
}
