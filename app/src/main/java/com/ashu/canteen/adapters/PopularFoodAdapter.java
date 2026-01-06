package com.ashu.canteen.adapters;

import android.graphics.BitmapFactory;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.ashu.canteen.R;
import com.ashu.canteen.model.FoodItem;
import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.ashu.canteen.database.CartManager;

import java.util.List;
import java.util.Locale;

public class PopularFoodAdapter extends RecyclerView.Adapter<PopularFoodAdapter.ViewHolder> {
    private List<FoodItem> items;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(FoodItem item);
        void onAddToCartClick(FoodItem item);
    }

    public PopularFoodAdapter(List<FoodItem> items, OnItemClickListener listener) {
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_food, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public void updateItems(List<FoodItem> newItems) {
        this.items = newItems;
        notifyDataSetChanged();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        private ImageView imageViewFood;
        private TextView textViewName;
        private TextView textViewPrice;
        private MaterialButton buttonAddToCart;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            imageViewFood = itemView.findViewById(R.id.imageViewFood);
            textViewName = itemView.findViewById(R.id.textViewName);
            textViewPrice = itemView.findViewById(R.id.textViewPrice);
            buttonAddToCart = itemView.findViewById(R.id.buttonAddToCart);
        }

        void bind(FoodItem item) {
            textViewName.setText(item.getName());
            textViewPrice.setText(String.format(Locale.getDefault(), "₹%.2f", item.getPrice()));

            // Load image using Glide or base64
            if (item.getImageUrl() != null && !item.getImageUrl().isEmpty()) {
                try {
                    String imageUrl = item.getImageUrl();
                    // Check if it's a base64 string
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
                            .into(imageViewFood);
                    } else {
                        // Handle regular URL
                        Glide.with(itemView.getContext())
                            .load(imageUrl)
                            .placeholder(R.drawable.placeholder_food)
                            .error(R.drawable.placeholder_food)
                            .into(imageViewFood);
                    }
                } catch (Exception e) {
                    // If there's any error loading the image, show placeholder
                    imageViewFood.setImageResource(R.drawable.placeholder_food);
                }
            } else {
                // If no image URL, show placeholder
                imageViewFood.setImageResource(R.drawable.placeholder_food);
            }

            // Set click listeners
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onItemClick(item);
                }
            });

            buttonAddToCart.setOnClickListener(v -> {
                if (listener != null) {
                    CartManager cartManager = CartManager.getInstance(itemView.getContext());
                    cartManager.addToCart(
                        item,
                        documentReference -> {
                            // Success message is handled by CartManager
                        },
                        e -> {
                            // Error message is handled by CartManager
                        }
                    );
                }
            });
        }
    }
} 