package com.ashu.canteen.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.ashu.canteen.LoginActivity;
import com.ashu.canteen.R;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;

public class AdminActivity extends AppCompatActivity {
    private DrawerLayout drawerLayout;
    private MaterialButton ordersButton;
    private MaterialButton addFoodButton;
    private MaterialButton logoutButton;
    private ImageView menuIcon;
    private ImageView profileIcon;
    private TextView adminNameText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        // Initialize views
        drawerLayout = findViewById(R.id.drawerLayout);
        ordersButton = findViewById(R.id.ordersButton);
        addFoodButton = findViewById(R.id.addFoodButton);
        logoutButton = findViewById(R.id.logoutButton);
        menuIcon = findViewById(R.id.menuIcon);
        profileIcon = findViewById(R.id.profileIcon);
        adminNameText = findViewById(R.id.adminNameText);

        // Set up click listeners
        menuIcon.setOnClickListener(v -> drawerLayout.openDrawer(GravityCompat.START));

        ordersButton.setOnClickListener(v -> {
            drawerLayout.closeDrawer(GravityCompat.START);
            startActivity(new Intent(AdminActivity.this, OrdersActivity.class));
        });

        addFoodButton.setOnClickListener(v -> {
            drawerLayout.closeDrawer(GravityCompat.START);
            startActivity(new Intent(AdminActivity.this, AddFoodActivity.class));
        });

        logoutButton.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            startActivity(new Intent(AdminActivity.this, LoginActivity.class));
            finish();
        });

        // Set admin name
        String adminName = FirebaseAuth.getInstance().getCurrentUser() != null ? 
            FirebaseAuth.getInstance().getCurrentUser().getDisplayName() : "Admin";
        adminNameText.setText(adminName);
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }
} 