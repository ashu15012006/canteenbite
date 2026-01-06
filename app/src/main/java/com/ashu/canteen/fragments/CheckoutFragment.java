package com.ashu.canteen.fragments;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.ashu.canteen.R;
import com.ashu.canteen.model.CartItem;
import com.ashu.canteen.model.Order;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.WriteBatch;
import com.google.firebase.firestore.DocumentSnapshot;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class CheckoutFragment extends Fragment {
    private TextView textViewSubtotal;
    private TextView textViewTax;
    private TextView textViewTotal;
    private RadioGroup radioGroupPayment;
    private EditText editTextInstructions;
    private MaterialButton buttonPlaceOrder;
    private List<CartItem> cartItems;
    private double subtotal;

    public CheckoutFragment(List<CartItem> cartItems, double subtotal) {
        this.cartItems = new ArrayList<>(cartItems);
        this.subtotal = subtotal;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_checkout, container, false);

        // Initialize views
        textViewSubtotal = view.findViewById(R.id.textViewSubtotal);
        textViewTax = view.findViewById(R.id.textViewTax);
        textViewTotal = view.findViewById(R.id.textViewTotal);
        radioGroupPayment = view.findViewById(R.id.radioGroupPayment);
        editTextInstructions = view.findViewById(R.id.editTextInstructions);
        buttonPlaceOrder = view.findViewById(R.id.buttonPlaceOrder);

        // Calculate and display amounts
        calculateAmounts();

        // Setup place order button
        buttonPlaceOrder.setOnClickListener(v -> placeOrder());

        return view;
    }

    private void calculateAmounts() {
        // Calculate tax (5% of subtotal)
        double tax = subtotal * 0.05;
        double total = subtotal + tax;

        // Update TextViews
        textViewSubtotal.setText(String.format("₹%.2f", subtotal));
        textViewTax.setText(String.format("₹%.2f", tax));
        textViewTotal.setText(String.format("₹%.2f", total));
    }

    private void placeOrder() {
        // Get selected payment method
        int selectedId = radioGroupPayment.getCheckedRadioButtonId();
        if (selectedId == -1) {
            Toast.makeText(getContext(), "Please select a payment method", Toast.LENGTH_SHORT).show();
            return;
        }

        RadioButton radioButton = radioGroupPayment.findViewById(selectedId);
        String paymentMethod = radioButton.getText().toString();

        // Get special instructions
        String specialInstructions = editTextInstructions.getText().toString().trim();

        // Get current user details
        FirebaseAuth auth = FirebaseAuth.getInstance();
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        String userId = auth.getCurrentUser().getUid();

        // Get user details from Firestore
        db.collection("users").document(userId)
            .get()
            .addOnSuccessListener(documentSnapshot -> {
                if (documentSnapshot.exists()) {
                    String customerName = documentSnapshot.getString("name");
                    String customerPhone = documentSnapshot.getString("phone");

                    // Create order object with customer details
                    Order order = new Order(
                        userId,
                        customerName,
                        customerPhone,
                        cartItems,
                        subtotal + (subtotal * 0.05), // Total with tax
                        "pending" // Use lowercase for consistency
                    );
                    order.setPaymentMethod(paymentMethod);
                    order.setSpecialInstructions(specialInstructions);
                    order.setOrderTime(new Date());

                    Log.d("CheckoutFragment", "Placing new order: " + order.toString());

                    // Save order to Firebase
                    db.collection("orders")
                        .add(order)
                        .addOnSuccessListener(documentReference -> {
                            Log.d("CheckoutFragment", "Order placed successfully with ID: " + documentReference.getId());
                            // Clear cart after successful order
                            clearCart();
                            
                            // Show success message
                            Toast.makeText(getContext(), "Order placed successfully!", Toast.LENGTH_SHORT).show();
                            
                            // Navigate to orders fragment
                            requireActivity().getSupportFragmentManager()
                                .beginTransaction()
                                .replace(R.id.fragmentContainer, new OrdersFragment())
                                .commit();
                        })
                        .addOnFailureListener(e -> {
                            Log.e("CheckoutFragment", "Failed to place order", e);
                            Toast.makeText(getContext(), "Failed to place order: " + e.getMessage(), 
                                Toast.LENGTH_SHORT).show();
                        });
                } else {
                    Toast.makeText(getContext(), "User details not found", Toast.LENGTH_SHORT).show();
                }
            })
            .addOnFailureListener(e -> {
                Log.e("CheckoutFragment", "Error getting user details", e);
                Toast.makeText(getContext(), "Error getting user details: " + e.getMessage(), 
                    Toast.LENGTH_SHORT).show();
            });
    }

    private void clearCart() {
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        
        db.collection("cart")
            .whereEqualTo("userId", userId)
            .get()
            .addOnSuccessListener(queryDocumentSnapshots -> {
                WriteBatch batch = db.batch();
                for (DocumentSnapshot document : queryDocumentSnapshots) {
                    batch.delete(document.getReference());
                }
                batch.commit();
            });
    }
} 