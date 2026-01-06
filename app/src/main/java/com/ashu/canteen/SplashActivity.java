package com.ashu.canteen;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class SplashActivity extends AppCompatActivity {

    private static final String TAG = "SplashActivity";
    private static final long SPLASH_DELAY = 2000; // 2 seconds
    private FirebaseAuth firebaseAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // Initialize Firebase
        firebaseAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Initialize views
        ImageView logoImageView = findViewById(R.id.imageViewLogo);
        TextView appNameTextView = findViewById(R.id.textViewAppName);
        TextView taglineTextView = findViewById(R.id.textViewTagline);

        // Load animations
        Animation fadeIn = AnimationUtils.loadAnimation(this, android.R.anim.fade_in);
        Animation slideUp = AnimationUtils.loadAnimation(this, android.R.anim.slide_in_left);

        // Apply animations
        logoImageView.startAnimation(fadeIn);
        appNameTextView.startAnimation(slideUp);
        taglineTextView.startAnimation(slideUp);

        // Delay and navigate
        new Handler().postDelayed(() -> {
            checkUserAndNavigate();
        }, SPLASH_DELAY);
    }

    private void checkUserAndNavigate() {
        FirebaseUser currentUser = firebaseAuth.getCurrentUser();
        if (currentUser != null) {
            // User is logged in, check their role
            String userId = currentUser.getUid();
            Log.d(TAG, "Checking role for user: " + userId);

            db.collection("users")
                    .document(userId)
                    .get()
                    .addOnSuccessListener(document -> {
                        if (document.exists()) {
                            String role = document.getString("role");
                            Log.d(TAG, "User role: " + role);

                            if (role != null && role.toLowerCase().trim().equals("admin")) {
                                // User is admin
                                Log.d(TAG, "Starting AdminActivity");
                                startActivity(new Intent(SplashActivity.this, AdminActivity.class));
                            } else {
                                // User is not admin
                                Log.d(TAG, "Starting MainActivity");
                                startActivity(new Intent(SplashActivity.this, MainActivity.class));
                            }
                        } else {
                            Log.e(TAG, "User document does not exist");
                            startActivity(new Intent(SplashActivity.this, MainActivity.class));
                        }
                        finish();
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "Error checking user role: " + e.getMessage());
                        Toast.makeText(this, "Error checking user role", Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(SplashActivity.this, MainActivity.class));
                        finish();
                    });
        } else {
            // User is not logged in
            Log.d(TAG, "User not logged in, starting LoginActivity");
            startActivity(new Intent(SplashActivity.this, LoginActivity.class));
            finish();
        }
    }
} 