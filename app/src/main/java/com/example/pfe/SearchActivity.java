package com.example.pfe;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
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
import com.google.android.material.textfield.TextInputEditText;

import java.util.List;

public class SearchActivity extends AppCompatActivity {

    private BottomNavigationView bottomNavigationView;
    private FirebaseJobRepository firebaseJobRepository;
    private TextInputEditText etSearch;
    private TextView tvResultsCount;
    private RecyclerView recyclerViewResults;
    private JobAdapter jobAdapter;
    private ProgressBar progressBar;
    private TextView tvEmptyState;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_search);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.bottom_nav), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom);
            return insets;
        });

        firebaseJobRepository = new FirebaseJobRepository();

        initViews();
        setupBottomNavigation();
        setupSearch();

        // Load all jobs initially
        loadAllJobs();
    }

    private void initViews() {
        etSearch = findViewById(R.id.et_search);
        tvResultsCount = findViewById(R.id.tv_results_count);
        recyclerViewResults = findViewById(R.id.recycler_search_results);
        progressBar = findViewById(R.id.progress_bar);
        tvEmptyState = findViewById(R.id.tv_empty_state);

        // Setup RecyclerView
        recyclerViewResults.setLayoutManager(new LinearLayoutManager(this));
        jobAdapter = new JobAdapter(this);
        recyclerViewResults.setAdapter(jobAdapter);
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
                // Already on search
                return true;
            } else if (itemId == R.id.nav_saved) {
                startActivity(new Intent(this, SavedActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.nav_profile) {
                startActivity(new Intent(this, ProfileActivity.class));
                finish();
                return true;
            }
            return false;
        });
        bottomNavigationView.setSelectedItemId(R.id.nav_search);
    }

    private void setupSearch() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                String query = s.toString().trim();
                if (query.isEmpty()) {
                    loadAllJobs();
                } else {
                    searchJobs(query);
                }
            }
        });
    }

    private void loadAllJobs() {
        showLoading(true);

        firebaseJobRepository.getAllJobs(new FirebaseJobRepository.JobListCallback() {
            @Override
            public void onSuccess(List<Job> jobs) {
                runOnUiThread(() -> {
                    showLoading(false);
                    displayResults(jobs);
                });
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    showLoading(false);
                    showEmptyState("Erreur: " + error);
                    Toast.makeText(SearchActivity.this, error, Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    private void searchJobs(String query) {
        showLoading(true);

        firebaseJobRepository.searchJobs(query, new FirebaseJobRepository.JobListCallback() {
            @Override
            public void onSuccess(List<Job> jobs) {
                runOnUiThread(() -> {
                    showLoading(false);
                    displayResults(jobs);
                });
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    showLoading(false);
                    showEmptyState("Erreur: " + error);
                    Toast.makeText(SearchActivity.this, error, Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    private void displayResults(List<Job> jobs) {
        if (jobs.isEmpty()) {
            showEmptyState("Aucun résultat trouvé");
        } else {
            tvEmptyState.setVisibility(View.GONE);
            recyclerViewResults.setVisibility(View.VISIBLE);
            jobAdapter.setJobs(jobs);
            tvResultsCount.setText(jobs.size() + " résultat" + (jobs.size() > 1 ? "s" : ""));
            tvResultsCount.setVisibility(View.VISIBLE);
        }
    }

    private void showLoading(boolean show) {
        if (show) {
            progressBar.setVisibility(View.VISIBLE);
            recyclerViewResults.setVisibility(View.GONE);
            tvEmptyState.setVisibility(View.GONE);
            tvResultsCount.setVisibility(View.GONE);
        } else {
            progressBar.setVisibility(View.GONE);
        }
    }

    private void showEmptyState(String message) {
        tvEmptyState.setText(message);
        tvEmptyState.setVisibility(View.VISIBLE);
        recyclerViewResults.setVisibility(View.GONE);
        tvResultsCount.setVisibility(View.GONE);
    }
}
