package com.ashu.canteen;

import android.app.Application;
import android.util.Log;

import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;

public class CanteenApplication extends Application {
    private static final String TAG = "CanteenApplication";

    @Override
    public void onCreate() {
        super.onCreate();
        try {
            // Initialize Firebase
            if (FirebaseApp.getApps(this).isEmpty()) {
                FirebaseApp.initializeApp(this);
                Log.d(TAG, "Firebase initialized successfully");
                
                // Initialize Firebase services
                FirebaseAuth.getInstance();
                FirebaseFirestore.getInstance();
                FirebaseStorage.getInstance();
                
                Log.d(TAG, "All Firebase services initialized successfully");
            } else {
                Log.d(TAG, "Firebase already initialized");
            }
        } catch (Exception e) {
            Log.e(TAG, "Error initializing Firebase: " + e.getMessage());
            e.printStackTrace();
        }
    }
} 