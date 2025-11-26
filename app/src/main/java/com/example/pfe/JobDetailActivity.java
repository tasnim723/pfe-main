package com.example.pfe;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.pfe.models.Job;
import com.example.pfe.repository.FirebaseJobRepository;
import com.google.android.material.chip.Chip;

public class JobDetailActivity extends AppCompatActivity {

    private FirebaseJobRepository firebaseJobRepository;
    private String jobId;
    private Job currentJob;

    private ProgressBar progressBar;
    private View contentLayout;
    private TextView tvJobTitle;
    private TextView tvCompanyName;
    private TextView tvLocation;
    private TextView tvDuration;
    private TextView tvDescription;
    private TextView tvRequirements;
    private Chip chipCategory;
    private ImageButton btnBack;
    private ImageButton btnSave;
    private Button btnApply;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_job_detail);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.job_detail), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        firebaseJobRepository = new FirebaseJobRepository();

        // Get job ID from intent (String for Firestore)
        jobId = getIntent().getStringExtra("job_id");

        initViews();
        setupClickListeners();

        if (jobId != null && !jobId.isEmpty()) {
            loadJobDetails();
        } else {
            Toast.makeText(this, "Erreur: Offre introuvable", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void initViews() {
        progressBar = findViewById(R.id.progress_bar);
        contentLayout = findViewById(R.id.content_layout);
        tvJobTitle = findViewById(R.id.tv_job_title);
        tvCompanyName = findViewById(R.id.tv_company_name);
        tvLocation = findViewById(R.id.tv_location);
        tvDuration = findViewById(R.id.tv_duration);
        tvDescription = findViewById(R.id.tv_description);
        tvRequirements = findViewById(R.id.tv_requirements);
        chipCategory = findViewById(R.id.chip_category);
        btnBack = findViewById(R.id.btn_back);
        btnSave = findViewById(R.id.btn_save);
        btnApply = findViewById(R.id.btn_apply);
    }

    private void setupClickListeners() {
        btnBack.setOnClickListener(v -> finish());

        btnSave.setOnClickListener(v -> {
            if (currentJob != null) {
                toggleSaveJob();
            }
        });

        btnApply.setOnClickListener(v -> {
            if (currentJob != null) {
                applyToJob();
            }
        });
    }

    private void loadJobDetails() {
        progressBar.setVisibility(View.VISIBLE);
        contentLayout.setVisibility(View.GONE);

        firebaseJobRepository.getJobById(jobId, new FirebaseJobRepository.JobCallback() {
            @Override
            public void onSuccess(Job job) {
                runOnUiThread(() -> {
                    currentJob = job;
                    displayJobDetails(job);
                    progressBar.setVisibility(View.GONE);
                    contentLayout.setVisibility(View.VISIBLE);
                });
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    Toast.makeText(JobDetailActivity.this, "Erreur: " + error, Toast.LENGTH_LONG).show();
                    finish();
                });
            }
        });
    }

    private void displayJobDetails(Job job) {
        tvJobTitle.setText(job.getTitle());

        if (job.getCompany() != null) {
            tvCompanyName.setText(job.getCompany().getName());
        }

        tvLocation.setText(job.getLocation());
        tvDuration.setText(job.getDuration() + " " + getString(R.string.mois));
        tvDescription.setText(job.getDescription());
        tvRequirements.setText(job.getRequirements());
        chipCategory.setText(job.getCategory());

        // Update save button icon based on saved status
        updateSaveButton(job.isSaved());
    }

    private void updateSaveButton(boolean isSaved) {
        if (isSaved) {
            btnSave.setImageResource(android.R.drawable.star_big_on);
        } else {
            btnSave.setImageResource(android.R.drawable.star_big_off);
        }
    }

    private void toggleSaveJob() {
        // Get temporary userId from SharedPreferences
        com.example.pfe.utils.SharedPreferencesManager prefsManager = new com.example.pfe.utils.SharedPreferencesManager(
                this);
        String userId = prefsManager.getUserId();

        if (userId == null || userId.isEmpty()) {
            Toast.makeText(this, "Veuillez vous connecter pour sauvegarder", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean newSavedStatus = !currentJob.isSaved();

        firebaseJobRepository.toggleSaveJob(userId, currentJob.getId(), newSavedStatus,
                new FirebaseJobRepository.SimpleCallback() {
                    @Override
                    public void onSuccess() {
                        runOnUiThread(() -> {
                            currentJob.setSaved(newSavedStatus);
                            updateSaveButton(newSavedStatus);
                            String message = newSavedStatus ? "Offre sauvegardée" : "Offre retirée des favoris";
                            Toast.makeText(JobDetailActivity.this, message, Toast.LENGTH_SHORT).show();
                        });
                    }

                    @Override
                    public void onError(String error) {
                        runOnUiThread(() -> {
                            Toast.makeText(JobDetailActivity.this, error, Toast.LENGTH_SHORT).show();
                        });
                    }
                });
    }

    private void applyToJob() {
        // Get temporary userId from SharedPreferences
        com.example.pfe.utils.SharedPreferencesManager prefsManager = new com.example.pfe.utils.SharedPreferencesManager(
                this);
        String userId = prefsManager.getUserId();

        if (userId == null || userId.isEmpty()) {
            Toast.makeText(this, "Veuillez vous connecter pour postuler", Toast.LENGTH_SHORT).show();
            return;
        }

        btnApply.setEnabled(false);
        btnApply.setText("Candidature en cours...");

        firebaseJobRepository.applyToJob(userId, currentJob.getId(),
                new FirebaseJobRepository.SimpleCallback() {
                    @Override
                    public void onSuccess() {
                        runOnUiThread(() -> {
                            Toast.makeText(JobDetailActivity.this,
                                    "Candidature envoyée avec succès!",
                                    Toast.LENGTH_LONG).show();
                            btnApply.setText("Candidature envoyée");
                            // Don't re-enable the button to prevent duplicate applications
                        });
                    }

                    @Override
                    public void onError(String error) {
                        runOnUiThread(() -> {
                            btnApply.setEnabled(true);
                            btnApply.setText("Postuler");
                            Toast.makeText(JobDetailActivity.this, error, Toast.LENGTH_LONG).show();
                        });
                    }
                });
    }
}
