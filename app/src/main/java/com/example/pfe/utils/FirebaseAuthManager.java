package com.example.pfe.utils;

import android.util.Log;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class FirebaseAuthManager {

    private static final String TAG = "FirebaseAuthManager";
    private FirebaseAuth auth;
    private FirebaseFirestore db;

    public FirebaseAuthManager() {
        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
    }

    // Callbacks
    public interface AuthCallback {
        void onSuccess(FirebaseUser user);

        void onError(String error);
    }

    public interface SimpleCallback {
        void onSuccess();

        void onError(String error);
    }

    /**
     * Register new user
     */
    public void register(String email, String password, String name, AuthCallback callback) {
        if (email == null || email.isEmpty() || password == null || password.isEmpty()) {
            callback.onError("Email et mot de passe requis");
            return;
        }

        auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    FirebaseUser user = authResult.getUser();
                    if (user != null) {
                        // Create user profile in Firestore
                        createUserProfile(user.getUid(), name, email, new SimpleCallback() {
                            @Override
                            public void onSuccess() {
                                Log.d(TAG, "User registered successfully: " + user.getUid());
                                callback.onSuccess(user);
                            }

                            @Override
                            public void onError(String error) {
                                Log.e(TAG, "Error creating user profile: " + error);
                                callback.onError(error);
                            }
                        });
                    } else {
                        callback.onError("Erreur lors de la création du compte");
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Registration failed", e);
                    String errorMessage = getErrorMessage(e.getMessage());
                    callback.onError(errorMessage);
                });
    }

    /**
     * Login user
     */
    public void login(String email, String password, AuthCallback callback) {
        if (email == null || email.isEmpty() || password == null || password.isEmpty()) {
            callback.onError("Email et mot de passe requis");
            return;
        }

        auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    Log.d(TAG, "User logged in successfully");
                    callback.onSuccess(authResult.getUser());
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Login failed", e);
                    String errorMessage = getErrorMessage(e.getMessage());
                    callback.onError(errorMessage);
                });
    }

    /**
     * Logout user
     */
    public void logout() {
        auth.signOut();
        Log.d(TAG, "User logged out");
    }

    /**
     * Get current user
     */
    public FirebaseUser getCurrentUser() {
        return auth.getCurrentUser();
    }

    /**
     * Check if user is logged in
     */
    public boolean isLoggedIn() {
        return auth.getCurrentUser() != null;
    }

    /**
     * Get current user ID
     */
    public String getCurrentUserId() {
        FirebaseUser user = getCurrentUser();
        return user != null ? user.getUid() : null;
    }

    /**
     * Create user profile in Firestore
     */
    private void createUserProfile(String userId, String name, String email, SimpleCallback callback) {
        Map<String, Object> user = new HashMap<>();
        user.put("name", name != null && !name.isEmpty() ? name : "Utilisateur");
        user.put("email", email);
        user.put("role", "student");
        user.put("createdAt", com.google.firebase.Timestamp.now());

        db.collection("users")
                .document(userId)
                .set(user)
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "User profile created successfully");
                    callback.onSuccess();
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error creating user profile", e);
                    callback.onError(e.getMessage());
                });
    }

    /**
     * Get user-friendly error messages
     */
    private String getErrorMessage(String firebaseError) {
        if (firebaseError == null)
            return "Erreur inconnue";

        if (firebaseError.contains("email address is already in use")) {
            return "Cette adresse email est déjà utilisée";
        } else if (firebaseError.contains("password is invalid")) {
            return "Mot de passe incorrect";
        } else if (firebaseError.contains("no user record")) {
            return "Aucun compte trouvé avec cet email";
        } else if (firebaseError.contains("network error")) {
            return "Erreur de connexion. Vérifiez votre internet";
        } else if (firebaseError.contains("weak password")) {
            return "Le mot de passe doit contenir au moins 6 caractères";
        } else if (firebaseError.contains("badly formatted")) {
            return "Format d'email invalide";
        }

        return "Erreur: " + firebaseError;
    }
}
