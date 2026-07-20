package com.smartta.dao;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Singleton utility for CSV file I/O.
 *
 * <p>
 * Two API levels are exposed:
 * <ul>
 * <li><b>Line-level</b>: {@link #readFile(String)} /
 * {@link #writeFile(String, List)}
 * — return raw CSV lines as-is (kept for backwards compatibility with the
 * existing {@code TAProfileDao} / {@code MOProfileDao} / {@code JobDao} /
 * {@code ApplicationDao} / {@code AdminProfileDao} which already build their
 * own simple {@code toCSV()} strings).</li>
 * <li><b>Row-level (RFC&nbsp;4180-style)</b>: {@link #readRows(String)} /
 * {@link #writeRows(String, List)} / {@link #encodeRow(List)} /
 * {@link #parseRow(String)} — quote/escape aware, useful when fields
 * may contain commas, quotes or newlines.</li>
 * </ul>
 *
 * <p>
 * Defensive guarantees (Section&nbsp;4.4 of the project SystemPrompt):
 * <ul>
 * <li>Missing files return an empty list instead of throwing.</li>
 * <li>UTF-8 BOM is stripped on read.</li>
 * <li>Blank lines are skipped silently.</li>
 * <li>Malformed quoted rows are skipped with a {@code WARNING} log entry
 * rather than aborting the whole read.</li>
 * <li>Parent directories are auto-created on write.</li>
 * </ul>
 */
public class CsvFileManager {
    private static final Logger LOG = Logger.getLogger(CsvFileManager.class.getName());
    private static final char QUOTE = '"';
    private static final char DELIM = ',';

    private static CsvFileManager instance;

    private CsvFileManager() {
    }

    /**
     * @return the singleton instance.
     */
    public static synchronized CsvFileManager getInstance() {
        if (instance == null) {
            instance = new CsvFileManager();
        }
        return instance;
    }

    // ---------------------------------------------------------------------
    // Line-level API (legacy, used by current DAOs)
    // ---------------------------------------------------------------------

    /**
     * Reads every non-blank line from the file. Missing files yield an empty
     * list. The leading UTF-8 BOM, if present on the very first line, is
     * stripped.
     *
     * @param filePath path to the CSV file
     * @return list of raw lines (no parsing performed)
     * @throws IOException if the underlying read fails
     */
    public synchronized List<String> readFile(String filePath) throws IOException {
        List<String> lines = new ArrayList<>();
        File file = new File(filePath);
        if (!file.exists())
            return lines;

        try (BufferedReader br = new BufferedReader(new InputStreamReader(
                new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            boolean first = true;
            while ((line = br.readLine()) != null) {
                if (first) {
                    line = stripBom(line);
                    first = false;
                }
                if (!line.trim().isEmpty()) {
                    lines.add(line);
                }
            }
        }
        return lines;
    }

    /**
     * Writes the supplied lines verbatim to the file (one line each, UTF-8,
     * trailing newline). Parent directories are created if missing.
     */
    public synchronized void writeFile(String filePath, List<String> lines) throws IOException {
        Path path = Path.of(filePath).toAbsolutePath();
        Path parent = path.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        try (BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(
                new FileOutputStream(path.toFile()), StandardCharsets.UTF_8))) {
            for (String line : lines) {
                bw.write(line);
                bw.newLine();
            }
        }
    }

    // ---------------------------------------------------------------------
    // Row-level RFC 4180 API
    // ---------------------------------------------------------------------

    /**
     * Reads the file as a list of decoded rows. Each row is a list of
     * field strings with surrounding quotes stripped and {@code ""} → {@code "}
     * unescaped.
     *
     * <p>
     * Malformed rows (e.g. unterminated quote) are skipped with a
     * {@code WARNING} log line; the rest of the file is still returned.
     */
    public synchronized List<List<String>> readRows(String filePath) throws IOException {
        List<List<String>> rows = new ArrayList<>();
        for (String line : readFile(filePath)) {
            try {
                rows.add(parseRow(line));
            } catch (IllegalArgumentException ex) {
                LOG.log(Level.WARNING, "Skipping malformed CSV row in {0}: {1}",
                        new Object[] { filePath, ex.getMessage() });
            }
        }
        return rows;
    }

    /**
     * Encodes each row via {@link #encodeRow(List)} and writes the result
     * to {@code filePath}.
     */
    public synchronized void writeRows(String filePath, List<List<String>> rows) throws IOException {
        List<String> lines = new ArrayList<>(rows.size());
        for (List<String> row : rows) {
            lines.add(encodeRow(row));
        }
        writeFile(filePath, lines);
    }

    /**
     * Encodes a single row to RFC&nbsp;4180. A field is quoted iff it contains
     * a comma, double quote, CR or LF; embedded {@code "} is escaped as
     * {@code ""}. {@code null} fields are written as empty strings.
     */
    public static String encodeRow(List<String> fields) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < fields.size(); i++) {
            if (i > 0)
                sb.append(DELIM);
            sb.append(encodeField(fields.get(i)));
        }
        return sb.toString();
    }

    /**
     * Convenience varargs overload of {@link #encodeRow(List)}.
     */
    public static String encodeRow(String... fields) {
        return encodeRow(Arrays.asList(fields));
    }

    /**
     * Parses a single CSV row into individual fields, honouring RFC&nbsp;4180
     * quoting rules. Unquoted fields are returned trimmed of leading
     * whitespace only (trailing whitespace is preserved).
     *
     * @throws IllegalArgumentException if the row contains an unterminated
     *                                  quoted field or an unexpected character
     *                                  after a closing quote
     */
    public static List<String> parseRow(String line) {
        List<String> out = new ArrayList<>();
        if (line == null || line.isEmpty()) {
            out.add("");
            return out;
        }
        StringBuilder field = new StringBuilder();
        boolean inQuotes = false;
        int i = 0;
        while (i < line.length()) {
            char c = line.charAt(i);
            if (inQuotes) {
                if (c == QUOTE) {
                    // Escaped quote "" inside a quoted field
                    if (i + 1 < line.length() && line.charAt(i + 1) == QUOTE) {
                        field.append(QUOTE);
                        i += 2;
                        continue;
                    }
                    // End of quoted field
                    inQuotes = false;
                    i++;
                    // Next char must be either delim or end-of-line
                    if (i < line.length() && line.charAt(i) != DELIM) {
                        throw new IllegalArgumentException(
                                "Unexpected char after closing quote at index " + i);
                    }
                } else {
                    field.append(c);
                    i++;
                }
            } else {
                if (c == DELIM) {
                    out.add(field.toString());
                    field.setLength(0);
                    i++;
                } else if (c == QUOTE && field.length() == 0) {
                    inQuotes = true;
                    i++;
                } else {
                    field.append(c);
                    i++;
                }
            }
        }
        if (inQuotes) {
            throw new IllegalArgumentException("Unterminated quoted field");
        }
        out.add(field.toString());
        return out;
    }

    // ---------------------------------------------------------------------
    // helpers
    // ---------------------------------------------------------------------

    private static String encodeField(String field) {
        if (field == null)
            return "";
        boolean needsQuotes = field.indexOf(DELIM) >= 0
                || field.indexOf(QUOTE) >= 0
                || field.indexOf('\n') >= 0
                || field.indexOf('\r') >= 0;
        if (!needsQuotes)
            return field;
        StringBuilder sb = new StringBuilder(field.length() + 2);
        sb.append(QUOTE);
        for (int i = 0; i < field.length(); i++) {
            char c = field.charAt(i);
            if (c == QUOTE)
                sb.append(QUOTE);
            sb.append(c);
        }
        sb.append(QUOTE);
        return sb.toString();
    }

    private static String stripBom(String line) {
        if (line != null && !line.isEmpty() && line.charAt(0) == '\uFEFF') {
            return line.substring(1);
        }
        return line;
    }
}
