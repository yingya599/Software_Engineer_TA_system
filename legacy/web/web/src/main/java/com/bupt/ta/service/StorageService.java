package com.bupt.ta.service;

import com.bupt.ta.model.Applicant;
import com.bupt.ta.model.ApplicationRecord;
import com.bupt.ta.model.Job;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

public class StorageService {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final Path dataDirectory;
    private final Path uploadsDirectory;
    private final Path applicantFile;
    private final Path jobFile;
    private final Path applicationFile;

    public StorageService(Path dataDirectory, Path uploadsDirectory) throws IOException {
        this.dataDirectory = dataDirectory;
        this.uploadsDirectory = uploadsDirectory;
        this.applicantFile = dataDirectory.resolve("applicants.csv");
        this.jobFile = dataDirectory.resolve("jobs.csv");
        this.applicationFile = dataDirectory.resolve("applications.csv");
        Files.createDirectories(dataDirectory);
        Files.createDirectories(uploadsDirectory);
        initFile(applicantFile, "id,name,studentId,contact,skills,cvFileName");
        initFile(jobFile, "id,moduleName,duties,requirements,hours,postedBy,status");
        initFile(applicationFile, "id,jobId,applicantId,status,matchScore,missingSkills,createdAt");
    }

    public Path getUploadsDirectory() {
        return uploadsDirectory;
    }

    public synchronized Applicant saveApplicant(String name, String studentId, String contact, String skills, String cvFileName) throws IOException {
        Applicant applicant = new Applicant(generateId(), name, studentId, contact, skills, cvFileName);
        appendLine(applicantFile, toCsv(applicant.getId(), applicant.getName(), applicant.getStudentId(), applicant.getContact(), applicant.getSkills(), applicant.getCvFileName()));
        return applicant;
    }

    public synchronized Job saveJob(String moduleName, String duties, String requirements, String hours, String postedBy) throws IOException {
        Job job = new Job(generateId(), moduleName, duties, requirements, hours, postedBy, "Open");
        appendLine(jobFile, toCsv(job.getId(), job.getModuleName(), job.getDuties(), job.getRequirements(), job.getHours(), job.getPostedBy(), job.getStatus()));
        return job;
    }

    public synchronized ApplicationRecord apply(String jobId, String applicantId) throws IOException {
        Applicant applicant = findApplicantById(applicantId);
        Job job = findJobById(jobId);
        if (applicant == null || job == null) {
            throw new IllegalArgumentException("Applicant or job does not exist.");
        }
        for (ApplicationRecord record : listApplications()) {
            if (record.getApplicantId().equals(applicantId) && record.getJobId().equals(jobId)) {
                throw new IllegalArgumentException("This applicant has already applied for the selected job.");
            }
        }
        MatchResult matchResult = calculateMatch(applicant.getSkills(), job.getRequirements());
        ApplicationRecord record = new ApplicationRecord(
                generateId(),
                jobId,
                applicantId,
                "Pending",
                String.valueOf(matchResult.score),
                matchResult.missingSkills,
                LocalDateTime.now().format(FORMATTER)
        );
        appendLine(applicationFile, toCsv(record.getId(), record.getJobId(), record.getApplicantId(), record.getStatus(), record.getMatchScore(), record.getMissingSkills(), record.getCreatedAt()));
        return record;
    }

    public synchronized void updateApplicationStatus(String applicationId, String status) throws IOException {
        List<ApplicationRecord> records = listApplications();
        List<String> lines = new ArrayList<>();
        lines.add("id,jobId,applicantId,status,matchScore,missingSkills,createdAt");
        for (ApplicationRecord record : records) {
            String finalStatus = record.getId().equals(applicationId) ? status : record.getStatus();
            lines.add(toCsv(record.getId(), record.getJobId(), record.getApplicantId(), finalStatus, record.getMatchScore(), record.getMissingSkills(), record.getCreatedAt()));
        }
        Files.write(applicationFile, lines, StandardCharsets.UTF_8);
    }

    public synchronized List<Applicant> listApplicants() throws IOException {
        List<Applicant> applicants = new ArrayList<>();
        for (List<String> row : readRows(applicantFile)) {
            applicants.add(new Applicant(row.get(0), row.get(1), row.get(2), row.get(3), row.get(4), row.get(5)));
        }
        return applicants;
    }

    public synchronized List<Job> listJobs() throws IOException {
        List<Job> jobs = new ArrayList<>();
        for (List<String> row : readRows(jobFile)) {
            jobs.add(new Job(row.get(0), row.get(1), row.get(2), row.get(3), row.get(4), row.get(5), row.get(6)));
        }
        Collections.reverse(jobs);
        return jobs;
    }

