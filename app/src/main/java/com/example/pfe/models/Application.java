package com.example.pfe.models;

import com.google.gson.annotations.SerializedName;

public class Application {
    @SerializedName("_id")
    private String id;
    
    @SerializedName("studentId")
    private String studentId;
    
    @SerializedName("jobId")
    private String jobId;
    
    @SerializedName("job")
    private Job job;
    
    @SerializedName("status")
    private String status; // "pending", "accepted", "rejected"
    
    @SerializedName("coverLetter")
    private String coverLetter;
    
    @SerializedName("cv")
    private String cv;
    
    @SerializedName("appliedAt")
    private String appliedAt;
    
    @SerializedName("responseAt")
    private String responseAt;

    // Constructors
    public Application() {}

    public Application(String studentId, String jobId) {
        this.studentId = studentId;
        this.jobId = jobId;
        this.status = "pending";
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getJobId() {
        return jobId;
    }

    public void setJobId(String jobId) {
        this.jobId = jobId;
    }

    public Job getJob() {
        return job;
    }

    public void setJob(Job job) {
        this.job = job;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCoverLetter() {
        return coverLetter;
    }

    public void setCoverLetter(String coverLetter) {
        this.coverLetter = coverLetter;
    }

    public String getCv() {
        return cv;
    }

    public void setCv(String cv) {
        this.cv = cv;
    }

    public String getAppliedAt() {
        return appliedAt;
    }

    public void setAppliedAt(String appliedAt) {
        this.appliedAt = appliedAt;
    }

    public String getResponseAt() {
        return responseAt;
    }

    public void setResponseAt(String responseAt) {
        this.responseAt = responseAt;
    }
}

