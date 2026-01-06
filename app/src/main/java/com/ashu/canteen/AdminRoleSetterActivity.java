package com.ashu.canteen;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.DocumentSnapshot;

public class AdminRoleSetterActivity extends AppCompatActivity {
    private static final String TAG = "AdminRoleSetter";
    private EditText emailInput;
    private Button setAdminButton;
    private FirebaseFirestore db;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_role_setter);

        db = FirebaseFirestore.getInstance();

        emailInput = findViewById(R.id.editTextEmail);
        setAdminButton = findViewById(R.id.buttonSetAdmin);
        progressBar = findViewById(R.id.progressBar);

        setAdminButton.setOnClickListener(v -> setAdminRole());
    }

    private void setAdminRole() {
        String email = emailInput.getText().toString().trim();
        if (TextUtils.isEmpty(email)) {
            emailInput.setError("Email is required");
            return;
        }

        Log.d(TAG, "Attempting to set admin role for email: " + email);
        progressBar.setVisibility(View.VISIBLE);

        // Query Firestore to find user document by email
        db.collection("users")
                .whereEqualTo("email", email.toLowerCase())
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (!queryDocumentSnapshots.isEmpty()) {
                        DocumentSnapshot userDoc = queryDocumentSnapshots.getDocuments().get(0);
                        String userId = userDoc.getId();
                        String currentRole = userDoc.getString("role");
                        
                        Log.d(TAG, "Found user document. ID: " + userId + ", Current role: " + currentRole);

                        // Always set role as lowercase "admin"
                        db.collection("users")
                                .document(userId)
                                .update("role", "admin")
                                .addOnSuccessListener(aVoid -> {
                                    progressBar.setVisibility(View.GONE);
                                    Log.d(TAG, "Successfully updated role to admin for user: " + email);
                                    Toast.makeText(AdminRoleSetterActivity.this,
                                            "Successfully set admin role for: " + email + "\nPlease log out and log back in.",
                                            Toast.LENGTH_LONG).show();
                                })
                                .addOnFailureListener(e -> {
                                    progressBar.setVisibility(View.GONE);
                                    Log.e(TAG, "Error updating role: " + e.getMessage());
                                    Toast.makeText(AdminRoleSetterActivity.this,
                                            "Error setting admin role: " + e.getMessage(),
                                            Toast.LENGTH_LONG).show();
                                });
                    } else {
                        progressBar.setVisibility(View.GONE);
                        Log.e(TAG, "No user found with email: " + email);
                        Toast.makeText(AdminRoleSetterActivity.this,
                                "No user found with email: " + email,
                                Toast.LENGTH_LONG).show();
                    }
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    Log.e(TAG, "Error searching for user: " + e.getMessage());
                    Toast.makeText(AdminRoleSetterActivity.this,
                            "Error searching for user: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }
} 