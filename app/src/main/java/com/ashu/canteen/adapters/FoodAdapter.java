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
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.ashu.canteen.R;
import com.ashu.canteen.model.MenuItem;
import com.google.android.material.button.MaterialButton;
import com.ashu.canteen.interfaces.OnFoodClickListener;
import com.ashu.canteen.models.Food;

import java.util.List;
import java.util.Locale;

public class FoodAdapter extends RecyclerView.Adapter<FoodAdapter.FoodViewHolder> {
    
    private List<Food> foodList;
    private Context context;
    private OnFoodClickListener listener;
    
    public interface OnFoodClickListener {
        void onFoodClick(Food foodItem);
        void onAddToCartClick(Food foodItem);
    }
    
    public FoodAdapter(List<Food> foodList, Context context) {
        this.foodList = foodList;
        this.context = context;
    }
    
    public void setOnFoodClickListener(OnFoodClickListener listener) {
        this.listener = listener;
    }
    
    @NonNull
    @Override
    public FoodViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_food, parent, false);
        return new FoodViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull FoodViewHolder holder, int position) {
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
    
    class FoodViewHolder extends RecyclerView.ViewHolder {
        private ImageView imageViewFood;
        private TextView textViewName;
        private TextView textViewPrice;
        private MaterialButton buttonAddToCart;
        
        public FoodViewHolder(@NonNull View itemView) {
            super(itemView);
            imageViewFood = itemView.findViewById(R.id.imageViewFood);
            textViewName = itemView.findViewById(R.id.textViewName);
            textViewPrice = itemView.findViewById(R.id.textViewPrice);
            buttonAddToCart = itemView.findViewById(R.id.buttonAddToCart);
        }
        
        public void bind(Food food) {
            textViewName.setText(food.getName());
            textViewPrice.setText(String.format(Locale.getDefault(), "₹%.2f", food.getPrice()));
            
            // Load food image using Glide
            String imageUrl = food.getImageUrl();
            if (imageUrl != null && imageUrl.startsWith("data:image") || imageUrl.startsWith("/9j/")) {
                // It's a base64 string
                byte[] decodedString = Base64.decode(
                    imageUrl.contains(",") ? imageUrl.split(",")[1] : imageUrl, 
                    Base64.DEFAULT
                );
                Glide.with(itemView.getContext())
                        .asBitmap()
                        .load(BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length))
                        .into(imageViewFood);
            } else {
                // It's a URL
                Glide.with(itemView.getContext())
                        .load(imageUrl)
                        .into(imageViewFood);
            }
            
            // Set click listeners
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onFoodClick(food);
                }
            });
            buttonAddToCart.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onAddToCartClick(food);
                }
            });
            
            // Disable add to cart button if food is not available
            buttonAddToCart.setEnabled(food.isAvailable());
            buttonAddToCart.setAlpha(food.isAvailable() ? 1.0f : 0.5f);
        }
    }
} 