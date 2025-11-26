package com.example.pfe.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class Job {
    @SerializedName("_id")
    private String id;

    @SerializedName("title")
    private String title;

    @SerializedName("description")
    private String description;

    @SerializedName("companyId")
    private String companyId;

    @SerializedName("company")
    private Company company;

    @SerializedName("domain")
    private String domain; // "informatique", "marketing", "finance", "genie"

    @SerializedName("location")
    private String location;

    @SerializedName("duration")
    private Integer duration; // in months

    @SerializedName("skills")
    private List<String> skills;

    @SerializedName("requirements")
    private String requirements;

    @SerializedName("status")
    private String status; // "active", "closed", "pending"

    @SerializedName("createdAt")
    private String createdAt;

    @SerializedName("updatedAt")
    private String updatedAt;

    @SerializedName("applicationsCount")
    private Integer applicationsCount;

    // Local fields (not from API)
    private boolean saved = false;

    // Constructors
    public Job() {
    }

    public Job(String title, String description, String companyId, String domain) {
        this.title = title;
        this.description = description;
        this.companyId = companyId;
        this.domain = domain;
        this.status = "active";
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCompanyId() {
        return companyId;
    }

    public void setCompanyId(String companyId) {
        this.companyId = companyId;
    }

    public Company getCompany() {
        return company;
    }

    public void setCompany(Company company) {
        this.company = company;
    }

    public String getDomain() {
        return domain;
    }

    public void setDomain(String domain) {
        this.domain = domain;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public Integer getDuration() {
        return duration;
    }

    public void setDuration(Integer duration) {
        this.duration = duration;
    }

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<String> skills) {
        this.skills = skills;
    }

    public String getRequirements() {
        return requirements;
    }

    public void setRequirements(String requirements) {
        this.requirements = requirements;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Integer getApplicationsCount() {
        return applicationsCount;
    }

    public void setApplicationsCount(Integer applicationsCount) {
        this.applicationsCount = applicationsCount;
    }

    // Helper methods
    public String getCategory() {
        return domain != null ? domain : "Général";
    }

    public boolean isNew() {
        if (createdAt == null)
            return false;
        try {
            // Simple check: if createdAt is recent (this is a simplified version)
            // In a real app, you'd parse the date and compare with current date
            return true; // For now, mark all as new
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isSaved() {
        return saved;
    }

    public void setSaved(boolean saved) {
        this.saved = saved;
    }
}
