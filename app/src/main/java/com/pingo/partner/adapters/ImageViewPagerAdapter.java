package com.pingo.partner.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.bumptech.glide.Glide;
import com.pingo.partner.R;

import java.util.List;

public class ImageViewPagerAdapter extends RecyclerView.Adapter<ImageViewPagerAdapter.ImageViewHolder> {
    private List<String> imageUrls;
    private Context context;
    String baseUrl;
    boolean isFixImageXY = false;

    public ImageViewPagerAdapter(Context context, List<String> imageUrls, String baseUrl) {
        this.context = context;
        this.imageUrls = imageUrls;
        this.baseUrl = baseUrl;
    }

    public ImageViewPagerAdapter(Context context, List<String> imageUrls, String baseUrl, boolean isFixImageXY) {
        this.context = context;
        this.imageUrls = imageUrls;
        this.baseUrl = baseUrl;
        this.isFixImageXY = isFixImageXY;
    }

    @NonNull
    @Override
    public ImageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_image_pager, parent, false);
        return new ImageViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ImageViewHolder holder, int position) {
        String imageUrl = baseUrl + imageUrls.get(position);

        // Load the image using Glide or any other image loading library
        Glide.with(context)
                .load(imageUrl)
                .into(holder.imageView);

        // Adjust design based on the boolean value
        if (isFixImageXY) {
            holder.imageView.setScaleType(ImageView.ScaleType.CENTER_CROP); // Example: Change scaling
        }
    }

    @Override
    public int getItemCount() {
        if (imageUrls != null) {
            return imageUrls.size();
        }
        else return 0;
    }

    static class ImageViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;

        public ImageViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.imageView);
        }
    }

    // Method to disable user scrolling
    public static void disableUserScrolling(ViewPager2 viewPager2) {
        viewPager2.setUserInputEnabled(false);
    }
}
