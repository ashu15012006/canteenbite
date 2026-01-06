package com.ashu.canteen.adapters;

import android.graphics.BitmapFactory;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.ashu.canteen.R;
import com.ashu.canteen.model.CartItem;
import com.bumptech.glide.Glide;

import java.util.List;
import java.util.Locale;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {
    private List<CartItem> cartItems;
    private OnCartItemClickListener listener;

    public interface OnCartItemClickListener {
        void onQuantityChanged(CartItem item, int newQuantity);
        void onRemoveItem(CartItem item);
    }

    public CartAdapter(List<CartItem> cartItems, OnCartItemClickListener listener) {
        this.cartItems = cartItems;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_cart, parent, false);
        return new CartViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        CartItem item = cartItems.get(position);
        holder.bind(item);
    }

    @Override
    public int getItemCount() {
        return cartItems.size();
    }

    public void updateItems(List<CartItem> newItems) {
        this.cartItems = newItems;
        notifyDataSetChanged();
    }

    class CartViewHolder extends RecyclerView.ViewHolder {
        private ImageView foodImageView;
        private TextView nameTextView;
        private TextView priceTextView;
        private TextView quantityTextView;
        private ImageButton decreaseButton;
        private ImageButton increaseButton;
        private ImageButton removeButton;

        CartViewHolder(@NonNull View itemView) {
            super(itemView);
            foodImageView = itemView.findViewById(R.id.imageViewFood);
            nameTextView = itemView.findViewById(R.id.textViewName);
            priceTextView = itemView.findViewById(R.id.textViewPrice);
            quantityTextView = itemView.findViewById(R.id.textViewQuantity);
            decreaseButton = itemView.findViewById(R.id.buttonDecrease);
            increaseButton = itemView.findViewById(R.id.buttonIncrease);
            removeButton = itemView.findViewById(R.id.buttonRemove);
        }

        void bind(CartItem item) {
            // Set food name
            nameTextView.setText(item.getName());
            
            // Set price (total price = price * quantity)
            double totalPrice = item.getPrice() * item.getQuantity();
            priceTextView.setText(String.format(Locale.getDefault(), "₹%.2f", totalPrice));
            
            // Set quantity
            quantityTextView.setText(String.valueOf(item.getQuantity()));

            // Load image - handle both base64 and URL
            String imageUrl = item.getImageUrl();
            if (imageUrl != null && !imageUrl.isEmpty()) {
                if (imageUrl.startsWith("data:image") || imageUrl.startsWith("/9j/")) {
                    // It's a base64 string
                    byte[] decodedString = Base64.decode(
                        imageUrl.contains(",") ? imageUrl.split(",")[1] : imageUrl, 
                        Base64.DEFAULT
                    );
                    Glide.with(itemView.getContext())
                        .asBitmap()
                        .load(BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length))
                        .placeholder(R.drawable.placeholder_food)
                        .error(R.drawable.placeholder_food)
                        .into(foodImageView);
                } else {
                    // It's a URL
                    Glide.with(itemView.getContext())
                        .load(imageUrl)
                        .placeholder(R.drawable.placeholder_food)
                        .error(R.drawable.placeholder_food)
                        .into(foodImageView);
                }
            } else {
                foodImageView.setImageResource(R.drawable.placeholder_food);
            }

            // Set click listeners
            decreaseButton.setOnClickListener(v -> {
                int newQuantity = item.getQuantity() - 1;
                if (newQuantity >= 0) {
                    if (listener != null) {
                        listener.onQuantityChanged(item, newQuantity);
                    }
                }
            });

            increaseButton.setOnClickListener(v -> {
                int newQuantity = item.getQuantity() + 1;
                if (listener != null) {
                    listener.onQuantityChanged(item, newQuantity);
                }
            });

            removeButton.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onRemoveItem(item);
                }
            });
        }
    }
} 