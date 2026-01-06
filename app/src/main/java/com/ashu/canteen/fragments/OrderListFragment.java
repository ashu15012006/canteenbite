package com.ashu.canteen.fragments;

import android.os.Bundle;
import android.util.Log;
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
import com.ashu.canteen.adapters.AdminOrderAdapter;
import com.ashu.canteen.model.Order;
import com.ashu.canteen.model.CartItem;
import com.ashu.canteen.model.FoodItem;
import com.google.firebase.firestore.DocumentChange;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class OrderListFragment extends Fragment implements AdminOrderAdapter.OrderStatusUpdateListener {
    private static final String TAG = "OrderListFragment";
    private static final String ARG_STATUS = "status";

    private RecyclerView recyclerView;
    private TextView textNoOrders;
    private AdminOrderAdapter adapter;
    private FirebaseFirestore db;
    private List<Order> orderList;
    private String status;
    private ListenerRegistration snapshotListener;

    public static OrderListFragment newInstance(String status) {
        OrderListFragment fragment = new OrderListFragment();
        Bundle args = new Bundle();
        args.putString(ARG_STATUS, status);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            status = getArguments().getString(ARG_STATUS);
        }
        db = FirebaseFirestore.getInstance();
        orderList = new ArrayList<>();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_order_list, container, false);

        try {
            recyclerView = view.findViewById(R.id.recyclerViewOrders);
            textNoOrders = view.findViewById(R.id.textNoOrders);
            
            // Setup RecyclerView
            recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
            adapter = new AdminOrderAdapter(orderList, this);
            recyclerView.setAdapter(adapter);

            // Start listening for orders
            listenToOrders();

        } catch (Exception e) {
            Log.e(TAG, "Error in onCreateView: " + e.getMessage());
            showError("Error setting up the view");
        }

        return view;
    }

    private void listenToOrders() {
        try {
            if (status == null) {
                Log.e(TAG, "Status is null");
                showError("Invalid status");
                return;
            }

            // Remove any existing listener
            removeListener();

            // Clear existing orders
            orderList.clear();
            adapter.notifyDataSetChanged();
            updateEmptyView();

            // Convert status to lowercase for consistent comparison
            String currentStatus = status.toLowerCase();
            Log.d(TAG, "Setting up listener for status: " + currentStatus);

            // Create query based on status
            Query query = db.collection("orders");
            
            // Only add status filter if it's not "all"
            if (!currentStatus.equals("all")) {
                query = query.whereEqualTo("status", currentStatus);
            }

            // Setup real-time listener
            snapshotListener = query.addSnapshotListener((snapshots, error) -> {
                if (error != null) {
                    Log.e(TAG, "Listen failed: " + error.getMessage());
                    showError("Error loading orders: " + error.getMessage());
                    return;
                }

                if (snapshots == null) {
                    Log.d(TAG, "No snapshots available");
                    return;
                }

                try {
                    // Process all document changes
                    for (DocumentChange dc : snapshots.getDocumentChanges()) {
                        switch (dc.getType()) {
                            case ADDED:
                                processAddedOrder(dc);
                                break;
                            case MODIFIED:
                                processModifiedOrder(dc);
                                break;
                            case REMOVED:
                                processRemovedOrder(dc.getDocument().getId());
                                break;
                        }
                    }
                    
                    // Update UI
                    adapter.notifyDataSetChanged();
                    updateEmptyView();
                    
                } catch (Exception e) {
                    Log.e(TAG, "Error processing changes: " + e.getMessage());
                    e.printStackTrace();
                }
            });

        } catch (Exception e) {
            Log.e(TAG, "Error in listenToOrders: ", e);
            e.printStackTrace();
            showError("Error: " + e.getMessage());
        }
    }

    private void processAddedOrder(DocumentChange dc) {
        try {
            Order order = dc.getDocument().toObject(Order.class);
            if (order != null) {
                order.setId(dc.getDocument().getId());
                if (order.getStatus() != null && order.getStatus().equalsIgnoreCase(status)) {
                    orderList.add(0, order);
                    Log.d(TAG, "Added new order: " + order.getId());
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error processing added order: " + e.getMessage());
        }
    }

    private void processModifiedOrder(DocumentChange dc) {
        try {
            Order order = dc.getDocument().toObject(Order.class);
            if (order != null) {
                order.setId(dc.getDocument().getId());
                int existingIndex = findOrderIndex(order.getId());

                if (existingIndex != -1) {
                    // Order exists in our list
                    if (order.getStatus() != null && order.getStatus().equalsIgnoreCase(status)) {
                        // Update the existing order
                        orderList.set(existingIndex, order);
                        Log.d(TAG, "Updated order: " + order.getId());
                    } else {
                        // Remove if status no longer matches
                        orderList.remove(existingIndex);
                        Log.d(TAG, "Removed order due to status change: " + order.getId());
                    }
                } else if (order.getStatus() != null && order.getStatus().equalsIgnoreCase(status)) {
                    // Add if status matches and order wasn't in list
                    orderList.add(0, order);
                    Log.d(TAG, "Added modified order: " + order.getId());
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error processing modified order: " + e.getMessage());
        }
    }

    private void processRemovedOrder(String orderId) {
        try {
            int index = findOrderIndex(orderId);
            if (index != -1) {
                orderList.remove(index);
                Log.d(TAG, "Removed order: " + orderId);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error processing removed order: " + e.getMessage());
        }
    }

    private int findOrderIndex(String orderId) {
        for (int i = 0; i < orderList.size(); i++) {
            if (orderList.get(i).getId().equals(orderId)) {
                return i;
            }
        }
        return -1;
    }

    private void updateEmptyView() {
        if (getActivity() == null) return;
        
        getActivity().runOnUiThread(() -> {
            try {
                if (orderList.isEmpty()) {
                    textNoOrders.setVisibility(View.VISIBLE);
                    recyclerView.setVisibility(View.GONE);
                } else {
                    textNoOrders.setVisibility(View.GONE);
                    recyclerView.setVisibility(View.VISIBLE);
                }
            } catch (Exception e) {
                Log.e(TAG, "Error updating empty view: " + e.getMessage());
            }
        });
    }

    private void showError(String message) {
        if (getActivity() == null) return;
        
        getActivity().runOnUiThread(() -> {
            try {
                Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
            } catch (Exception e) {
                Log.e(TAG, "Error showing error message: " + e.getMessage());
            }
        });
    }

    private void removeListener() {
        if (snapshotListener != null) {
            snapshotListener.remove();
            snapshotListener = null;
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        removeListener();
    }

    @Override
    public void onOrderStatusUpdate(String orderId, String newStatus) {
        if (db == null) return;
        
        // Convert status to lowercase for consistency
        final String finalStatus = newStatus.toLowerCase();
        
        db.collection("orders")
                .document(orderId)
                .update("status", finalStatus)
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "Order status updated successfully from " + status + " to " + finalStatus);
                    // Order will automatically move to correct section due to Firestore listeners
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error updating order status", e);
                    showError("Failed to update order status");
                });
    }
} 