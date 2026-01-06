package com.ashu.canteen.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.ashu.canteen.R;
import com.ashu.canteen.model.Banner;
import com.bumptech.glide.Glide;

import java.util.List;

public class BannerAdapter extends RecyclerView.Adapter<BannerAdapter.BannerViewHolder> {

    private List<Banner> banners;

    public BannerAdapter(List<Banner> banners) {
        this.banners = banners;
    }

    @NonNull
    @Override
    public BannerViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_banner, parent, false);
        return new BannerViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BannerViewHolder holder, int position) {
        // Set different banner images based on position
        switch (position) {
            case 0:
                holder.imageViewBanner.setImageResource(R.drawable.banner1);
                break;
            case 1:
                holder.imageViewBanner.setImageResource(R.drawable.banner2);
                break;
            case 2:
                holder.imageViewBanner.setImageResource(R.drawable.banner3);
                break;
            default:
                holder.imageViewBanner.setImageResource(R.drawable.banner1);
        }
    }

    @Override
    public int getItemCount() {
        return 3; // Show 3 different banner images
    }

    public void updateBanners(List<Banner> newBanners) {
        this.banners = newBanners;
        notifyDataSetChanged();
    }

    static class BannerViewHolder extends RecyclerView.ViewHolder {
        ImageView imageViewBanner;

        public BannerViewHolder(@NonNull View itemView) {
            super(itemView);
            imageViewBanner = itemView.findViewById(R.id.imageViewBanner);
        }
    }
} 