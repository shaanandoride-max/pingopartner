package com.pingo.partner.adapters;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.pingo.partner.R;

import java.util.ArrayList;

public class SaleImageAdapter extends RecyclerView.Adapter<SaleImageAdapter.ViewHolder> {
    String TAG = "SaleImageAdapterData";
    private Context context;
    private ArrayList<String> imageList;

    public SaleImageAdapter(Context context, ArrayList<String> imageList) {
        this.context = context;
        this.imageList = imageList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.sale_image_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Log.d(TAG, "Sale Image URL:- "+ imageList.get(position));
        Glide.with(context)
                .load(imageList.get(position))
                .placeholder(R.drawable.app_logo) // Placeholder image while loading
//                .error(R.drawable.error_image) // Error image if failed to load
                .into(holder.imageView);
    }

    @Override
    public int getItemCount() {
        return imageList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.imageView);
        }
    }
}