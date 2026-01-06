package com.ashu.canteen.adapters;

import android.content.Context;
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
import com.ashu.canteen.models.Food;
import com.bumptech.glide.Glide;

import java.util.List;

public class MenuAdapter extends RecyclerView.Adapter<MenuAdapter.MenuViewHolder> {
    private final Context context;
    private List<Food> foodList;
    private OnMenuItemClickListener listener;

    public interface OnMenuItemClickListener {
        void onItemClick(Food item);
        void onAddToCartClick(Food item);
    }

    public MenuAdapter(Context context, List<Food> foodList) {
        this.context = context;
        this.foodList = foodList;
    }

    public void setOnMenuItemClickListener(OnMenuItemClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public MenuViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_menu, parent, false);
        return new MenuViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MenuViewHolder holder, int position) {
        Food food = foodList.get(position);
        holder.bind(food);
    }

    @Override
    public int getItemCount() {
        return foodList.size();
    }

    public void updateItems(List<Food> newItems) {
        this.foodList = newItems;
        notifyDataSetChanged();
    }

    class MenuViewHolder extends RecyclerView.ViewHolder {
        private ImageView itemImageView;
        private TextView nameTextView;
        private TextView descriptionTextView;
        private TextView priceTextView;
        private View addToCartButton;

        MenuViewHolder(@NonNull View itemView) {
            super(itemView);
            itemImageView = itemView.findViewById(R.id.itemImageView);
            nameTextView = itemView.findViewById(R.id.nameTextView);
            descriptionTextView = itemView.findViewById(R.id.descriptionTextView);
            priceTextView = itemView.findViewById(R.id.priceTextView);
            addToCartButton = itemView.findViewById(R.id.addToCartButton);
        }

        void bind(Food food) {
            nameTextView.setText(food.getName());
            descriptionTextView.setText(food.getDescription());
            priceTextView.setText(String.format("₹%.2f", food.getPrice()));

            // Load image - handle both base64 and URL
            String imageUrl = food.getImageUrl();
            if (imageUrl != null && !imageUrl.isEmpty()) {
                if (imageUrl.startsWith("data:image") || imageUrl.startsWith("/9j/")) {
                    // It's a base64 string
                    byte[] decodedString = Base64.decode(
                        imageUrl.contains(",") ? imageUrl.split(",")[1] : imageUrl, 
                        Base64.DEFAULT
                    );
                    Glide.with(context)
                        .asBitmap()
                        .load(BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length))
                        .placeholder(R.drawable.placeholder_food)
                        .error(R.drawable.placeholder_food)
                        .into(itemImageView);
                } else {
                    // It's a URL
                    Glide.with(context)
                        .load(imageUrl)
                        .placeholder(R.drawable.placeholder_food)
                        .error(R.drawable.placeholder_food)
                        .into(itemImageView);
                }
            } else {
                itemImageView.setImageResource(R.drawable.placeholder_food);
            }

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onItemClick(food);
                }
            });

            addToCartButton.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onAddToCartClick(food);
                }
            });
        }
    }
} 