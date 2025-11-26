package com.example.pfe;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.pfe.utils.FirebaseAuthManager;
import com.example.pfe.utils.SharedPreferencesManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.card.MaterialCardView;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class ProfileActivity extends AppCompatActivity {

    private BottomNavigationView bottomNavigationView;
    private TextView tvName, tvEmail, tvRole;
    private Button btnLogout;
    private ProgressBar progressBar;
    private MaterialCardView cardProfile;
    private FirebaseAuthManager authManager;
    private SharedPreferencesManager prefsManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_profile);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.bottom_nav), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom);
            return insets;
        });

        authManager = new FirebaseAuthManager();
        prefsManager = new SharedPreferencesManager(this);

        // Check if logged in
        if (!authManager.isLoggedIn()) {
            navigateToLogin();
            return;
        }

        initViews();
        setupBottomNavigation();
        loadUserProfile();
        setupListeners();
    }

    private void initViews() {
        tvName = findViewById(R.id.tv_name);
        tvEmail = findViewById(R.id.tv_email);
        tvRole = findViewById(R.id.tv_role);
        btnLogout = findViewById(R.id.btn_logout);
        progressBar = findViewById(R.id.progress_bar);
        cardProfile = findViewById(R.id.card_profile);

        if (progressBar != null) {
            progressBar.setVisibility(View.GONE);
        }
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
                startActivity(new Intent(this, SavedActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.nav_profile) {
                // Already on profile
                return true;
            }
            return false;
        });
        bottomNavigationView.setSelectedItemId(R.id.nav_profile);
    }

    private void loadUserProfile() {
        if (progressBar != null) {
            progressBar.setVisibility(View.VISIBLE);
        }
        if (cardProfile != null) {
            cardProfile.setVisibility(View.GONE);
        }

        FirebaseUser user = authManager.getCurrentUser();
        if (user != null) {
            // Display email immediately
            if (tvEmail != null) {
                tvEmail.setText(user.getEmail());
            }

            // Load name from Firestore
            FirebaseFirestore.getInstance()
                    .collection("users")
                    .document(user.getUid())
                    .get()
                    .addOnSuccessListener(doc -> {
                        runOnUiThread(() -> {
                            if (progressBar != null) {
                                progressBar.setVisibility(View.GONE);
                            }
                            if (cardProfile != null) {
                                cardProfile.setVisibility(View.VISIBLE);
                            }

                            if (doc.exists()) {
                                String name = doc.getString("name");
                                String role = doc.getString("role");

                                if (tvName != null && name != null) {
                                    tvName.setText(name);
                                }
                                if (tvRole != null && role != null) {
                                    String roleText = "student".equals(role) ? "Étudiant" : "Entreprise";
                                    tvRole.setText(roleText);
                                }
                            }
                        });
                    })
                    .addOnFailureListener(e -> {
                        runOnUiThread(() -> {
                            if (progressBar != null) {
                                progressBar.setVisibility(View.GONE);
                            }
                            if (cardProfile != null) {
                                cardProfile.setVisibility(View.VISIBLE);
                            }
                            Toast.makeText(this, "Erreur de chargement du profil",
                                    Toast.LENGTH_SHORT).show();
                        });
                    });
        }
    }

    private void setupListeners() {
        if (btnLogout != null) {
            btnLogout.setOnClickListener(v -> performLogout());
        }
    }

    private void performLogout() {
        // Logout from Firebase
        authManager.logout();

        // Clear SharedPreferences
        prefsManager.clearUserData();

        Toast.makeText(this, "Déconnexion réussie", Toast.LENGTH_SHORT).show();
        navigateToLogin();
    }

    private void navigateToLogin() {
        Intent intent = new Intent(this, login.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
