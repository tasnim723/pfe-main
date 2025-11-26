package com.example.pfe;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.pfe.repository.FirebaseJobRepository;
import com.example.pfe.utils.FirebaseDataSeeder;
import com.example.pfe.utils.SharedPreferencesManager;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";
    private static final String PREF_DATA_SEEDED = "data_seeded";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferencesManager prefsManager = new SharedPreferencesManager(this);

        // Check if we need to seed initial data
        if (!prefsManager.getBoolean(PREF_DATA_SEEDED, false)) {
            Log.d(TAG, "🌱 Seeding initial data...");
            seedInitialData(prefsManager);
        } else {
            Log.d(TAG, "✅ Data already seeded, proceeding to login check");
            checkUserLogin(prefsManager);
        }
    }

    private void seedInitialData(SharedPreferencesManager prefsManager) {
        FirebaseDataSeeder seeder = new FirebaseDataSeeder();

        // Seed all jobs (Eden Team + TOP TECH)
        seeder.seedAllJobs(new FirebaseJobRepository.SimpleCallback() {
            @Override
            public void onSuccess() {
                Log.d(TAG, "✅ Toutes les offres ajoutées avec succès!");
                Toast.makeText(MainActivity.this, "Données initiales chargées", Toast.LENGTH_SHORT).show();

                // Mark data as seeded
                prefsManager.saveBoolean(PREF_DATA_SEEDED, true);

                // Continue to login check
                checkUserLogin(prefsManager);
            }

            @Override
            public void onError(String error) {
                Log.e(TAG, "❌ Erreur lors du seeding: " + error);
                Toast.makeText(MainActivity.this, "Erreur de chargement: " + error, Toast.LENGTH_LONG).show();

                // Continue anyway to not block the user
                checkUserLogin(prefsManager);
            }
        });
    }

    private void checkUserLogin(SharedPreferencesManager prefsManager) {
        if (prefsManager.isLoggedIn()) {
            // User is logged in, go directly to HomeActivity
            startActivity(new Intent(this, HomeActivity.class));
        } else {
            // User is not logged in, show login screen
            startActivity(new Intent(this, login.class));
        }

        finish();
    }
}