package com.ashu.canteen;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.ashu.canteen.database.FirebaseHelper;
import com.ashu.canteen.fragments.AboutFragment;
import com.ashu.canteen.fragments.CartFragment;
import com.ashu.canteen.fragments.HomeFragment;
import com.ashu.canteen.fragments.MenuFragment;
import com.ashu.canteen.fragments.OrdersFragment;
import com.ashu.canteen.fragments.ProfileFragment;
import com.ashu.canteen.fragments.SettingsFragment;
import com.ashu.canteen.model.User;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;

public class MainActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private static final String TAG = "MainActivity";
    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private BottomNavigationView bottomNavigationView;
    private FirebaseHelper firebaseHelper;
    private User currentUser;
    private Toolbar toolbar;
    private String userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        try {
            // Initialize Firebase helper
            firebaseHelper = FirebaseHelper.getInstance(this);
            if (firebaseHelper == null) {
                Log.e(TAG, "FirebaseHelper initialization failed");
                showErrorAndFinish("App initialization failed: Firebase not initialized");
                return;
            }

            // Check if user is logged in
            FirebaseUser firebaseUser = FirebaseAuth.getInstance().getCurrentUser();
            if (firebaseUser == null) {
                Log.d(TAG, "No user logged in, redirecting to login");
                navigateToLogin();
                return;
            }

            // Get user ID from Firebase Auth
            userId = firebaseUser.getUid();
            Log.d(TAG, "User ID: " + userId);

            // Initialize views
            initializeViews();
            if (drawerLayout == null || navigationView == null || bottomNavigationView == null || toolbar == null) {
                Log.e(TAG, "Required views not found in layout");
                showErrorAndFinish("App initialization failed: UI components not found");
                return;
            }

            // Setup navigation
            setupNavigation();

            // Load user data
            loadUserData();

            // Set default fragment
            if (savedInstanceState == null) {
                loadFragment(new HomeFragment());
                navigationView.setCheckedItem(R.id.nav_home);
            }

        } catch (Exception e) {
            Log.e(TAG, "Error in onCreate: " + e.getMessage());
            e.printStackTrace();
            showErrorAndFinish("App initialization failed: " + e.getMessage());
        }
    }

    private void initializeViews() {
        try {
            toolbar = findViewById(R.id.toolbar);
            if (toolbar != null) {
                setSupportActionBar(toolbar);
                if (getSupportActionBar() != null) {
                    getSupportActionBar().setDisplayHomeAsUpEnabled(true);
                    getSupportActionBar().setHomeButtonEnabled(true);
                }
            } else {
                throw new IllegalStateException("Toolbar not found in layout");
            }

            drawerLayout = findViewById(R.id.drawerLayout);
            if (drawerLayout == null) {
                throw new IllegalStateException("DrawerLayout not found in layout");
            }

            navigationView = findViewById(R.id.navigationView);
            if (navigationView == null) {
                throw new IllegalStateException("NavigationView not found in layout");
            }

            bottomNavigationView = findViewById(R.id.bottomNavigationView);
            if (bottomNavigationView == null) {
                throw new IllegalStateException("BottomNavigationView not found in layout");
            }

            Log.d(TAG, "All views initialized successfully");
        } catch (Exception e) {
            Log.e(TAG, "Error initializing views: " + e.getMessage());
            throw e;
        }
    }

    private void setupNavigation() {
        try {
            // Setup drawer toggle
            ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                    this, drawerLayout, toolbar, R.string.app_name, R.string.app_name);
            drawerLayout.addDrawerListener(toggle);
            toggle.syncState();

            // Setup navigation view
            navigationView.setNavigationItemSelectedListener(this);

            // Setup bottom navigation
            bottomNavigationView.setOnNavigationItemSelectedListener(item -> {
                try {
                    int itemId = item.getItemId();
                    Fragment selectedFragment = null;
                    String title = getString(R.string.app_name);

                    if (itemId == R.id.navigation_home) {
                        selectedFragment = new HomeFragment();
                        title = getString(R.string.home);
                        navigationView.setCheckedItem(R.id.nav_home);
                    } else if (itemId == R.id.navigation_menu) {
                        selectedFragment = new MenuFragment();
                        title = getString(R.string.menu);
                        navigationView.setCheckedItem(R.id.nav_menu);
                    } else if (itemId == R.id.navigation_cart) {
                        selectedFragment = new CartFragment();
                        title = getString(R.string.cart);
                        navigationView.setCheckedItem(R.id.nav_cart);
                    } else if (itemId == R.id.navigation_orders) {
                        selectedFragment = new OrdersFragment();
                        title = getString(R.string.orders);
                        navigationView.setCheckedItem(R.id.nav_orders);
                    } else if (itemId == R.id.navigation_profile) {
                        selectedFragment = new ProfileFragment();
                        title = getString(R.string.profile);
                        navigationView.setCheckedItem(R.id.nav_profile);
                    }

                    if (selectedFragment != null) {
                        loadFragment(selectedFragment);
                        setTitle(title);
                        return true;
                    }
                } catch (Exception e) {
                    Log.e(TAG, "Error in bottom navigation: " + e.getMessage());
                }
                return false;
            });

            // Set default fragment
            bottomNavigationView.setSelectedItemId(R.id.navigation_home);
            Log.d(TAG, "Navigation setup completed successfully");
        } catch (Exception e) {
            Log.e(TAG, "Error setting up navigation: " + e.getMessage());
            throw e;
        }
    }

    private void loadUserData() {
        try {
            Task<DocumentSnapshot> userTask = firebaseHelper.getUser(userId);
            if (userTask != null) {
                userTask.addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<DocumentSnapshot> task) {
                        if (task.isSuccessful() && task.getResult() != null) {
                            currentUser = firebaseHelper.documentToUser(task.getResult());
                            updateNavigationHeader();
                        } else {
                            handleUserDataError();
                        }
                    }
                });
            } else {
                handleUserDataError();
            }
        } catch (Exception e) {
            Log.e(TAG, "Error loading user data: " + e.getMessage());
            handleUserDataError();
        }
    }

    private void handleUserDataError() {
        Log.e(TAG, "Failed to load user data");
        Toast.makeText(this, "Failed to load user data", Toast.LENGTH_SHORT).show();
        navigateToLogin();
    }

    private void navigateToLogin() {
        try {
            FirebaseAuth.getInstance().signOut();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        } catch (Exception e) {
            Log.e(TAG, "Error navigating to login: " + e.getMessage());
            finish();
        }
    }

    private void showErrorAndFinish(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
        finish();
    }

    private void updateNavigationHeader() {
        try {
            if (currentUser != null && navigationView != null) {
                View headerView = navigationView.getHeaderView(0);
                if (headerView != null) {
                    TextView textViewUserName = headerView.findViewById(R.id.textViewUserName);
                    TextView textViewUserEmail = headerView.findViewById(R.id.textViewUserEmail);
                    
                    if (textViewUserName != null && textViewUserEmail != null) {
                        textViewUserName.setText(currentUser.getFullName());
                        textViewUserEmail.setText(currentUser.getEmail());
                        Log.d(TAG, "Navigation header updated successfully");
                    } else {
                        Log.e(TAG, "TextViews not found in navigation header");
                    }
                } else {
                    Log.e(TAG, "Header view not found in navigation view");
                }
            } else {
                Log.e(TAG, "User data or navigation view is null");
            }
        } catch (Exception e) {
            Log.e(TAG, "Error updating navigation header: " + e.getMessage());
        }
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        try {
            int itemId = item.getItemId();
            Fragment selectedFragment = null;
            String title = getString(R.string.app_name);

            if (itemId == R.id.nav_home) {
                selectedFragment = new HomeFragment();
                title = getString(R.string.home);
                bottomNavigationView.setSelectedItemId(R.id.navigation_home);
            } else if (itemId == R.id.nav_menu) {
                selectedFragment = new MenuFragment();
                title = getString(R.string.menu);
                bottomNavigationView.setSelectedItemId(R.id.navigation_menu);
            } else if (itemId == R.id.nav_cart) {
                selectedFragment = new CartFragment();
                title = getString(R.string.cart);
                bottomNavigationView.setSelectedItemId(R.id.navigation_cart);
            } else if (itemId == R.id.nav_orders) {
                selectedFragment = new OrdersFragment();
                title = getString(R.string.orders);
                bottomNavigationView.setSelectedItemId(R.id.navigation_orders);
            } else if (itemId == R.id.nav_profile) {
                selectedFragment = new ProfileFragment();
                title = getString(R.string.profile);
                bottomNavigationView.setSelectedItemId(R.id.navigation_profile);
            } else if (itemId == R.id.nav_settings) {
                selectedFragment = new SettingsFragment();
                title = getString(R.string.settings);
            } else if (itemId == R.id.nav_about) {
                selectedFragment = new AboutFragment();
                title = getString(R.string.about);
            }

            if (selectedFragment != null) {
                loadFragment(selectedFragment);
                setTitle(title);
            }

            if (drawerLayout != null) {
                drawerLayout.closeDrawer(GravityCompat.START);
            }
            return true;
        } catch (Exception e) {
            Log.e(TAG, "Error in navigation: " + e.getMessage());
            return false;
        }
    }

    @Override
    public void onBackPressed() {
        try {
            if (drawerLayout != null && drawerLayout.isDrawerOpen(GravityCompat.START)) {
                drawerLayout.closeDrawer(GravityCompat.START);
            } else {
                super.onBackPressed();
            }
        } catch (Exception e) {
            Log.e(TAG, "Error in onBackPressed: " + e.getMessage());
            super.onBackPressed();
        }
    }

    private void loadFragment(Fragment fragment) {
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        transaction.replace(R.id.fragmentContainer, fragment);
        transaction.commit();
    }
} 