package com.example.pfe;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.pfe.adapters.JobAdapter;
import com.example.pfe.models.Job;
import com.example.pfe.repository.FirebaseJobRepository;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.List;

public class SavedActivity extends AppCompatActivity {

    private BottomNavigationView bottomNavigationView;
    private RecyclerView recyclerViewSaved;
    private JobAdapter jobAdapter;
    private FirebaseJobRepository firebaseJobRepository;
    private ProgressBar progressBar;
    private TextView tvEmptyState;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_saved);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.bottom_nav), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom);
            return insets;
        });

        firebaseJobRepository = new FirebaseJobRepository();
        initViews();
        setupBottomNavigation();
        loadSavedJobs();
    }

    private void initViews() {
        recyclerViewSaved = findViewById(R.id.recycler_saved_jobs);
        progressBar = findViewById(R.id.progress_bar);
        tvEmptyState = findViewById(R.id.tv_empty_state);

        // Setup RecyclerView
        recyclerViewSaved.setLayoutManager(new LinearLayoutManager(this));
        jobAdapter = new JobAdapter(this);
        recyclerViewSaved.setAdapter(jobAdapter);
    }

    private void setupBottomNavigation() {
        bottomNavigationView = findViewById(R.id.bottom_nav);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                startActivity(new Intent(this, HomeActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.nav_search) {
                startActivity(new Intent(this, SearchActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.nav_saved) {
                // Already on saved
                return true;
            } else if (itemId == R.id.nav_profile) {
                startActivity(new Intent(this, ProfileActivity.class));
                finish();
                return true;
            }
            return false;
        });
        bottomNavigationView.setSelectedItemId(R.id.nav_saved);
    }

    private void loadSavedJobs() {
        progressBar.setVisibility(View.VISIBLE);
        tvEmptyState.setVisibility(View.GONE);

        // Get userId from SharedPreferences
        com.example.pfe.utils.SharedPreferencesManager prefsManager = new com.example.pfe.utils.SharedPreferencesManager(
                this);
        String userId = prefsManager.getUserId();

        if (userId == null || userId.isEmpty()) {
            progressBar.setVisibility(View.GONE);
            tvEmptyState.setVisibility(View.VISIBLE);
            tvEmptyState.setText("Veuillez vous connecter pour voir vos favoris");
            return;
        }

        firebaseJobRepository.getSavedJobs(userId, new FirebaseJobRepository.JobListCallback() {
            @Override
            public void onSuccess(List<Job> jobs) {
                runOnUiThread(() -> {
                    progressBar.setVisibility(View.GONE);
                    if (jobs.isEmpty()) {
                        tvEmptyState.setVisibility(View.VISIBLE);
                        tvEmptyState.setText("Aucune offre sauvegardée");
                        recyclerViewSaved.setVisibility(View.GONE);
                    } else {
                        tvEmptyState.setVisibility(View.GONE);
                        recyclerViewSaved.setVisibility(View.VISIBLE);
                        jobAdapter.setJobs(jobs);
                        Toast.makeText(SavedActivity.this,
                                jobs.size() + " offre" + (jobs.size() > 1 ? "s" : "") + " sauvegardée"
                                        + (jobs.size() > 1 ? "s" : ""),
                                Toast.LENGTH_SHORT).show();
                    }
                });
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    progressBar.setVisibility(View.GONE);
                    tvEmptyState.setVisibility(View.VISIBLE);
                    tvEmptyState.setText("Erreur: " + error);
                    Toast.makeText(SavedActivity.this, error, Toast.LENGTH_LONG).show();
                });
            }
        });
    }
}
