package com.pingo.partner.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.io.File;
import java.util.ArrayList;

import com.bumptech.glide.Glide;
import com.pingo.partner.R;


public class ForSaleImageAdapter extends RecyclerView.Adapter<ForSaleImageAdapter.ImageViewHolder>{
    private Context context;
    private ArrayList<File> imageList;
    RemoveImageListener listener;

    public ForSaleImageAdapter(Context context, ArrayList<File> imageList, RemoveImageListener listener) {
        this.context = context;
        this.imageList = imageList;
        this.listener = listener;
    }public ForSaleImageAdapter(Context context, ArrayList<File> imageList) {
        this.context = context;
        this.imageList = imageList;
    }

    public interface RemoveImageListener{
        void OnItemRemoved(ArrayList<File> imageList);
    }

    @NonNull
    @Override
    public ForSaleImageAdapter.ImageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.for_sale_image_design, parent, false);
        return new ImageViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ImageViewHolder holder, int position) {
        File imageFile = imageList.get(position);
        Glide.with(context).load(imageFile).into(holder.imageView);
        holder.removeImage.setOnClickListener(view -> {
            imageList.remove(imageFile);
            if (listener != null){
                listener.OnItemRemoved(imageList);
            }
            notifyDataSetChanged();
        });

    }

    @Override
    public int getItemCount() {
        return imageList.size();
    }

    public static class ImageViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView, removeImage;

        public ImageViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.image_view);
            removeImage = itemView.findViewById(R.id.removeImage);
        }
    }
}
