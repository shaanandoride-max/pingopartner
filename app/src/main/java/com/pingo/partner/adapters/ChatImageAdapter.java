package com.pingo.partner.adapters;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.pingo.partner.R;
import com.pingo.partner.util.BaseUrl;

import java.util.ArrayList;

public class ChatImageAdapter extends RecyclerView.Adapter<ChatImageAdapter.ImageViewHolder>{
    String TAG = "ChatImageAdapterData";
    Context context;
    ArrayList<String> imagePaths;
    ImageView viewImage, viewImageCrossIcon;

    public ChatImageAdapter(Context context, ArrayList<String> imagePaths, ImageView viewImage, ImageView viewImageCrossIcon) {
        this.context = context;
        this.imagePaths = imagePaths;
        this.viewImage = viewImage;
        this.viewImageCrossIcon = viewImageCrossIcon;
    }

    @NonNull
    @Override
    public ImageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.chat_image_item, parent, false);
        return new ImageViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ImageViewHolder holder, @SuppressLint("RecyclerView") int position) {
        // Use Glide or Picasso to load the image
        Glide.with(context)
                .load(BaseUrl.BASE_URL + imagePaths.get(position))
                .diskCacheStrategy(DiskCacheStrategy.NONE)  // Skip disk cache
                .skipMemoryCache(true)                      // Skip memory cache
                .into(holder.imageView);

        holder.imageView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (!imagePaths.get(position).isEmpty()){

                    BaseUrl.downloadImageIfNotExists(TAG, context, BaseUrl.BASE_URL + imagePaths.get(position), viewImage, viewImageCrossIcon);

                    /*viewImage.setVisibility(View.VISIBLE);
                    viewImageCrossIcon.setVisibility(View.VISIBLE);
                    Glide.with(context)
                            .load(BaseUrl.BASE_URL + imagePaths.get(position))  // Load the image path here
                            .into(viewImage);*/
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return imagePaths.size();
    }

    public static class ImageViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;
        public ImageViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.imageView);
        }
    }
}
