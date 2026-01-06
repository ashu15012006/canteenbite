package com.ashu.canteen.adapters;

import android.app.AlertDialog;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.ashu.canteen.R;
import com.ashu.canteen.model.Order;
import com.ashu.canteen.model.CartItem;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class AdminOrderAdapter extends RecyclerView.Adapter<AdminOrderAdapter.OrderViewHolder> {
    private final List<Order> orderList;
    private final OrderStatusUpdateListener listener;
    private final SimpleDateFormat dateFormat;

    public interface OrderStatusUpdateListener {
        void onOrderStatusUpdate(String orderId, String newStatus);
    }

    public AdminOrderAdapter(List<Order> orderList, OrderStatusUpdateListener listener) {
        this.orderList = orderList;
        this.listener = listener;
        this.dateFormat = new SimpleDateFormat("MMM dd, yyyy hh:mm a", Locale.getDefault());
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_admin_order, parent, false);
        return new OrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        try {
            Order order = orderList.get(position);
            
            // Set order details with null checks
            if (holder.textOrderId != null) {
                holder.textOrderId.setText("Order #" + order.getId());
            }
            
            if (holder.textOrderTime != null && order.getOrderTime() != null) {
                holder.textOrderTime.setText(dateFormat.format(order.getOrderTime()));
            }
            
            if (holder.textCustomerName != null) {
                String customerInfo = "Customer: " + (order.getCustomerName() != null ? order.getCustomerName() : "N/A");
                if (order.getCustomerPhone() != null) {
                    customerInfo += "\nPhone: " + order.getCustomerPhone();
                }
                holder.textCustomerName.setText(customerInfo);
            }
            
            if (holder.textCustomerEmail != null && order.getSpecialInstructions() != null) {
                holder.textCustomerEmail.setText("Instructions: " + order.getSpecialInstructions());
            }
            
            if (holder.textTotalAmount != null) {
                holder.textTotalAmount.setText(String.format("₹%.2f", order.getTotalAmount()));
            }
            
            if (holder.textCurrentStatus != null && order.getStatus() != null) {
                holder.textCurrentStatus.setText("Status: " + order.getStatus().toUpperCase());
            }

            // Handle spinner
            if (holder.spinnerStatus != null) {
                // Remove previous listener to prevent multiple calls
                holder.spinnerStatus.setOnItemSelectedListener(null);
                
                // Set up spinner adapter
                ArrayAdapter<String> adapter = new ArrayAdapter<>(
                    holder.itemView.getContext(),
                    android.R.layout.simple_spinner_item,
                    holder.itemView.getContext().getResources().getStringArray(R.array.order_statuses)
                );
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                holder.spinnerStatus.setAdapter(adapter);
                
                // Set current status
                String currentStatus = order.getStatus();
                final int initialPosition;
                switch (currentStatus.toLowerCase()) {
                    case "pending":
                        initialPosition = 0;
                        break;
                    case "ready":
                        initialPosition = 1;
                        break;
                    case "delivered":
                        initialPosition = 2;
                        holder.spinnerStatus.setEnabled(false); // Disable spinner for delivered orders
                        break;
                    case "cancelled":
                        initialPosition = 3;
                        holder.spinnerStatus.setEnabled(false); // Disable spinner for cancelled orders
                        break;
                    default:
                        initialPosition = 0;
                        break;
                }
                holder.spinnerStatus.setSelection(initialPosition);
                
                // Handle status change
                holder.spinnerStatus.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                    private boolean isFirstSelection = true;

                    @Override
                    public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                        if (isFirstSelection) {
                            isFirstSelection = false;
                            return;
                        }

                        String newStatus = parent.getItemAtPosition(position).toString().toLowerCase();
                        String currentStatus = order.getStatus().toLowerCase();

                        // Prevent changing status if order is delivered or cancelled
                        if (currentStatus.equals("delivered") || currentStatus.equals("cancelled")) {
                            Toast.makeText(parent.getContext(), 
                                "Cannot change status of " + currentStatus + " orders", 
                                Toast.LENGTH_SHORT).show();
                            holder.spinnerStatus.setSelection(initialPosition);
                            return;
                        }

                        // Show confirmation dialog for status change
                        new AlertDialog.Builder(parent.getContext())
                                .setTitle("Change Order Status")
                                .setMessage("Are you sure you want to change the order status to " + newStatus + "?")
                                .setPositiveButton("Yes", (dialog, which) -> {
                                    if (listener != null) {
                                        listener.onOrderStatusUpdate(order.getId(), newStatus);
                                    }
                                })
                                .setNegativeButton("No", (dialog, which) -> {
                                    holder.spinnerStatus.setSelection(initialPosition);
                                })
                                .show();
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {
                        // Do nothing
                    }
                });
            }

            // Set up items recycler view if available
            if (holder.recyclerViewItems != null && order.getItems() != null) {
                holder.recyclerViewItems.setLayoutManager(new LinearLayoutManager(holder.itemView.getContext()));
                OrderItemAdapter itemAdapter = new OrderItemAdapter(order.getItems());
                holder.recyclerViewItems.setAdapter(itemAdapter);
            }
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public int getItemCount() {
        return orderList.size();
    }

    static class OrderViewHolder extends RecyclerView.ViewHolder {
        TextView textOrderId;
        TextView textOrderTime;
        TextView textCustomerName;
        TextView textCustomerEmail;
        TextView textTotalAmount;
        TextView textCurrentStatus;
        RecyclerView recyclerViewItems;
        Spinner spinnerStatus;

        OrderViewHolder(View itemView) {
            super(itemView);
            try {
                textOrderId = itemView.findViewById(R.id.textOrderId);
                textOrderTime = itemView.findViewById(R.id.textOrderTime);
                textCustomerName = itemView.findViewById(R.id.textCustomerName);
                textCustomerEmail = itemView.findViewById(R.id.textCustomerEmail);
                textTotalAmount = itemView.findViewById(R.id.textTotalAmount);
                textCurrentStatus = itemView.findViewById(R.id.textCurrentStatus);
                recyclerViewItems = itemView.findViewById(R.id.recyclerViewItems);
                spinnerStatus = itemView.findViewById(R.id.spinnerStatus);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
} 