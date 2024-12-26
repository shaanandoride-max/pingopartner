package com.pingo.partner.adapters;

import android.content.Context;
import android.media.Image;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.pingo.partner.R;
import com.pingo.partner.model.DonationModel;
import com.pingo.partner.util.BaseUrl;

import java.util.ArrayList;

public class DonationAdapter extends RecyclerView.Adapter<DonationAdapter.ViewHolder>{

    Context context;
    ArrayList<DonationModel> list;
    int viewLayout = 1;
    View view;
    String TAG = "DonationAdapterData";

    public DonationAdapter(Context context, ArrayList<DonationModel> list) {
        this.context = context;
        this.list = list;
    }

    @Override
    public int getItemViewType(int position) {
        // Check condition here based on the data at this position
        if (viewLayout == 0) {
            viewLayout = 1;
            return viewLayout;
        }else if (viewLayout == 1) {
            viewLayout = 0;
            return viewLayout;
        } else {
            return viewLayout;
        }
    }

    @NonNull
    @Override
    public DonationAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewLayout == 0) {
            // leads booking design
            view = LayoutInflater.from(parent.getContext()).inflate(R.layout.donation_design_layout1, parent, false);
        } else {
            // other booking design
            view = LayoutInflater.from(parent.getContext()).inflate(R.layout.donation_design_layout2, parent, false);
        }

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DonationAdapter.ViewHolder holder, int position) {
        DonationModel donationViewData = list.get(position);
        Glide.with(context).load(BaseUrl.BASE_URL + donationViewData.getImage()).into(holder.image);
        holder.description.setText(BaseUrl.convertHtmlToString(donationViewData.getDescription()));

        Log.d(TAG, String.valueOf(list.size()));
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView description;
        ImageView image;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            description = itemView.findViewById(R.id.description);
            image = itemView.findViewById(R.id.image);
        }
    }
}
