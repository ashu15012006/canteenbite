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
import com.ashu.canteen.model.Order;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.OrderViewHolder> {
    private List<Order> orders;
    private OnOrderClickListener listener;

    public interface OnOrderClickListener {
        void onOrderClick(Order order);
    }

    public OrderAdapter(List<Order> orders, OnOrderClickListener listener) {
        this.orders = orders;
        this.listener = listener;
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_order, parent, false);
        return new OrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        Order order = orders.get(position);
        holder.bind(order);
    }

    @Override
    public int getItemCount() {
        return orders.size();
    }

    public void updateOrders(List<Order> newOrders) {
        this.orders = newOrders;
        notifyDataSetChanged();
    }

    class OrderViewHolder extends RecyclerView.ViewHolder {
        private TextView orderIdTextView;
        private TextView orderDateTextView;
        private TextView orderStatusTextView;
        private TextView orderTotalTextView;
        private ImageView orderStatusImageView;

        OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            orderIdTextView = itemView.findViewById(R.id.orderIdTextView);
            orderDateTextView = itemView.findViewById(R.id.orderDateTextView);
            orderStatusTextView = itemView.findViewById(R.id.orderStatusTextView);
            orderTotalTextView = itemView.findViewById(R.id.orderTotalTextView);
            orderStatusImageView = itemView.findViewById(R.id.orderStatusImageView);

            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && listener != null) {
                    listener.onOrderClick(orders.get(position));
                }
            });
        }

        void bind(Order order) {
            orderIdTextView.setText(String.format("Order #%s", order.getId()));
            
            SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault());
            orderDateTextView.setText(dateFormat.format(order.getOrderTime()));
            
            orderStatusTextView.setText(order.getStatus());
            orderTotalTextView.setText(String.format("₹%.2f", order.getTotalAmount()));

            // Set status color and icon based on order status
            int statusColor;
            switch (order.getStatus().toLowerCase()) {
                case "pending":
                    statusColor = R.color.status_pending;
                    orderStatusImageView.setImageResource(R.drawable.ic_order_pending);
                    break;
                case "preparing":
                    statusColor = R.color.status_preparing;
                    orderStatusImageView.setImageResource(R.drawable.ic_order_preparing);
                    break;
                case "ready":
                    statusColor = R.color.status_ready;
                    orderStatusImageView.setImageResource(R.drawable.ic_order_ready);
                    break;
                case "completed":
                    statusColor = R.color.status_completed;
                    orderStatusImageView.setImageResource(R.drawable.ic_order_completed);
                    break;
                case "cancelled":
                    statusColor = R.color.status_cancelled;
                    orderStatusImageView.setImageResource(R.drawable.ic_order_cancelled);
                    break;
                default:
                    statusColor = R.color.status_pending;
                    orderStatusImageView.setImageResource(R.drawable.ic_order_pending);
                    break;
            }

            // Apply status color
            orderStatusTextView.setTextColor(ContextCompat.getColor(itemView.getContext(), statusColor));
        }
    }
} 