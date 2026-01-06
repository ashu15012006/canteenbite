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

import com.ashu.canteen.R;
import com.ashu.canteen.adapters.CartAdapter;
import com.ashu.canteen.model.CartItem;
import com.ashu.canteen.model.FoodItem;
import com.ashu.canteen.database.CartManager;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.List;

public class CartFragment extends Fragment {
    private RecyclerView recyclerViewCart;
    private CartAdapter cartAdapter;
    private List<CartItem> cartItems;
    private TextView textViewSubtotal, textViewDeliveryFee, textViewTotal;
    private MaterialButton buttonCheckout;
    private CartManager cartManager;
    private ListenerRegistration cartListener;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        cartManager = CartManager.getInstance(requireContext());
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_cart, container, false);

        // Initialize views
        recyclerViewCart = view.findViewById(R.id.recyclerViewCart);
        textViewSubtotal = view.findViewById(R.id.textViewSubtotal);
        textViewDeliveryFee = view.findViewById(R.id.textViewDeliveryFee);
        textViewTotal = view.findViewById(R.id.textViewTotal);
        buttonCheckout = view.findViewById(R.id.buttonCheckout);

        // Setup RecyclerView
        cartItems = new ArrayList<>();
        cartAdapter = new CartAdapter(cartItems, new CartAdapter.OnCartItemClickListener() {
            @Override
            public void onQuantityChanged(CartItem item, int newQuantity) {
                updateItemQuantity(item.getId(), newQuantity);
            }

            @Override
            public void onRemoveItem(CartItem item) {
                removeCartItem(item);
            }
        });

        recyclerViewCart.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerViewCart.setAdapter(cartAdapter);

        // Setup real-time cart updates
        setupCartListener();

        // Setup checkout button
        buttonCheckout.setOnClickListener(v -> {
            if (cartItems.isEmpty()) {
                Toast.makeText(getContext(), "Your cart is empty", Toast.LENGTH_SHORT).show();
                return;
            }

            // Calculate current subtotal
            double currentSubtotal = 0;
            for (CartItem item : cartItems) {
                currentSubtotal += item.getPrice() * item.getQuantity();
            }

            // Navigate to checkout fragment
            CheckoutFragment checkoutFragment = new CheckoutFragment(cartItems, currentSubtotal);
            requireActivity().getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, checkoutFragment)
                .addToBackStack(null)
                .commit();
        });

        return view;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (cartListener != null) {
            cartListener.remove();
        }
    }

    private void setupCartListener() {
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        
        cartListener = FirebaseFirestore.getInstance()
            .collection("cart")
            .whereEqualTo("userId", userId)
            .addSnapshotListener((snapshots, e) -> {
                if (e != null) {
                    Toast.makeText(getContext(), "Error loading cart: " + e.getMessage(), 
                        Toast.LENGTH_SHORT).show();
                    return;
                }

                if (snapshots != null) {
                    cartItems.clear();
                    for (DocumentSnapshot doc : snapshots.getDocuments()) {
                        try {
                            String id = doc.getId();
                            String userId1 = doc.getString("userId");
                            FoodItem foodItem = doc.get("foodItem", FoodItem.class);
                            int quantity = doc.getLong("quantity").intValue();
                            long timestamp = doc.getLong("timestamp");

                            CartItem item = new CartItem(userId1, foodItem, quantity);
                            item.setId(id);
                            item.setTimestamp(timestamp);
                            cartItems.add(item);
                        } catch (Exception ex) {
                            Toast.makeText(getContext(), "Error parsing cart item: " + ex.getMessage(), 
                                Toast.LENGTH_SHORT).show();
                        }
                    }
                    cartAdapter.notifyDataSetChanged();
                    calculateSubtotal();
                }
            });
    }

    private void updateItemQuantity(String cartItemId, int newQuantity) {
        cartManager.updateCartItemQuantity(
            cartItemId,
            newQuantity,
            aVoid -> {
                Toast.makeText(getContext(), "Cart updated", Toast.LENGTH_SHORT).show();
            },
            e -> {
                Toast.makeText(getContext(), "Failed to update cart: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        );
    }

    private void removeCartItem(CartItem item) {
        cartManager.removeFromCart(
            item.getId(),
            aVoid -> {
                cartItems.remove(item);
                cartAdapter.notifyDataSetChanged();
                calculateSubtotal();
            },
            e -> {
                Toast.makeText(getContext(), "Failed to remove item: " + e.getMessage(), 
                    Toast.LENGTH_SHORT).show();
            }
        );
    }

    private void calculateSubtotal() {
        double subtotal = 0;
        for (CartItem item : cartItems) {
            subtotal += item.getPrice() * item.getQuantity();
        }
        
        // Update TextViews
        textViewSubtotal.setText(String.format("₹%.2f", subtotal));
        
        // Add delivery fee if cart is not empty
        double deliveryFee = cartItems.isEmpty() ? 0 : 00.0;
        textViewDeliveryFee.setText(String.format("₹%.2f", deliveryFee));
        
        // Calculate and display total
        double total = subtotal + deliveryFee;
        textViewTotal.setText(String.format("₹%.2f", total));
    }
} 