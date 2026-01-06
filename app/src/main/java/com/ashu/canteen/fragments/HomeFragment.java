package com.ashu.canteen.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.ashu.canteen.R;
import com.ashu.canteen.adapters.BannerAdapter;
import com.ashu.canteen.adapters.CategoryAdapter;
import com.ashu.canteen.adapters.PopularFoodAdapter;
import com.ashu.canteen.database.CartManager;
import com.ashu.canteen.model.Banner;
import com.ashu.canteen.model.Category;
import com.ashu.canteen.model.FoodItem;
import com.ashu.canteen.model.MenuItem;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class HomeFragment extends Fragment {

    private ViewPager2 viewPagerBanner;
    private RecyclerView categoriesRecyclerView;
    private RecyclerView popularFoodRecyclerView;
    private TextView welcomeTextView;

    private BannerAdapter bannerAdapter;
    private CategoryAdapter categoryAdapter;
    private PopularFoodAdapter popularFoodAdapter;

    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        // Initialize views
        viewPagerBanner = view.findViewById(R.id.viewPagerBanner);
        categoriesRecyclerView = view.findViewById(R.id.recyclerViewCategories);
        popularFoodRecyclerView = view.findViewById(R.id.recyclerViewPopularFood);
        welcomeTextView = view.findViewById(R.id.welcomeTextView);

        // Initialize Firebase
        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        // Load user name
        loadUserName();

        // Setup adapters
        setupAdapters();

        // Load data
        loadBanners();
        loadCategories();
        loadPopularFood();

        return view;
    }

    private void loadUserName() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            db.collection("users")
                .document(currentUser.getUid())
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String name = documentSnapshot.getString("name");
                        if (name != null && !name.isEmpty()) {
                            welcomeTextView.setText("Welcome, " + name);
                        }
                    }
                })
                .addOnFailureListener(e -> {
                    welcomeTextView.setText("Welcome");
                });
        }
    }

    private void setupAdapters() {
        // Banner adapter
        List<Banner> banners = new ArrayList<>();
        // Add the same image multiple times for the banner
        for (int i = 0; i < 3; i++) {
            banners.add(new Banner("Banner " + (i + 1), "", "", ""));
        }
        bannerAdapter = new BannerAdapter(banners);
        viewPagerBanner.setAdapter(bannerAdapter);

        // Setup Categories
        List<Category> categories = new ArrayList<>();
        categories.add(new Category("maggie_id", "Maggie", R.drawable.ic_maggie));
        categories.add(new Category("drinks_id", "Drinks", R.drawable.ic_drinks));
        categories.add(new Category("dessert_id", "Dessert", R.drawable.ic_dessert));
        categories.add(new Category("pizza_id", "Pizza", R.drawable.ic_pizza));

        categoryAdapter = new CategoryAdapter(categories, category -> {
            MenuFragment menuFragment = new MenuFragment();
            Bundle args = new Bundle();
            args.putString("category", category.getName());
            menuFragment.setArguments(args);
            
            requireActivity().getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragmentContainer, menuFragment)
                    .addToBackStack(null)
                    .commit();
        });
        categoriesRecyclerView.setAdapter(categoryAdapter);

        // Setup Popular Food
        popularFoodAdapter = new PopularFoodAdapter(new ArrayList<>(), new PopularFoodAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(FoodItem foodItem) {
                // Handle food item click
                Toast.makeText(getContext(), foodItem.getName() + " clicked", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onAddToCartClick(FoodItem foodItem) {
                // Add to cart
                addToCart(foodItem);
            }
        });
        popularFoodRecyclerView.setAdapter(popularFoodAdapter);
        popularFoodRecyclerView.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        loadPopularFood();
    }

    private void loadBanners() {
        db.collection("banners")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Banner> banners = new ArrayList<>();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        Banner banner = document.toObject(Banner.class);
                        banners.add(banner);
                    }
                    bannerAdapter.updateBanners(banners);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(getContext(), "Failed to load banners", Toast.LENGTH_SHORT).show();
                });
    }

    private void loadCategories() {
        // Create a list of predefined categories
        List<Category> categories = new ArrayList<>();
        categories.add(new Category("Maggie", R.drawable.ic_maggie));
        categories.add(new Category("Drinks", R.drawable.ic_drinks));
        categories.add(new Category("Desserts", R.drawable.ic_dessert));
        categories.add(new Category("Snacks", R.drawable.ic_snacks));
        categories.add(new Category("Pizza", R.drawable.ic_pizza));
        
        categoryAdapter.updateCategories(categories);
    }

    private void loadPopularFood() {
        // Fetch popular food items from Firebase
        db.collection("menu_items")
                .whereEqualTo("isPopular", true)  // Only get items marked as popular
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<FoodItem> popularItems = new ArrayList<>();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        // Create FoodItem object with the same format as before
                        FoodItem item = new FoodItem(
                            document.getId(),
                            document.getString("name"),
                            document.getString("description"),
                            document.getDouble("price"),
                            document.getString("imageUrl"),  // Get image URL from Firebase
                            document.getString("category")
                        );
                        popularItems.add(item);
                    }
                    // Update the adapter with fetched items
                    popularFoodAdapter.updateItems(popularItems);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(getContext(), "Failed to load popular items: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void addToCart(FoodItem foodItem) {
        CartManager.getInstance(requireContext()).addToCart(
            foodItem,
            documentReference -> {
                Toast.makeText(getContext(), "Added to cart", Toast.LENGTH_SHORT).show();
            },
            e -> {
                Toast.makeText(getContext(), "Failed to add to cart: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        );
    }
} 