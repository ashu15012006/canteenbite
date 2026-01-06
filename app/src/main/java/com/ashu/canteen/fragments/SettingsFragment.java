package com.ashu.canteen.fragments;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Switch;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.ashu.canteen.R;

public class SettingsFragment extends Fragment {

    private Switch switchNotifications;
    private Switch switchDarkMode;
    private SharedPreferences sharedPreferences;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_settings, container, false);

        switchNotifications = view.findViewById(R.id.switchNotifications);
        switchDarkMode = view.findViewById(R.id.switchDarkMode);

        sharedPreferences = requireActivity().getSharedPreferences("Settings", 0);
        
        // Load saved settings
        switchNotifications.setChecked(sharedPreferences.getBoolean("notifications", true));
        switchDarkMode.setChecked(sharedPreferences.getBoolean("dark_mode", false));

        // Set up listeners
        switchNotifications.setOnCheckedChangeListener((buttonView, isChecked) -> {
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putBoolean("notifications", isChecked);
            editor.apply();
        });

        switchDarkMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putBoolean("dark_mode", isChecked);
            editor.apply();
            // TODO: Implement dark mode theme change
        });

        return view;
    }
} 