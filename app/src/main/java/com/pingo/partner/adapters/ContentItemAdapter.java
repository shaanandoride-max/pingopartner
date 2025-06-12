package com.pingo.partner.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.pingo.partner.R;
import com.pingo.partner.model.ContentItem;
import com.pingo.partner.util.BaseUrl;

import java.util.ArrayList;

public class ContentItemAdapter extends RecyclerView.Adapter<ContentItemAdapter.CIViewHolder>{

    Context context;
    ArrayList<ContentItem> list;

    public ContentItemAdapter(Context context, ArrayList<ContentItem> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public ContentItemAdapter.CIViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = null;
        view = LayoutInflater.from(parent.getContext()).inflate(R.layout.content_item_design, parent, false);
        return new ContentItemAdapter.CIViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ContentItemAdapter.CIViewHolder holder, int position) {
        ContentItem item = list.get(position);

        Glide.with(context)
                .load(BaseUrl.BASE_URL + item.getIcon()) // Load first icon
                .placeholder(R.drawable.arm_up) // Placeholder image
                .into(holder.contentIcon);

        holder.contentTitle.setText(item.getTitle());
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class CIViewHolder extends RecyclerView.ViewHolder {
        ImageView contentIcon;
        TextView contentTitle;
        public CIViewHolder(@NonNull View itemView) {
            super(itemView);
            contentIcon = itemView.findViewById(R.id.contentIcon);
            contentTitle = itemView.findViewById(R.id.contentTitle);
        }
    }
}
