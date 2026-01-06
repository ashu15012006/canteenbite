package com.ashu.canteen.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.ashu.canteen.LoginActivity;
import com.ashu.canteen.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.android.material.navigation.NavigationView;

public class ProfileFragment extends Fragment {
    private TextView nameTextView, emailTextView, phoneTextView;
    private EditText nameEditText, phoneEditText;
    private Button editButton, saveButton, logoutButton;
    private View profileInfoLayout, editProfileLayout;
    
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private FirebaseUser currentUser;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        currentUser = mAuth.getCurrentUser();

        // Initialize views
        profileInfoLayout = view.findViewById(R.id.profileInfoLayout);
        editProfileLayout = view.findViewById(R.id.editProfileLayout);
        
        nameTextView = view.findViewById(R.id.nameTextView);
        emailTextView = view.findViewById(R.id.emailTextView);
        phoneTextView = view.findViewById(R.id.phoneTextView);
        
        nameEditText = view.findViewById(R.id.nameEditText);
        phoneEditText = view.findViewById(R.id.phoneEditText);
        
        editButton = view.findViewById(R.id.editButton);
        saveButton = view.findViewById(R.id.saveButton);
        logoutButton = view.findViewById(R.id.logoutButton);

        // Set click listeners
        editButton.setOnClickListener(v -> showEditMode());
        saveButton.setOnClickListener(v -> saveUserDetails());
        logoutButton.setOnClickListener(v -> handleLogout());

        // Load user details
        loadUserProfile();

        return view;
    }

    private void loadUserProfile() {
        if (currentUser != null) {
            // Set email from Firebase Auth
            emailTextView.setText(currentUser.getEmail());

            // Get additional user details from Firestore
            db.collection("users")
                .document(currentUser.getUid())
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String name = documentSnapshot.getString("name");
                        String phone = documentSnapshot.getString("phone");

                        // Set values to TextViews
                        nameTextView.setText(name);
                        phoneTextView.setText(phone);

                        // Set values to EditTexts
                        nameEditText.setText(name);
                        phoneEditText.setText(phone);
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(getContext(), "Error loading profile: " + e.getMessage(), 
                        Toast.LENGTH_SHORT).show();
                });
        }
    }

    private void showEditMode() {
        profileInfoLayout.setVisibility(View.GONE);
        editProfileLayout.setVisibility(View.VISIBLE);
    }

    private void saveUserDetails() {
        if (currentUser == null) return;

        String newName = nameEditText.getText().toString().trim();
        String newPhone = phoneEditText.getText().toString().trim();

        // Validate inputs
        if (newName.isEmpty() || newPhone.isEmpty()) {
            Toast.makeText(getContext(), "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        // Create user data map
        DocumentReference userRef = db.collection("users").document(currentUser.getUid());
        
        userRef.update(
            "name", newName,
            "phone", newPhone
        ).addOnSuccessListener(aVoid -> {
            // Update UI
            nameTextView.setText(newName);
            phoneTextView.setText(newPhone);
            
            // Switch back to display mode
            profileInfoLayout.setVisibility(View.VISIBLE);
            editProfileLayout.setVisibility(View.GONE);
            
            // Update navigation drawer header
            updateNavigationHeader(newName);
            
            Toast.makeText(getContext(), "Profile updated successfully", Toast.LENGTH_SHORT).show();
        }).addOnFailureListener(e -> {
            Toast.makeText(getContext(), "Error updating profile: " + e.getMessage(), 
                Toast.LENGTH_SHORT).show();
        });
    }

    private void updateNavigationHeader(String name) {
        NavigationView navigationView = requireActivity().findViewById(R.id.navigationView);
        if (navigationView != null) {
            View headerView = navigationView.getHeaderView(0);
            if (headerView != null) {
                TextView textViewUserName = headerView.findViewById(R.id.textViewUserName);
                if (textViewUserName != null) {
                    textViewUserName.setText(name);
                }
            }
        }
    }

    private void handleLogout() {
        // Show confirmation dialog
        new AlertDialog.Builder(requireContext())
            .setTitle("Logout")
            .setMessage("Are you sure you want to logout?")
            .setPositiveButton("Yes", (dialog, which) -> {
                // Sign out from Firebase
                mAuth.signOut();
                
                // Navigate to LoginActivity
                Intent intent = new Intent(getActivity(), LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
            })
            .setNegativeButton("No", null)
            .show();
    }
} 