package com.smartta.dao;

import java.io.File;

/**
 * Centralised CSV file path resolution.
 *
 * All DAOs route their reads and writes through this class so that the
 * application has a single source of truth for persisted data. Files live in
 * the {@code data/} directory next to the working directory; the directory is
 * created on first access.
 */
public final class DataPaths {
    public static final String DATA_DIR = "data";

    public static final String APPLICATIONS = path("applications.csv");
    public static final String JOBS = path("jobs.csv");
    public static final String MO_PROFILES = path("mo_profiles.csv");
    public static final String TA_PROFILES = path("ta_profiles.csv");

    private DataPaths() {
    }

    private static String path(String fileName) {
        File dir = new File(DATA_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return DATA_DIR + File.separator + fileName;
    }
}
