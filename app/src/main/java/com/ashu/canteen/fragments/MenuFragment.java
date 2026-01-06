package com.ashu.canteen.fragments;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.ashu.canteen.R;
import com.ashu.canteen.adapters.MenuAdapter;
import com.ashu.canteen.database.CartManager;
import com.ashu.canteen.models.Food;
import com.ashu.canteen.model.FoodItem;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class MenuFragment extends Fragment implements MenuAdapter.OnMenuItemClickListener {
    private RecyclerView menuRecyclerView;
    private MenuAdapter menuAdapter;
    private List<Food> foodList;
    private List<Food> filteredFoodList;
    private FirebaseFirestore db;
    private CartManager cartManager;
    private String category;
    private TextInputEditText searchEditText;
    private TextView noResultsText;
    private ProgressBar progressBar;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_menu, container, false);
        
        // Initialize views
        menuRecyclerView = view.findViewById(R.id.menuRecyclerView);
        searchEditText = view.findViewById(R.id.searchEditText);
        noResultsText = view.findViewById(R.id.noResultsText);
        progressBar = view.findViewById(R.id.progressBar);
        
        menuRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        
        foodList = new ArrayList<>();
        filteredFoodList = new ArrayList<>();
        menuAdapter = new MenuAdapter(requireContext(), filteredFoodList);
        menuAdapter.setOnMenuItemClickListener(this);
        menuRecyclerView.setAdapter(menuAdapter);
        
        db = FirebaseFirestore.getInstance();
        cartManager = CartManager.getInstance(requireContext());
        
        // Get category from arguments
        if (getArguments() != null) {
            category = getArguments().getString("category");
        }
        
        // Setup search
        setupSearch();
        
        // Load items
        loadMenuItems();
        
        return view;
    }

    private void setupSearch() {
        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterFoodItems(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void filterFoodItems(String query) {
        filteredFoodList.clear();
        if (query.isEmpty()) {
            filteredFoodList.addAll(foodList);
        } else {
            String lowerQuery = query.toLowerCase();
            for (Food food : foodList) {
                if (food.getName().toLowerCase().contains(lowerQuery)) {
                    filteredFoodList.add(food);
                }
            }
        }
        
        // Show/hide no results text
        noResultsText.setVisibility(filteredFoodList.isEmpty() ? View.VISIBLE : View.GONE);
        
        // Update adapter
        menuAdapter.updateItems(filteredFoodList);
    }

    private void loadMenuItems() {
        progressBar.setVisibility(View.VISIBLE);
        foodList.clear();
        filteredFoodList.clear();
        
        if (category == null || category.isEmpty()) {
            // Load all items
            db.collection("menu_items")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        Food food = document.toObject(Food.class);
                        food.setId(document.getId());
                        foodList.add(food);
                    }
                    filteredFoodList.addAll(foodList);
                    menuAdapter.updateItems(filteredFoodList);
                    progressBar.setVisibility(View.GONE);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(getContext(), "Error loading menu items: " + e.getMessage(), 
                        Toast.LENGTH_SHORT).show();
                    progressBar.setVisibility(View.GONE);
                });
        } else {
            // Load items for specific category
            db.collection("menu_items")
                .whereEqualTo("category", category)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        Food food = document.toObject(Food.class);
                        food.setId(document.getId());
                        foodList.add(food);
                    }
                    filteredFoodList.addAll(foodList);
                    menuAdapter.updateItems(filteredFoodList);
                    progressBar.setVisibility(View.GONE);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(getContext(), "Error loading menu items: " + e.getMessage(), 
                        Toast.LENGTH_SHORT).show();
                    progressBar.setVisibility(View.GONE);
                });
        }
    }

    @Override
    public void onItemClick(Food food) {
        // Handle item click (show details, etc.)
        Toast.makeText(getContext(), food.getName() + " clicked", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onAddToCartClick(Food food) {
        // Convert Food to FoodItem
        FoodItem foodItem = new FoodItem(
            food.getId(),
            food.getName(),
            food.getDescription(),
            food.getPrice(),
            food.getImageUrl(),
            food.getCategory()
        );

        // Add to cart using CartManager with proper callbacks
        cartManager.addToCart(
            foodItem,
            new OnSuccessListener<DocumentReference>() {
                @Override
                public void onSuccess(DocumentReference documentReference) {
                    Toast.makeText(getContext(), "Added to cart", Toast.LENGTH_SHORT).show();
                }
            },
            new OnFailureListener() {
                @Override
                public void onFailure(@NonNull Exception e) {
                    Toast.makeText(getContext(), "Error adding to cart: " + e.getMessage(), 
                        Toast.LENGTH_SHORT).show();
                }
            }
        );
    }
} 