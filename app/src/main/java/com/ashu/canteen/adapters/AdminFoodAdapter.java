package com.ashu.canteen.adapters;

import android.content.Context;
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
import com.ashu.canteen.interfaces.OnFoodClickListener;
import com.ashu.canteen.models.Food;
import com.bumptech.glide.Glide;

import java.util.List;

public class AdminFoodAdapter extends RecyclerView.Adapter<AdminFoodAdapter.AdminFoodViewHolder> {
    private final Context context;
    private final List<Food> foodList;
    private final OnFoodClickListener listener;

    public AdminFoodAdapter(Context context, List<Food> foodList, OnFoodClickListener listener) {
        this.context = context;
        this.foodList = foodList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public AdminFoodViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_admin_food, parent, false);
        return new AdminFoodViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AdminFoodViewHolder holder, int position) {
        Food food = foodList.get(position);
        holder.nameTextView.setText(food.getName());
        holder.priceTextView.setText(String.format("₹%.2f", food.getPrice()));
        holder.descriptionTextView.setText(food.getDescription());

        // Load image from base64 string
        String imageUrl = food.getImageUrl();
        if (imageUrl != null && imageUrl.startsWith("data:image") || imageUrl.startsWith("/9j/")) {
            // It's a base64 string
            byte[] decodedString = Base64.decode(
                imageUrl.contains(",") ? imageUrl.split(",")[1] : imageUrl, 
                Base64.DEFAULT
            );
            Glide.with(context)
                .asBitmap()
                .load(BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length))
                .into(holder.imageView);
        } else {
            // It's a URL
            Glide.with(context)
                .load(imageUrl)
                .into(holder.imageView);
        }

        holder.deleteButton.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDeleteClick(food);
            }
        });
    }

    @Override
    public int getItemCount() {
        return foodList.size();
    }

    public static class AdminFoodViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;
        TextView nameTextView;
        TextView priceTextView;
        TextView descriptionTextView;
        ImageButton deleteButton;

        public AdminFoodViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.foodImage);
            nameTextView = itemView.findViewById(R.id.foodName);
            priceTextView = itemView.findViewById(R.id.foodPrice);
            descriptionTextView = itemView.findViewById(R.id.foodDescription);
            deleteButton = itemView.findViewById(R.id.deleteButton);
        }
    }
} 