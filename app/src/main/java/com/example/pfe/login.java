package com.example.pfe;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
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
import com.google.firebase.auth.FirebaseUser;

public class login extends AppCompatActivity {
    private EditText etEmail, etPassword;
    private Button btnConnect;
    private TextView tvSignup;
    private ProgressBar progressBar;
    private FirebaseAuthManager authManager;
    private SharedPreferencesManager prefsManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.login), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        authManager = new FirebaseAuthManager();
        prefsManager = new SharedPreferencesManager(this);

        // Check if already logged in
        if (authManager.isLoggedIn()) {
            navigateToHome();
            return;
        }

        initViews();
        setupClickListeners();
    }

    private void initViews() {
        etEmail = findViewById(R.id.editText_email);
        etPassword = findViewById(R.id.editText_password);
        btnConnect = findViewById(R.id.button_connect);
        tvSignup = findViewById(R.id.textView_signup_link);
        progressBar = findViewById(R.id.progress_bar);

        if (progressBar != null) {
            progressBar.setVisibility(View.GONE);
        }
    }

    private void setupClickListeners() {
        btnConnect.setOnClickListener(v -> performLogin());

        tvSignup.setOnClickListener(v -> {
            Intent intent = new Intent(login.this, RegisterActivity.class);
            startActivity(intent);
        });
    }

    private void performLogin() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (!validateInput(email, password)) {
            return;
        }

        showLoading(true);
        btnConnect.setEnabled(false);

        authManager.login(email, password, new FirebaseAuthManager.AuthCallback() {
            @Override
            public void onSuccess(FirebaseUser user) {
                runOnUiThread(() -> {
                    // Save user data in SharedPreferences for compatibility
                    prefsManager.saveUserId(user.getUid());
                    prefsManager.saveUserEmail(user.getEmail());

                    Toast.makeText(login.this, "Connexion réussie!", Toast.LENGTH_SHORT).show();
                    showLoading(false);
                    navigateToHome();
                });
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    showLoading(false);
                    btnConnect.setEnabled(true);
                    Toast.makeText(login.this, error, Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    private boolean validateInput(String email, String password) {
        if (email.isEmpty()) {
            etEmail.setError("Email requis");
            etEmail.requestFocus();
            return false;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Email invalide");
            etEmail.requestFocus();
            return false;
        }

        if (password.isEmpty()) {
            etPassword.setError("Mot de passe requis");
            etPassword.requestFocus();
            return false;
        }

        if (password.length() < 6) {
            etPassword.setError("Le mot de passe doit contenir au moins 6 caractères");
            etPassword.requestFocus();
            return false;
        }

        return true;
    }

    private void showLoading(boolean show) {
        if (progressBar != null) {
            progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        }
        btnConnect.setText(show ? "Connexion..." : "Se connecter");
    }

    private void navigateToHome() {
        Intent intent = new Intent(this, HomeActivity.class);
        startActivity(intent);
        finish();
    }
}