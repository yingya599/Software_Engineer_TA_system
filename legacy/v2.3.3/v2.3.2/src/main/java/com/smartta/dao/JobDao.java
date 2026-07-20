package com.smartta.dao;

import com.smartta.model.Job;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Job entities.
 */
public class JobDao {
    private static final String FILE_PATH = DataPaths.JOBS;
    private CsvFileManager fileManager;

    /**
     * Constructs a new JobDao.
     */
    public JobDao() {
        this.fileManager = CsvFileManager.getInstance();
    }

    /**
     * Saves a Job to the CSV file.
     * @param job The Job to save
     * @throws IOException If an I/O error occurs
     */
    public void save(Job job) throws IOException {
        List<String> lines = fileManager.readFile(FILE_PATH);
        boolean updated = false;

        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            Job existingJob = Job.fromCSV(line);
            if (existingJob.getJobID().equals(job.getJobID())) {
                lines.set(i, job.toCSV());
                updated = true;
                break;
            }
        }

        if (!updated) {
            lines.add(job.toCSV());
        }

        fileManager.writeFile(FILE_PATH, lines);
    }

    /**
     * Gets a Job by job ID.
     * @param jobID The job ID to search for
     * @return The Job with the given job ID, or null if not found
     * @throws IOException If an I/O error occurs
     */
    public Job getByJobID(String jobID) throws IOException {
        List<String> lines = fileManager.readFile(FILE_PATH);
        for (String line : lines) {
            Job job = Job.fromCSV(line);
            if (job.getJobID().equals(jobID)) {
                return job;
            }
        }
        return null;
    }

    /**
     * Gets all Jobs.
     * @return A list of all Jobs
     * @throws IOException If an I/O error occurs
     */
    public List<Job> getAll() throws IOException {
        List<Job> jobs = new ArrayList<>();
        List<String> lines = fileManager.readFile(FILE_PATH);
        for (String line : lines) {
            jobs.add(Job.fromCSV(line));
        }
        return jobs;
    }

    /**
     * Gets all open Jobs.
     * @return A list of all open Jobs
     * @throws IOException If an I/O error occurs
     */
    public List<Job> getOpenJobs() throws IOException {
        List<Job> openJobs = new ArrayList<>();
        List<String> lines = fileManager.readFile(FILE_PATH);
        for (String line : lines) {
            Job job = Job.fromCSV(line);
            if (job.getStatus().equals("Open")) {
                openJobs.add(job);
            }
        }
        return openJobs;
    }

    /**
     * Gets Jobs posted by a specific user.
     * @param postedBy The user who posted the jobs
     * @return A list of Jobs posted by the given user
     * @throws IOException If an I/O error occurs
     */
    public List<Job> getJobsByPoster(String postedBy) throws IOException {
        List<Job> jobs = new ArrayList<>();
        List<String> lines = fileManager.readFile(FILE_PATH);
        for (String line : lines) {
            Job job = Job.fromCSV(line);
            if (job.getPostedBy().equals(postedBy)) {
                jobs.add(job);
            }
        }
        return jobs;
    }

    /**
     * Deletes a Job by job ID.
     * @param jobID The job ID to delete
     * @throws IOException If an I/O error occurs
     */
    public void delete(String jobID) throws IOException {
        List<String> lines = fileManager.readFile(FILE_PATH);
        List<String> remaining = new ArrayList<>();
        for (String line : lines) {
            Job job = Job.fromCSV(line);
            if (!job.getJobID().equals(jobID)) {
                remaining.add(line);
            }
        }
        fileManager.writeFile(FILE_PATH, remaining);
    }
}