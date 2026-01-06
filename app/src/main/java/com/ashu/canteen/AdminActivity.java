package com.ashu.canteen;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;

import com.ashu.canteen.fragments.AdminOrdersFragment;
import com.ashu.canteen.fragments.AdminFoodFragment;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class AdminActivity extends AppCompatActivity {
    private static final String TAG = "AdminActivity";
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private TextView adminNameText;
    private MaterialButton ordersButton;
    private MaterialButton addFoodButton;
    private MaterialButton logoutButton;
    private DrawerLayout drawerLayout;
    private ImageView menuIcon;
    private ImageView profileIcon;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Check if user is logged in
        if (mAuth.getCurrentUser() == null) {
            Log.e(TAG, "No user logged in, redirecting to login");
            redirectToLogin();
            return;
        }

        // Initialize views
        drawerLayout = findViewById(R.id.drawerLayout);
        adminNameText = findViewById(R.id.adminNameText);
        ordersButton = findViewById(R.id.ordersButton);
        addFoodButton = findViewById(R.id.addFoodButton);
        logoutButton = findViewById(R.id.logoutButton);
        menuIcon = findViewById(R.id.menuIcon);
        profileIcon = findViewById(R.id.profileIcon);

        // Setup toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        menuIcon.setOnClickListener(v -> drawerLayout.openDrawer(GravityCompat.START));

        Log.d(TAG, "AdminActivity started, checking admin role");
        // Check if user is admin before setting up UI
        checkAdminRole();

        // Set up button click listeners
        ordersButton.setOnClickListener(v -> {
            loadFragment(new AdminOrdersFragment());
            ordersButton.setEnabled(false);
            addFoodButton.setEnabled(true);
            drawerLayout.closeDrawer(GravityCompat.START);
        });

        addFoodButton.setOnClickListener(v -> {
            loadFragment(new AdminFoodFragment());
            ordersButton.setEnabled(true);
            addFoodButton.setEnabled(false);
            drawerLayout.closeDrawer(GravityCompat.START);
        });

        logoutButton.setOnClickListener(v -> {
            mAuth.signOut();
            redirectToLogin();
        });
    }

    private void checkAdminRole() {
        if (mAuth.getCurrentUser() == null) {
            Log.e(TAG, "No user logged in, redirecting to login");
            redirectToLogin();
            return;
        }

        String userId = mAuth.getCurrentUser().getUid();
        String userEmail = mAuth.getCurrentUser().getEmail();
        Log.d(TAG, "Checking admin role for user ID: " + userId + ", email: " + userEmail);

        db.collection("users")
                .document(userId)
                .get()
                .addOnSuccessListener(document -> {
                    if (document.exists()) {
                        String role = document.getString("role");
                        String name = document.getString("name");
                        Log.d(TAG, "User document found. Role = " + role + ", name = " + name);
                        
                        if (role == null) {
                            Log.e(TAG, "Role is null, access denied");
                            Toast.makeText(this, "Access denied: No role assigned", Toast.LENGTH_LONG).show();
                            redirectToLogin();
                            return;
                        }

                        // Set name in profile
                        adminNameText.setText(name != null ? name : "Admin");

                        // Convert role to lowercase for consistent comparison
                        role = role.toLowerCase().trim();
                        
                        if (!role.equals("admin")) {
                            Log.e(TAG, "User is not admin (role = " + role + "), redirecting to login");
                            Toast.makeText(this, "This account does not have admin privileges", Toast.LENGTH_LONG).show();
                            redirectToLogin();
                            return;
                        }

                        // If we reach here, user is confirmed admin
                        Log.d(TAG, "Admin role confirmed, loading default fragment");
                        loadFragment(new AdminOrdersFragment());
                        ordersButton.setEnabled(false);
                    } else {
                        Log.e(TAG, "User document not found in Firestore");
                        Toast.makeText(this, "User data not found", Toast.LENGTH_SHORT).show();
                        redirectToLogin();
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error checking role: " + e.getMessage());
                    Toast.makeText(this, "Error verifying admin access: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    redirectToLogin();
                });
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.contentFrame, fragment)
                .commit();
    }

    private void redirectToLogin() {
        Log.d(TAG, "Redirecting to login activity");
        mAuth.signOut();
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            // Prevent going back to previous activities
            moveTaskToBack(true);
        }
    }
} 