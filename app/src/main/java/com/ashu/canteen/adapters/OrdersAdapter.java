package com.ashu.canteen.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.ashu.canteen.R;
import com.ashu.canteen.model.CartItem;
import com.ashu.canteen.model.Order;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class OrdersAdapter extends RecyclerView.Adapter<OrdersAdapter.ViewHolder> {
    private List<Order> orders;
    private SimpleDateFormat dateFormat;

    public OrdersAdapter() {
        this.orders = new ArrayList<>();
        this.dateFormat = new SimpleDateFormat("MMM dd, yyyy hh:mm a", Locale.getDefault());
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_order, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Order order = orders.get(position);
        
        // Set order ID
        holder.orderIdTextView.setText("Order #" + order.getId().substring(0, 8));
        
        // Set order status with color and icon
        holder.orderStatusTextView.setText(order.getStatus());
        switch (order.getStatus()) {
            case "PENDING":
                holder.orderStatusTextView.setTextColor(0xFFFFA500); // Orange
                holder.orderStatusImageView.setImageResource(R.drawable.ic_pending);
                break;
            case "PREPARING":
                holder.orderStatusTextView.setTextColor(0xFF2196F3); // Blue
                holder.orderStatusImageView.setImageResource(R.drawable.ic_preparing);
                break;
            case "READY":
                holder.orderStatusTextView.setTextColor(0xFF4CAF50); // Green
                holder.orderStatusImageView.setImageResource(R.drawable.ic_ready);
                break;
            case "DELIVERED":
                holder.orderStatusTextView.setTextColor(0xFF000000); // Black
                holder.orderStatusImageView.setImageResource(R.drawable.ic_delivered);
                break;
            case "CANCELLED":
                holder.orderStatusTextView.setTextColor(0xFFFF0000); // Red
                holder.orderStatusImageView.setImageResource(R.drawable.ic_cancelled);
                break;
        }

        // Set order items
        StringBuilder itemsText = new StringBuilder();
        for (CartItem item : order.getItems()) {
            if (itemsText.length() > 0) {
                itemsText.append(", ");
            }
            itemsText.append(item.getQuantity())
                    .append("x ")
                    .append(item.getName());
        }
        holder.orderItemsTextView.setText(itemsText.toString());

        // Set order time
        holder.orderDateTextView.setText(dateFormat.format(order.getOrderTime()));

        // Set total amount
        holder.orderTotalTextView.setText(String.format("₹%.2f", order.getTotalAmount()));

        // Set payment method
        holder.paymentMethodTextView.setText(order.getPaymentMethod());
    }

    @Override
    public int getItemCount() {
        return orders.size();
    }

    public void updateOrders(List<Order> newOrders) {
        this.orders.clear();
        this.orders.addAll(newOrders);
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView orderIdTextView;
        TextView orderStatusTextView;
        ImageView orderStatusImageView;
        TextView orderItemsTextView;
        TextView orderDateTextView;
        TextView orderTotalTextView;
        TextView paymentMethodTextView;

        ViewHolder(View view) {
            super(view);
            orderIdTextView = view.findViewById(R.id.orderIdTextView);
            orderStatusTextView = view.findViewById(R.id.orderStatusTextView);
            orderStatusImageView = view.findViewById(R.id.orderStatusImageView);
            orderItemsTextView = view.findViewById(R.id.orderItemsTextView);
            orderDateTextView = view.findViewById(R.id.orderDateTextView);
            orderTotalTextView = view.findViewById(R.id.orderTotalTextView);
            paymentMethodTextView = view.findViewById(R.id.paymentMethodTextView);
        }
    }
} 