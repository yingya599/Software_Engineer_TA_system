package com.bupt.ta.model;

public class Job {
    private final String id;
    private final String moduleName;
    private final String duties;
    private final String requirements;
    private final String hours;
    private final String postedBy;
    private final String status;

    public Job(String id, String moduleName, String duties, String requirements, String hours, String postedBy, String status) {
        this.id = id;
        this.moduleName = moduleName;
        this.duties = duties;
        this.requirements = requirements;
        this.hours = hours;
        this.postedBy = postedBy;
        this.status = status;
    }

    public String getId() {
        return id;
    }

    public String getModuleName() {
        return moduleName;
    }

    public String getDuties() {
        return duties;
    }

    public String getRequirements() {
        return requirements;
    }

    public String getHours() {
        return hours;
    }

    public String getPostedBy() {
        return postedBy;
    }

    public String getStatus() {
        return status;
    }
}
