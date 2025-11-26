package com.example.pfe;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.card.MaterialCardView;

public class HomeActivity extends AppCompatActivity {

    private BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home);

        // Setup window insets in background thread
        View bottomNavView = findViewById(R.id.bottom_nav);
        if (bottomNavView != null) {
            ViewCompat.setOnApplyWindowInsetsListener(bottomNavView, (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom);
                return insets;
            });
        }

        // Setup UI components
        setupBottomNavigation();
        setupViewAllJobsButton();

        // Setup cards on UI thread but optimize
        getWindow().getDecorView().post(() -> {
            setupStatisticsCards();
            setupDomainCards();
        });
    }

    private void setupViewAllJobsButton() {
        com.google.android.material.button.MaterialButton btnViewAllJobs = findViewById(R.id.btn_view_all_jobs);
        if (btnViewAllJobs != null) {
            btnViewAllJobs.setOnClickListener(v -> {
                startActivity(new Intent(this, AllJobsActivity.class));
            });
        }
    }

    private void setupBottomNavigation() {
        bottomNavigationView = findViewById(R.id.bottom_nav);
        if (bottomNavigationView == null)
            return;

        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                // Already on home
                return true;
            } else if (itemId == R.id.nav_search) {
                startActivity(new Intent(this, SearchActivity.class));
                finish();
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
        bottomNavigationView.setSelectedItemId(R.id.nav_home);
    }

    private void setupStatisticsCards() {
        try {
            View statOffresView = findViewById(R.id.stat_offres);
            View statEntreprisesView = findViewById(R.id.stat_entreprises);
            View statEtudiantsView = findViewById(R.id.stat_etudiants);

            // Count real jobs from Firebase
            if (statOffresView != null) {
                TextView tvOffresNumber = statOffresView.findViewById(R.id.tv_stat_number);
                TextView tvOffresLabel = statOffresView.findViewById(R.id.tv_stat_label);

                if (tvOffresLabel != null)
                    tvOffresLabel.setText(getString(R.string.offres_actives));

                // Get real count from Firebase
                com.example.pfe.repository.FirebaseJobRepository repository = new com.example.pfe.repository.FirebaseJobRepository();

                repository.getAllJobs(new com.example.pfe.repository.FirebaseJobRepository.JobListCallback() {
                    @Override
                    public void onSuccess(java.util.List<com.example.pfe.models.Job> jobs) {
                        runOnUiThread(() -> {
                            if (tvOffresNumber != null) {
                                tvOffresNumber.setText(String.valueOf(jobs.size()));
                            }
                        });
                    }

                    @Override
                    public void onError(String error) {
                        runOnUiThread(() -> {
                            if (tvOffresNumber != null) {
                                tvOffresNumber.setText("0");
                            }
                        });
                    }
                });
            }

            // Keep static values for now (can be updated later with real data)
            if (statEntreprisesView != null) {
                TextView tvEntreprisesNumber = statEntreprisesView.findViewById(R.id.tv_stat_number);
                TextView tvEntreprisesLabel = statEntreprisesView.findViewById(R.id.tv_stat_label);
                if (tvEntreprisesNumber != null)
                    tvEntreprisesNumber.setText("4"); // 4 companies from our jobs
                if (tvEntreprisesLabel != null)
                    tvEntreprisesLabel.setText(getString(R.string.entreprises));
            }

            if (statEtudiantsView != null) {
                TextView tvEtudiantsNumber = statEtudiantsView.findViewById(R.id.tv_stat_number);
                TextView tvEtudiantsLabel = statEtudiantsView.findViewById(R.id.tv_stat_label);
                if (tvEtudiantsNumber != null)
                    tvEtudiantsNumber.setText("2000+");
                if (tvEtudiantsLabel != null)
                    tvEtudiantsLabel.setText(getString(R.string.etudiants));
            }
        } catch (Exception e) {
            // Silently handle errors to prevent crashes
            e.printStackTrace();
        }
    }

    private void setupDomainCards() {
        try {
            int colorInfo = getResources().getColor(R.color.domain_informatique, getTheme());
            int colorMarketing = getResources().getColor(R.color.domain_marketing, getTheme());
            int colorFinance = getResources().getColor(R.color.domain_finance, getTheme());
            int colorGenie = getResources().getColor(R.color.domain_genie, getTheme());

            String informatique = getString(R.string.informatique);
            String marketing = getString(R.string.marketing);
            String finance = getString(R.string.finance);
            String genie = getString(R.string.genie);
            String offres = getString(R.string.offres);

            View domainInfoView = findViewById(R.id.domain_informatique);
            if (domainInfoView instanceof MaterialCardView) {
                MaterialCardView domainInfo = (MaterialCardView) domainInfoView;
                domainInfo.setCardBackgroundColor(colorInfo);
                LinearLayout infoLayout = domainInfo.findViewById(R.id.ll_domain_content);
                if (infoLayout != null)
                    infoLayout.setBackgroundColor(colorInfo);
                TextView tvInfoName = domainInfo.findViewById(R.id.tv_domain_name);
                TextView tvInfoOffers = domainInfo.findViewById(R.id.tv_domain_offers);
                if (tvInfoName != null)
                    tvInfoName.setText(informatique);
                if (tvInfoOffers != null)
                    tvInfoOffers.setText("3 " + offres); // 3 offres Informatique

                // Click listener to navigate to AllJobsActivity with filter
                domainInfo.setOnClickListener(v -> {
                    Intent intent = new Intent(this, AllJobsActivity.class);
                    intent.putExtra("domain_filter", "Informatique");
                    startActivity(intent);
                });
            }

            View domainMarketingView = findViewById(R.id.domain_marketing);
            if (domainMarketingView instanceof MaterialCardView) {
                MaterialCardView domainMarketing = (MaterialCardView) domainMarketingView;
                domainMarketing.setCardBackgroundColor(colorMarketing);
                LinearLayout marketingLayout = domainMarketing.findViewById(R.id.ll_domain_content);
                if (marketingLayout != null)
                    marketingLayout.setBackgroundColor(colorMarketing);
                TextView tvMarketingName = domainMarketing.findViewById(R.id.tv_domain_name);
                TextView tvMarketingOffers = domainMarketing.findViewById(R.id.tv_domain_offers);
                if (tvMarketingName != null)
                    tvMarketingName.setText(marketing);
                if (tvMarketingOffers != null)
                    tvMarketingOffers.setText("1 " + offres); // 1 offre Marketing

                // Click listener
                domainMarketing.setOnClickListener(v -> {
                    Intent intent = new Intent(this, AllJobsActivity.class);
                    intent.putExtra("domain_filter", "Marketing");
                    startActivity(intent);
                });
            }

            View domainFinanceView = findViewById(R.id.domain_finance);
            if (domainFinanceView instanceof MaterialCardView) {
                MaterialCardView domainFinance = (MaterialCardView) domainFinanceView;
                domainFinance.setCardBackgroundColor(colorFinance);
                LinearLayout financeLayout = domainFinance.findViewById(R.id.ll_domain_content);
                if (financeLayout != null)
                    financeLayout.setBackgroundColor(colorFinance);
                TextView tvFinanceName = domainFinance.findViewById(R.id.tv_domain_name);
                TextView tvFinanceOffers = domainFinance.findViewById(R.id.tv_domain_offers);
                if (tvFinanceName != null)
                    tvFinanceName.setText(finance);
                if (tvFinanceOffers != null)
                    tvFinanceOffers.setText("38 " + offres);
            }

            View domainGenieView = findViewById(R.id.domain_genie);
            if (domainGenieView instanceof MaterialCardView) {
                MaterialCardView domainGenie = (MaterialCardView) domainGenieView;
                domainGenie.setCardBackgroundColor(colorGenie);
                LinearLayout genieLayout = domainGenie.findViewById(R.id.ll_domain_content);
                if (genieLayout != null)
                    genieLayout.setBackgroundColor(colorGenie);
                TextView tvGenieName = domainGenie.findViewById(R.id.tv_domain_name);
                TextView tvGenieOffers = domainGenie.findViewById(R.id.tv_domain_offers);
                if (tvGenieName != null)
                    tvGenieName.setText(genie);
                if (tvGenieOffers != null)
                    tvGenieOffers.setText("42 " + offres);
            }
        } catch (Exception e) {
            // Silently handle errors to prevent crashes
            e.printStackTrace();
        }
    }
}
