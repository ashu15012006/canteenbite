package com.ashu.canteen.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.ashu.canteen.R;
import com.ashu.canteen.activities.AddFoodActivity;
import com.ashu.canteen.adapters.AdminFoodAdapter;
import com.ashu.canteen.interfaces.OnFoodClickListener;
import com.ashu.canteen.models.Food;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class AdminFoodFragment extends Fragment implements OnFoodClickListener {
    private RecyclerView foodRecyclerView;
    private AdminFoodAdapter foodAdapter;
    private List<Food> foodList;
    private FirebaseFirestore db;
    private FloatingActionButton addFoodButton;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_food, container, false);

        // Initialize Firebase
        db = FirebaseFirestore.getInstance();

        // Initialize views
        foodRecyclerView = view.findViewById(R.id.foodRecyclerView);
        addFoodButton = view.findViewById(R.id.addFoodButton);
        
        foodRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        // Initialize list and adapter
        foodList = new ArrayList<>();
        foodAdapter = new AdminFoodAdapter(requireContext(), foodList, this);
        foodRecyclerView.setAdapter(foodAdapter);

        // Set click listener for add button
        addFoodButton.setOnClickListener(v -> showAddFoodDialog());

        // Load food items
        loadFoodItems();

        return view;
    }

    private void loadFoodItems() {
        db.collection("menu_items")  // Changed from "food" to "menu_items" to match your Firebase
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        Toast.makeText(getContext(), "Error loading food items: " + error.getMessage(), 
                            Toast.LENGTH_SHORT).show();
                        return;
                    }

                    foodList.clear();
                    if (value != null) {
                        for (QueryDocumentSnapshot doc : value) {
                            Food food = doc.toObject(Food.class);
                            food.setId(doc.getId());
                            foodList.add(food);
                        }
                        foodAdapter.notifyDataSetChanged();
                    }
                });
    }

    @Override
    public void onFoodClick(Food food) {
        // TODO: Implement food item update
    }

    @Override
    public void onDeleteClick(Food food) {
        // Show confirmation dialog
        new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                .setTitle("Confirm Delete")
                .setMessage("Are you sure you want to delete " + food.getName() + "?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    // Delete the item after confirmation
                    db.collection("menu_items")
                            .document(food.getId())
                            .delete()
                            .addOnSuccessListener(aVoid -> {
                                Toast.makeText(getContext(), "Food item deleted", Toast.LENGTH_SHORT).show();
                            })
                            .addOnFailureListener(e -> {
                                Toast.makeText(getContext(), "Error deleting food item: " + e.getMessage(), 
                                    Toast.LENGTH_SHORT).show();
                            });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showAddFoodDialog() {
        // Launch AddFoodActivity
        Intent intent = new Intent(getActivity(), AddFoodActivity.class);
        startActivity(intent);
    }
} 