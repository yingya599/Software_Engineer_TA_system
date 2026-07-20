package com.smartta.dao;

import com.smartta.model.MatchResult;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class MatchResultDao {
    private static final List<String> HEADER = Arrays.asList(
            "student_id", "job_id", "module_name", "estimated_hours", "score",
            "level", "strengths", "concerns", "summary");

    private final String filePath;
    private final CsvFileManager fileManager;

    public MatchResultDao() {
        this(DataPaths.matchResultsFile());
    }

    public MatchResultDao(String filePath) {
        this.filePath = filePath;
        this.fileManager = CsvFileManager.getInstance();
    }

    public List<MatchResult> getByStudentID(String studentID) throws IOException {
        List<MatchResult> results = new ArrayList<>();
        for (List<String> row : fileManager.readRows(filePath)) {
            if (row.size() < 9)
                continue;
            if (isHeaderRow(row))
                continue;
            if (!studentID.equals(row.get(0)))
                continue;
            results.add(fromRow(row));
        }
        results.sort((a, b) -> Integer.compare(b.getScore(), a.getScore()));
        return results;
    }

    public void saveForStudent(String studentID, List<MatchResult> results) throws IOException {
        List<List<String>> keptRows = new ArrayList<>();
        keptRows.add(HEADER);
        for (List<String> row : fileManager.readRows(filePath)) {
            if (row.isEmpty())
                continue;
            if (isHeaderRow(row))
                continue;
            if (!studentID.equals(row.get(0))) {
                keptRows.add(row);
            }
        }
        for (MatchResult result : results) {
            keptRows.add(toRow(studentID, result));
        }
        fileManager.writeRows(filePath, keptRows);
    }

    private List<String> toRow(String studentID, MatchResult result) {
        return Arrays.asList(
                studentID,
                safe(result.getJobId()),
                safe(result.getModuleName()),
                String.valueOf(result.getEstimatedHours()),
                String.valueOf(result.getScore()),
                safe(result.getLevel()),
                String.join(" | ", nullSafeList(result.getStrengths())),
                String.join(" | ", nullSafeList(result.getConcerns())),
                safe(result.getSummary()));
    }

    private MatchResult fromRow(List<String> row) {
        MatchResult result = new MatchResult();
        result.setStudentId(row.get(0));
        result.setJobId(row.get(1));
        result.setModuleName(row.get(2));
        result.setEstimatedHours(parseInt(row.get(3)));
        result.setScore(parseInt(row.get(4)));
        result.setLevel(row.get(5));
        result.setStrengths(splitList(row.get(6)));
        result.setConcerns(splitList(row.get(7)));
        result.setSummary(row.get(8));
        return result;
    }

    private int parseInt(String value) {
        try {
            return Integer.parseInt(value == null ? "0" : value.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private List<String> splitList(String value) {
        if (value == null || value.trim().isEmpty())
            return new ArrayList<>();
        String[] parts = value.split("\\s*\\|\\s*");
        return new ArrayList<>(Arrays.asList(parts));
    }

    private List<String> nullSafeList(List<String> values) {
        return values == null ? Collections.emptyList() : values;
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }

    private boolean isHeaderRow(List<String> row) {
        return row.size() >= HEADER.size() && "student_id".equalsIgnoreCase(row.get(0));
    }
}
