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
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.pfe.adapters.JobAdapter;
import com.example.pfe.models.Job;
import com.example.pfe.repository.FirebaseJobRepository;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.search.SearchBar;

import java.util.List;

public class AllJobsActivity extends AppCompatActivity {

    private RecyclerView recyclerViewJobs;
    private JobAdapter jobAdapter;
    private FirebaseJobRepository firebaseJobRepository;
    private ProgressBar progressBar;
    private TextView tvEmptyState;
    private SwipeRefreshLayout swipeRefreshLayout;
    private ChipGroup chipGroupDomains;
    private Chip chipInformatique, chipMarketing, chipFinance, chipGenie;
    private SearchBar searchBar;
    private FloatingActionButton fabAddJob;

    private String selectedDomain = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_all_jobs);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.all_jobs), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        firebaseJobRepository = new FirebaseJobRepository();

        initViews();
        setupRecyclerView();
        setupChipGroup();
        setupSearchBar();
        setupSwipeRefresh();

        // Check if domain filter was passed from HomeActivity
        String domainFilter = getIntent().getStringExtra("domain_filter");
        if (domainFilter != null && !domainFilter.isEmpty()) {
            applyDomainFilter(domainFilter);
        } else {
            loadJobs();
        }
    }

    private void initViews() {
        recyclerViewJobs = findViewById(R.id.recycler_jobs);
        progressBar = findViewById(R.id.progress_bar);
        tvEmptyState = findViewById(R.id.tv_empty_state);
        swipeRefreshLayout = findViewById(R.id.swipe_refresh);
        chipGroupDomains = findViewById(R.id.chip_group_domains);
        chipInformatique = findViewById(R.id.chip_informatique);
        chipMarketing = findViewById(R.id.chip_marketing);
        chipFinance = findViewById(R.id.chip_finance);
        chipGenie = findViewById(R.id.chip_genie);
        searchBar = findViewById(R.id.search_bar);
        fabAddJob = findViewById(R.id.fab_add_job);

        // Hide FAB for students (only show for companies)
        fabAddJob.setVisibility(View.GONE);
    }

    private void setupRecyclerView() {
        recyclerViewJobs.setLayoutManager(new LinearLayoutManager(this));
        jobAdapter = new JobAdapter(this);
        recyclerViewJobs.setAdapter(jobAdapter);
    }

    private void setupChipGroup() {
        chipGroupDomains.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                selectedDomain = null;
                loadJobs();
            } else {
                int checkedId = checkedIds.get(0);
                Chip chip = findViewById(checkedId);
                if (chip != null) {
                    selectedDomain = chip.getText().toString();
                    loadJobsByDomain(selectedDomain);
                }
            }
        });
    }

    private void setupSearchBar() {
        searchBar.setOnClickListener(v -> {
            // Open search activity
            Intent intent = new Intent(this, SearchActivity.class);
            startActivity(intent);
        });
    }

    private void setupSwipeRefresh() {
        swipeRefreshLayout.setOnRefreshListener(() -> {
            if (selectedDomain != null) {
                loadJobsByDomain(selectedDomain);
            } else {
                loadJobs();
            }
        });

        swipeRefreshLayout.setColorSchemeResources(
                R.color.primary_blue,
                R.color.domain_informatique,
                R.color.domain_marketing);
    }

    private void applyDomainFilter(String domain) {
        selectedDomain = domain;

        // Select the appropriate chip
        if ("Informatique".equals(domain)) {
            chipInformatique.setChecked(true);
        } else if ("Marketing".equals(domain)) {
            chipMarketing.setChecked(true);
        } else if ("Finance".equals(domain)) {
            chipFinance.setChecked(true);
        } else if ("Génie".equals(domain)) {
            chipGenie.setChecked(true);
        }

        // Load jobs for this domain
        loadJobsByDomain(domain);
    }

    private void loadJobs() {
        showLoading(true);

        firebaseJobRepository.getAllJobs(new FirebaseJobRepository.JobListCallback() {
            @Override
            public void onSuccess(List<Job> jobs) {
                runOnUiThread(() -> {
                    showLoading(false);
                    if (jobs.isEmpty()) {
                        showEmptyState(true);
                    } else {
                        showEmptyState(false);
                        jobAdapter.setJobs(jobs);
                    }
                });
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    showLoading(false);
                    Toast.makeText(AllJobsActivity.this, error, Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    private void loadJobsByDomain(String domain) {
        showLoading(true);

        firebaseJobRepository.getJobsByDomain(domain, new FirebaseJobRepository.JobListCallback() {
            @Override
            public void onSuccess(List<Job> jobs) {
                runOnUiThread(() -> {
                    showLoading(false);
                    if (jobs.isEmpty()) {
                        showEmptyState(true);
                    } else {
                        showEmptyState(false);
                        jobAdapter.setJobs(jobs);
                    }
                });
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    showLoading(false);
                    Toast.makeText(AllJobsActivity.this, error, Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    private void showLoading(boolean show) {
        if (show) {
            progressBar.setVisibility(View.VISIBLE);
            recyclerViewJobs.setVisibility(View.GONE);
            tvEmptyState.setVisibility(View.GONE);
        } else {
            progressBar.setVisibility(View.GONE);
            swipeRefreshLayout.setRefreshing(false);
        }
    }

    private void showEmptyState(boolean show) {
        if (show) {
            tvEmptyState.setVisibility(View.VISIBLE);
            recyclerViewJobs.setVisibility(View.GONE);
        } else {
            tvEmptyState.setVisibility(View.GONE);
            recyclerViewJobs.setVisibility(View.VISIBLE);
        }
    }
}
