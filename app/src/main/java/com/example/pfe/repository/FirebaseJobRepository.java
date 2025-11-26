package com.example.pfe.repository;

import android.util.Log;

import com.example.pfe.models.Company;
import com.example.pfe.models.Job;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FirebaseJobRepository {

    private static final String TAG = "FirebaseJobRepository";
    private static final String COLLECTION_JOBS = "jobs";

    private FirebaseFirestore db;

    public FirebaseJobRepository() {
        db = FirebaseFirestore.getInstance();
    }

    // Callbacks
    public interface JobListCallback {
        void onSuccess(List<Job> jobs);

        void onError(String error);
    }

    public interface JobCallback {
        void onSuccess(Job job);

        void onError(String error);
    }

    public interface SimpleCallback {
        void onSuccess();

        void onError(String error);
    }

    // Get all jobs
    public void getAllJobs(JobListCallback callback) {
        db.collection(COLLECTION_JOBS)
                .whereEqualTo("status", "active")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Job> jobs = new ArrayList<>();
                    for (DocumentSnapshot document : queryDocumentSnapshots.getDocuments()) {
                        Job job = documentToJob(document);
                        if (job != null) {
                            jobs.add(job);
                        }
                    }
                    callback.onSuccess(jobs);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error getting jobs", e);
                    callback.onError("Erreur lors de la récupération des offres: " + e.getMessage());
                });
    }

    // Get jobs by domain
    public void getJobsByDomain(String domain, JobListCallback callback) {
        db.collection(COLLECTION_JOBS)
                .whereEqualTo("status", "active")
                .whereEqualTo("domain", domain)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Job> jobs = new ArrayList<>();
                    for (DocumentSnapshot document : queryDocumentSnapshots.getDocuments()) {
                        Job job = documentToJob(document);
                        if (job != null) {
                            jobs.add(job);
                        }
                    }
                    callback.onSuccess(jobs);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error getting jobs by domain", e);
                    callback.onError("Erreur: " + e.getMessage());
                });
    }

    // Get job by ID
    public void getJobById(String jobId, JobCallback callback) {
        db.collection(COLLECTION_JOBS)
                .document(jobId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        Job job = documentToJob(documentSnapshot);
                        if (job != null) {
                            callback.onSuccess(job);
                        } else {
                            callback.onError("Erreur lors de la conversion des données");
                        }
                    } else {
                        callback.onError("Offre introuvable");
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error getting job by ID", e);
                    callback.onError("Erreur: " + e.getMessage());
                });
    }

    // Search jobs
    public void searchJobs(String query, JobListCallback callback) {
        db.collection(COLLECTION_JOBS)
                .whereEqualTo("status", "active")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Job> jobs = new ArrayList<>();
                    String lowerQuery = query.toLowerCase();

                    for (DocumentSnapshot document : queryDocumentSnapshots.getDocuments()) {
                        Job job = documentToJob(document);
                        if (job != null) {
                            // Search in title, description, company name
                            String title = job.getTitle() != null ? job.getTitle().toLowerCase() : "";
                            String description = job.getDescription() != null ? job.getDescription().toLowerCase() : "";
                            String companyName = job.getCompany() != null && job.getCompany().getName() != null
                                    ? job.getCompany().getName().toLowerCase()
                                    : "";

                            if (title.contains(lowerQuery) ||
                                    description.contains(lowerQuery) ||
                                    companyName.contains(lowerQuery)) {
                                jobs.add(job);
                            }
                        }
                    }
                    callback.onSuccess(jobs);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error searching jobs", e);
                    callback.onError("Erreur: " + e.getMessage());
                });
    }

    // Add a new job (for testing/seeding)
    public void addJob(Job job, SimpleCallback callback) {
        Map<String, Object> jobData = jobToMap(job);

        db.collection(COLLECTION_JOBS)
                .add(jobData)
                .addOnSuccessListener(documentReference -> {
                    Log.d(TAG, "Job added with ID: " + documentReference.getId());
                    callback.onSuccess();
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error adding job", e);
                    callback.onError("Erreur: " + e.getMessage());
                });
    }

    // Helper: Convert Firestore document to Job object
    private Job documentToJob(DocumentSnapshot document) {
        try {
            Job job = new Job();
            job.setId(document.getId());
            job.setTitle(document.getString("title"));
            job.setDescription(document.getString("description"));
            job.setDomain(document.getString("domain"));
            job.setLocation(document.getString("location"));
            job.setRequirements(document.getString("requirements"));
            job.setStatus(document.getString("status"));

            // Duration
            Long duration = document.getLong("duration");
            if (duration != null) {
                job.setDuration(duration.intValue());
            }

            // Skills
            List<String> skills = (List<String>) document.get("skills");
            job.setSkills(skills);

            // Company
            Map<String, Object> companyMap = (Map<String, Object>) document.get("company");
            if (companyMap != null) {
                Company company = new Company();
                company.setName((String) companyMap.get("name"));
                company.setDescription((String) companyMap.get("description"));
                company.setLogo((String) companyMap.get("logo"));
                job.setCompany(company);
            }

            // Dates
            if (document.getTimestamp("createdAt") != null) {
                job.setCreatedAt(document.getTimestamp("createdAt").toDate().toString());
            }
            if (document.getTimestamp("expirationDate") != null) {
                job.setUpdatedAt(document.getTimestamp("expirationDate").toDate().toString());
            }

            return job;
        } catch (Exception e) {
            Log.e(TAG, "Error converting document to Job", e);
            return null;
        }
    }

    // Helper: Convert Job object to Firestore map
    private Map<String, Object> jobToMap(Job job) {
        Map<String, Object> data = new HashMap<>();
        data.put("title", job.getTitle());
        data.put("description", job.getDescription());
        data.put("domain", job.getDomain());
        data.put("location", job.getLocation());
        data.put("duration", job.getDuration());
        data.put("skills", job.getSkills());
        data.put("requirements", job.getRequirements());
        data.put("status", job.getStatus() != null ? job.getStatus() : "active");

        // Company
        if (job.getCompany() != null) {
            Map<String, Object> companyMap = new HashMap<>();
            companyMap.put("name", job.getCompany().getName());
            companyMap.put("description", job.getCompany().getDescription());
            companyMap.put("logo", job.getCompany().getLogo());
            data.put("company", companyMap);
        }

        data.put("createdAt", com.google.firebase.Timestamp.now());

        return data;
    }

    // ========== FAVORITES ==========

    /**
     * Toggle save/unsave a job for a user
     * 
     * @param userId User ID from Firebase Auth
     * @param jobId  Job ID
     * @param save   true to save, false to unsave
     */
    public void toggleSaveJob(String userId, String jobId, boolean save, SimpleCallback callback) {
        if (userId == null || userId.isEmpty()) {
            callback.onError("Utilisateur non connecté");
            return;
        }

        db.collection("favorites")
                .document(userId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    List<String> savedJobs = new ArrayList<>();

                    if (documentSnapshot.exists()) {
                        List<String> existing = (List<String>) documentSnapshot.get("jobIds");
                        if (existing != null) {
                            savedJobs = new ArrayList<>(existing);
                        }
                    }

                    if (save) {
                        if (!savedJobs.contains(jobId)) {
                            savedJobs.add(jobId);
                        }
                    } else {
                        savedJobs.remove(jobId);
                    }

                    Map<String, Object> data = new HashMap<>();
                    data.put("jobIds", savedJobs);
                    data.put("updatedAt", com.google.firebase.Timestamp.now());

                    db.collection("favorites")
                            .document(userId)
                            .set(data)
                            .addOnSuccessListener(aVoid -> callback.onSuccess())
                            .addOnFailureListener(e -> {
                                Log.e(TAG, "Error toggling save job", e);
                                callback.onError("Erreur: " + e.getMessage());
                            });
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error getting favorites", e);
                    callback.onError("Erreur: " + e.getMessage());
                });
    }

    /**
     * Get saved jobs for a user
     */
    public void getSavedJobs(String userId, JobListCallback callback) {
        if (userId == null || userId.isEmpty()) {
            callback.onError("Utilisateur non connecté");
            return;
        }

        db.collection("favorites")
                .document(userId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (!documentSnapshot.exists()) {
                        callback.onSuccess(new ArrayList<>());
                        return;
                    }

                    List<String> jobIds = (List<String>) documentSnapshot.get("jobIds");
                    if (jobIds == null || jobIds.isEmpty()) {
                        callback.onSuccess(new ArrayList<>());
                        return;
                    }

                    // Fetch all saved jobs
                    db.collection(COLLECTION_JOBS)
                            .whereIn("__name__", jobIds)
                            .get()
                            .addOnSuccessListener(queryDocumentSnapshots -> {
                                List<Job> jobs = new ArrayList<>();
                                for (DocumentSnapshot document : queryDocumentSnapshots.getDocuments()) {
                                    Job job = documentToJob(document);
                                    if (job != null) {
                                        job.setSaved(true);
                                        jobs.add(job);
                                    }
                                }
                                callback.onSuccess(jobs);
                            })
                            .addOnFailureListener(e -> {
                                Log.e(TAG, "Error getting saved jobs", e);
                                callback.onError("Erreur: " + e.getMessage());
                            });
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error getting favorites document", e);
                    callback.onError("Erreur: " + e.getMessage());
                });
    }

    /**
     * Check if a job is saved by user
     */
    public void isJobSaved(String userId, String jobId, JobSavedCallback callback) {
        if (userId == null || userId.isEmpty()) {
            callback.onResult(false);
            return;
        }

        db.collection("favorites")
                .document(userId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (!documentSnapshot.exists()) {
                        callback.onResult(false);
                        return;
                    }

                    List<String> jobIds = (List<String>) documentSnapshot.get("jobIds");
                    boolean isSaved = jobIds != null && jobIds.contains(jobId);
                    callback.onResult(isSaved);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error checking if job is saved", e);
                    callback.onResult(false);
                });
    }

    public interface JobSavedCallback {
        void onResult(boolean isSaved);
    }

    // ========== APPLICATIONS ==========

    /**
     * Apply to a job
     */
    public void applyToJob(String userId, String jobId, SimpleCallback callback) {
        if (userId == null || userId.isEmpty()) {
            callback.onError("Utilisateur non connecté");
            return;
        }

        // Check if already applied
        db.collection("applications")
                .whereEqualTo("userId", userId)
                .whereEqualTo("jobId", jobId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (!queryDocumentSnapshots.isEmpty()) {
                        callback.onError("Vous avez déjà postulé à cette offre");
                        return;
                    }

                    // Create application
                    Map<String, Object> application = new HashMap<>();
                    application.put("userId", userId);
                    application.put("jobId", jobId);
                    application.put("status", "pending");
                    application.put("appliedAt", com.google.firebase.Timestamp.now());

                    db.collection("applications")
                            .add(application)
                            .addOnSuccessListener(documentReference -> {
                                Log.d(TAG, "Application created with ID: " + documentReference.getId());
                                callback.onSuccess();
                            })
                            .addOnFailureListener(e -> {
                                Log.e(TAG, "Error creating application", e);
                                callback.onError("Erreur: " + e.getMessage());
                            });
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error checking existing application", e);
                    callback.onError("Erreur: " + e.getMessage());
                });
    }

    /**
     * Get user applications
     */
    public void getUserApplications(String userId, JobListCallback callback) {
        if (userId == null || userId.isEmpty()) {
            callback.onError("Utilisateur non connecté");
            return;
        }

        db.collection("applications")
                .whereEqualTo("userId", userId)
                .orderBy("appliedAt", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (queryDocumentSnapshots.isEmpty()) {
                        callback.onSuccess(new ArrayList<>());
                        return;
                    }

                    List<String> jobIds = new ArrayList<>();
                    for (DocumentSnapshot doc : queryDocumentSnapshots.getDocuments()) {
                        String jobId = doc.getString("jobId");
                        if (jobId != null) {
                            jobIds.add(jobId);
                        }
                    }

                    if (jobIds.isEmpty()) {
                        callback.onSuccess(new ArrayList<>());
                        return;
                    }

                    // Fetch jobs
                    db.collection(COLLECTION_JOBS)
                            .whereIn("__name__", jobIds)
                            .get()
                            .addOnSuccessListener(jobSnapshots -> {
                                List<Job> jobs = new ArrayList<>();
                                for (DocumentSnapshot document : jobSnapshots.getDocuments()) {
                                    Job job = documentToJob(document);
                                    if (job != null) {
                                        jobs.add(job);
                                    }
                                }
                                callback.onSuccess(jobs);
                            })
                            .addOnFailureListener(e -> {
                                Log.e(TAG, "Error getting applied jobs", e);
                                callback.onError("Erreur: " + e.getMessage());
                            });
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error getting applications", e);
                    callback.onError("Erreur: " + e.getMessage());
                });
    }
}
