package com.ashu.canteen.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.ashu.canteen.R;
import com.ashu.canteen.adapters.OrdersAdapter;
import com.ashu.canteen.model.Order;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentChange;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;

public class OrdersFragment extends Fragment {
    private RecyclerView recyclerView;
    private OrdersAdapter adapter;
    private LinearLayout emptyStateLayout;
    private ListenerRegistration ordersListener;
    private List<Order> ordersList;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_orders, container, false);

        recyclerView = view.findViewById(R.id.recyclerViewOrders);
        emptyStateLayout = view.findViewById(R.id.emptyStateLayout);

        // Initialize orders list
        ordersList = new ArrayList<>();

        // Setup RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new OrdersAdapter();
        recyclerView.setAdapter(adapter);

        // Start listening for orders
        setupOrdersListener();

        return view;
    }

    private void setupOrdersListener() {
        try {
            String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
            FirebaseFirestore db = FirebaseFirestore.getInstance();

            // Query orders collection for current user's orders
            Query query = db.collection("orders")
                    .whereEqualTo("userId", userId);

            // Setup real-time listener
            ordersListener = query.addSnapshotListener((snapshots, error) -> {
                if (error != null) {
                    Toast.makeText(getContext(), "Error loading orders: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                    updateEmptyView();
                    return;
                }

                if (snapshots == null || snapshots.isEmpty()) {
                    ordersList.clear();
                    adapter.updateOrders(ordersList);
                    updateEmptyView();
                    return;
                }

                // Clear existing orders when getting a new snapshot
                ordersList.clear();

                // Process all documents
                snapshots.getDocuments().forEach(doc -> {
                    Order order = doc.toObject(Order.class);
                    if (order != null) {
                        order.setId(doc.getId());
                        ordersList.add(order);
                    }
                });

                // Update adapter with the final list
                adapter.updateOrders(ordersList);
                
                // Update empty view visibility
                updateEmptyView();
            });
        } catch (Exception e) {
            Toast.makeText(getContext(), "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            updateEmptyView();
        }
    }

    private void updateEmptyView() {
        if (getContext() == null) return;
        
        if (ordersList.isEmpty()) {
            recyclerView.setVisibility(View.GONE);
            emptyStateLayout.setVisibility(View.VISIBLE);
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            emptyStateLayout.setVisibility(View.GONE);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // Remove the listener when the fragment is destroyed
        if (ordersListener != null) {
            ordersListener.remove();
        }
    }
} 