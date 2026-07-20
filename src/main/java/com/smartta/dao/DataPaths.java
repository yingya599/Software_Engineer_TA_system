package com.smartta.dao;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Centralized CSV storage paths and runtime configuration.
 *
 * <p>
 * On first access the class loads {@code config.properties} from the
 * current working directory (falling back to the {@code config.properties}
 * resource on the classpath, then to hard-coded defaults). Two keys are
 * recognised:
 * <ul>
 * <li>{@code data.dir} — root folder for every CSV file
 * (default {@code src/main/java/com/smartta/data}).</li>
 * <li>{@code workload.threshold.hours} — integer threshold used by the
 * workload dashboard (default {@code 15}).</li>
 * </ul>
 */
public final class DataPaths {

    private static final Logger LOG = Logger.getLogger(DataPaths.class.getName());

    /**
     * Hard-coded fallbacks if neither external file nor classpath resource is
     * found.
     */
    private static final String DEFAULT_DATA_DIR = "src/main/java/com/smartta/data";
    private static final int DEFAULT_THRESHOLD = 15;

    private static final String CONFIG_FILE = "config.properties";
    private static final String KEY_DATA_DIR = "data.dir";
    private static final String KEY_THRESHOLD = "workload.threshold.hours";

    private static final Path DATA_DIRECTORY;
    private static final int WORKLOAD_THRESHOLD;

    static {
        Properties props = loadProperties();
        DATA_DIRECTORY = resolveDataDirectory(props.getProperty(KEY_DATA_DIR, DEFAULT_DATA_DIR));
        WORKLOAD_THRESHOLD = parseInt(props.getProperty(KEY_THRESHOLD), DEFAULT_THRESHOLD);
    }

    private DataPaths() {
    }

    /**
     * Resolves {@code configured} to an absolute {@link Path}, trying in order:
     * <ol>
     * <li>Absolute path — used as-is.</li>
     * <li>Relative to the current working directory (IDE / mvn exec).</li>
     * <li>Relative to the project root inferred from the JAR / classes location
     * (handles running via {@code java -jar target/smartta.jar} from any
     * directory or double-clicking the JAR in Windows Explorer).</li>
     * </ol>
     */
    private static Path resolveDataDirectory(String configured) {
        Path p = Paths.get(configured);
        if (p.isAbsolute())
            return p;

        // 1. Relative to CWD (works when launched from the project root)
        Path fromCwd = p.toAbsolutePath().normalize();
        if (Files.isDirectory(fromCwd)) {
            LOG.log(Level.INFO, "Data directory resolved from CWD: {0}", fromCwd);
            return fromCwd;
        }

        // 2. Relative to the project root inferred from the code-source location.
        // When packaged: codeBase = .../target/smartta.jar
        // When in IDE: codeBase = .../target/classes/
        // In both cases, parent.parent = project root.
        try {
            URL src = DataPaths.class.getProtectionDomain().getCodeSource().getLocation();
            Path codeBase = Paths.get(src.toURI()).toAbsolutePath().normalize();
            Path projectRoot = codeBase.getParent().getParent();
            Path candidate = projectRoot.resolve(configured).normalize();
            if (Files.isDirectory(candidate)) {
                LOG.log(Level.INFO, "Data directory resolved via code-source: {0}", candidate);
                return candidate;
            }
        } catch (Exception e) {
            LOG.log(Level.WARNING, "Code-source resolution failed: {0}", e.getMessage());
        }

        // 3. Return the CWD-relative path anyway; DAOs will report a clear error
        // if a file is missing rather than silently reading from the wrong place.
        LOG.log(Level.WARNING, "Data directory not found; using: {0}", fromCwd);
        return fromCwd;
    }

    /**
     * @return the single root directory under which every CSV file lives.
     */
    public static Path dataDirectory() {
        return DATA_DIRECTORY;
    }

    /**
     * @return the maximum number of assigned hours a TA may carry before
     *         being flagged as overloaded.
     */
    public static int workloadThresholdHours() {
        return WORKLOAD_THRESHOLD;
    }

    private static Properties loadProperties() {
        Properties props = new Properties();
        Path external = Paths.get(CONFIG_FILE);
        if (Files.isRegularFile(external)) {
            try (InputStream in = Files.newInputStream(external)) {
                props.load(in);
                return props;
            } catch (IOException e) {
                LOG.log(Level.WARNING, "Failed to read external {0}: {1}",
                        new Object[] { CONFIG_FILE, e.getMessage() });
            }
        }
        try (InputStream in = DataPaths.class.getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (in != null) {
                props.load(in);
            }
        } catch (IOException e) {
            LOG.log(Level.WARNING, "Failed to read classpath {0}: {1}",
                    new Object[] { CONFIG_FILE, e.getMessage() });
        }
        return props;
    }

    private static int parseInt(String raw, int fallback) {
        if (raw == null)
            return fallback;
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException e) {
            LOG.log(Level.WARNING, "Invalid integer in config: {0}", raw);
            return fallback;
        }
    }

    public static String applicationsFile() {
        return DATA_DIRECTORY.resolve("applications.csv").toString();
    }

    public static String adminProfilesFile() {
        return DATA_DIRECTORY.resolve("admin_profiles.csv").toString();
    }

    public static String jobsFile() {
        return DATA_DIRECTORY.resolve("jobs.csv").toString();
    }

    public static String moProfilesFile() {
        return DATA_DIRECTORY.resolve("mo_profiles.csv").toString();
    }

    public static String taProfilesFile() {
        return DATA_DIRECTORY.resolve("ta_profiles.csv").toString();
    }

    public static String matchResultsFile() {
        return DATA_DIRECTORY.resolve("match_results.csv").toString();
    }

    /**
     * @return the directory used to store uploaded CV files
     *         ({@code <dataDirectory>/cv})
     */
    public static Path cvDirectory() {
        return DATA_DIRECTORY.resolve("cv");
    }
}
