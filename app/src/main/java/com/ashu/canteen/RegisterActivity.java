package com.ashu.canteen;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.ashu.canteen.database.FirebaseHelper;
import com.ashu.canteen.model.User;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class RegisterActivity extends AppCompatActivity {

    private static final String TAG = "RegisterActivity";
    private EditText editTextFullName;
    private EditText editTextEmail;
    private EditText editTextPhone;
    private EditText editTextPassword;
    private EditText editTextConfirmPassword;
    private Button buttonRegister;
    private TextView textViewHaveAccount;
    private ProgressBar progressBar;
    private FirebaseAuth firebaseAuth;
    private FirebaseHelper firebaseHelper;
    private FirebaseFirestore firestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        try {
            // Initialize Firebase
            firebaseAuth = FirebaseAuth.getInstance();
            firestore = FirebaseFirestore.getInstance();
            firebaseHelper = FirebaseHelper.getInstance(this);

            // Initialize views
            editTextFullName = findViewById(R.id.editTextFullName);
            editTextEmail = findViewById(R.id.editTextEmail);
            editTextPhone = findViewById(R.id.editTextPhone);
            editTextPassword = findViewById(R.id.editTextPassword);
            editTextConfirmPassword = findViewById(R.id.editTextConfirmPassword);
            buttonRegister = findViewById(R.id.buttonRegister);
            textViewHaveAccount = findViewById(R.id.textViewHaveAccount);
            progressBar = findViewById(R.id.progressBar);

            // Set click listeners
            buttonRegister.setOnClickListener(v -> registerUser());
            textViewHaveAccount.setOnClickListener(v -> {
                Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
                startActivity(intent);
                finish();
            });
        } catch (Exception e) {
            Log.e(TAG, "Initialization error: " + e.getMessage());
            Toast.makeText(this, "App initialization failed. Please try again later.", Toast.LENGTH_LONG).show();
        }
    }

    private void registerUser() {
        try {
            // Get input values
            String fullName = editTextFullName.getText().toString().trim();
            String email = editTextEmail.getText().toString().trim();
            String phone = editTextPhone.getText().toString().trim();
            String password = editTextPassword.getText().toString().trim();
            String confirmPassword = editTextConfirmPassword.getText().toString().trim();

            // Validate input
            if (TextUtils.isEmpty(fullName)) {
                editTextFullName.setError("Full name is required");
                editTextFullName.requestFocus();
                return;
            }

            if (TextUtils.isEmpty(email)) {
                editTextEmail.setError("Email is required");
                editTextEmail.requestFocus();
                return;
            }

            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                editTextEmail.setError("Please enter a valid email");
                editTextEmail.requestFocus();
                return;
            }

            if (TextUtils.isEmpty(phone)) {
                editTextPhone.setError("Phone number is required");
                editTextPhone.requestFocus();
                return;
            }

            if (TextUtils.isEmpty(password)) {
                editTextPassword.setError("Password is required");
                editTextPassword.requestFocus();
                return;
            }

            if (password.length() < 6) {
                editTextPassword.setError("Password must be at least 6 characters");
                editTextPassword.requestFocus();
                return;
            }

            if (TextUtils.isEmpty(confirmPassword)) {
                editTextConfirmPassword.setError("Please confirm your password");
                editTextConfirmPassword.requestFocus();
                return;
            }

            if (!password.equals(confirmPassword)) {
                editTextConfirmPassword.setError("Passwords do not match");
                editTextConfirmPassword.requestFocus();
                return;
            }

            // Disable the register button and show progress
            buttonRegister.setEnabled(false);
            progressBar.setVisibility(View.VISIBLE);

            // Create user with email and password
            firebaseAuth.createUserWithEmailAndPassword(email, password)
                    .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                        @Override
                        public void onComplete(@NonNull Task<AuthResult> task) {
                            if (task.isSuccessful()) {
                                FirebaseUser firebaseUser = firebaseAuth.getCurrentUser();
                                
                                if (firebaseUser != null) {
                                    // Create user object
                                    User user = new User(firebaseUser.getUid(), fullName, email, phone, "user", "");
                                    
                                    // Save user data to Firestore
                                    firebaseHelper.addUser(user)
                                            .addOnSuccessListener(aVoid -> {
                                                progressBar.setVisibility(View.GONE);
                                                Log.d(TAG, "User registration successful");
                                                Toast.makeText(RegisterActivity.this, "Registration successful", Toast.LENGTH_SHORT).show();
                                                
                                                // Start MainActivity and clear the activity stack
                                                Intent intent = new Intent(RegisterActivity.this, MainActivity.class);
                                                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                                startActivity(intent);
                                                finish();
                                            })
                                            .addOnFailureListener(e -> {
                                                progressBar.setVisibility(View.GONE);
                                                buttonRegister.setEnabled(true);
                                                Log.e(TAG, "Failed to save user data: " + e.getMessage());
                                                Toast.makeText(RegisterActivity.this, "Failed to save user data. Please try again.", Toast.LENGTH_SHORT).show();
                                                // Delete the Firebase Auth user since Firestore save failed
                                                firebaseUser.delete();
                                            });
                                } else {
                                    progressBar.setVisibility(View.GONE);
                                    buttonRegister.setEnabled(true);
                                    Log.e(TAG, "FirebaseUser is null after successful registration");
                                    Toast.makeText(RegisterActivity.this, "Registration failed: User object is null", Toast.LENGTH_SHORT).show();
                                }
                            } else {
                                progressBar.setVisibility(View.GONE);
                                buttonRegister.setEnabled(true);
                                String errorMessage = "Registration failed";
                                if (task.getException() instanceof FirebaseAuthException) {
                                    FirebaseAuthException e = (FirebaseAuthException) task.getException();
                                    errorMessage = e.getMessage();
                                    Log.e(TAG, "Firebase Auth Error: " + e.getMessage());
                                }
                                Toast.makeText(RegisterActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
                            }
                        }
                    });
        } catch (Exception e) {
            progressBar.setVisibility(View.GONE);
            buttonRegister.setEnabled(true);
            Log.e(TAG, "Registration error: " + e.getMessage());
            Toast.makeText(this, "Registration failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
} 