    public synchronized List<ApplicationRecord> listApplications() throws IOException {
        List<ApplicationRecord> applications = new ArrayList<>();
        for (List<String> row : readRows(applicationFile)) {
            applications.add(new ApplicationRecord(row.get(0), row.get(1), row.get(2), row.get(3), row.get(4), row.get(5), row.get(6)));
        }
        Collections.reverse(applications);
        return applications;
    }

    public synchronized Applicant findApplicantById(String applicantId) throws IOException {
        for (Applicant applicant : listApplicants()) {
            if (applicant.getId().equals(applicantId)) {
                return applicant;
            }
        }
        return null;
    }

    public synchronized Job findJobById(String jobId) throws IOException {
        for (Job job : listJobs()) {
            if (job.getId().equals(jobId)) {
                return job;
            }
        }
        return null;
    }

    public synchronized Map<String, Integer> getApplicantWorkload() throws IOException {
        Map<String, Integer> workload = new LinkedHashMap<>();
        for (Applicant applicant : listApplicants()) {
            workload.put(applicant.getId(), 0);
        }
        for (ApplicationRecord record : listApplications()) {
            if ("Shortlisted".equalsIgnoreCase(record.getStatus()) || "Accepted".equalsIgnoreCase(record.getStatus())) {
                workload.computeIfPresent(record.getApplicantId(), (key, value) -> value + 1);
            }
        }
        return workload;
    }

    public MatchResult previewMatch(String applicantId, String requirementText) throws IOException {
        Applicant applicant = findApplicantById(applicantId);
        if (applicant == null) {
            return new MatchResult(0, "Applicant not found");
        }
        return calculateMatch(applicant.getSkills(), requirementText);
    }

    private MatchResult calculateMatch(String skillText, String requirementText) {
        Set<String> applicantSkills = tokenize(skillText);
        Set<String> requiredSkills = tokenize(requirementText);
        if (requiredSkills.isEmpty()) {
            return new MatchResult(100, "None");
        }
        Set<String> matched = new LinkedHashSet<>(requiredSkills);
        matched.retainAll(applicantSkills);
        Set<String> missing = new LinkedHashSet<>(requiredSkills);
        missing.removeAll(applicantSkills);
        int score = (int) Math.round((matched.size() * 100.0) / requiredSkills.size());
        String missingSkills = missing.isEmpty() ? "None" : String.join(", ", missing);
        return new MatchResult(score, missingSkills);
    }

    private Set<String> tokenize(String text) {
        if (text == null || text.isBlank()) {
            return Collections.emptySet();
        }
        return Arrays.stream(text.toLowerCase(Locale.ENGLISH).split("[,;/\\s]+"))
                .map(String::trim)
                .filter(token -> !token.isBlank())
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    private void initFile(Path file, String header) throws IOException {
        if (!Files.exists(file)) {
            Files.write(file, Collections.singletonList(header), StandardCharsets.UTF_8);
        }
    }

    private void appendLine(Path file, String line) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8, StandardOpenOption.APPEND)) {
            writer.newLine();
            writer.write(line);
        }
    }

    private List<List<String>> readRows(Path file) throws IOException {
        List<List<String>> rows = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;
            boolean skipHeader = true;
            while ((line = reader.readLine()) != null) {
                if (skipHeader) {
                    skipHeader = false;
                    continue;
                }
                if (line.isBlank()) {
                    continue;
                }
                rows.add(parseCsv(line));
            }
        }
        return rows;
    }

    private String toCsv(String... values) {
        return Arrays.stream(values)
                .map(this::escapeCsv)
                .collect(Collectors.joining(","));
    }

    private String escapeCsv(String value) {
        String safe = value == null ? "" : value;
        return "\"" + safe.replace("\"", "\"\"") + "\"";
    }

    private List<String> parseCsv(String line) {
        List<String> values = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (ch == '"') {
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    current.append('"');
                    i++;
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (ch == ',' && !inQuotes) {
                values.add(current.toString());
                current.setLength(0);
            } else {
                current.append(ch);
            }
        }
        values.add(current.toString());
        return values;
    }

    private String generateId() {
        return UUID.randomUUID().toString().substring(0, 8);
    }

    public static class MatchResult {
        public final int score;
        public final String missingSkills;

        public MatchResult(int score, String missingSkills) {
            this.score = score;
            this.missingSkills = missingSkills;
        }
    }
}
