package com.pingo.partner.adapters;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.pingo.partner.R;
import com.pingo.partner.activity.DriverActivity;
import com.pingo.partner.fragments.Driver;
import com.pingo.partner.model.DriverList;

import java.util.List;

public class DriverAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private final List<DriverList> driverLists;
    private final Context context;

    Driver fragment;

    public DriverAdapter(List<DriverList> driverLists, Context context) {
        this.driverLists = driverLists;
        this.context = context;
    }

    public DriverAdapter(List<DriverList> driverLists, Context context, Driver fragment) {
        this.driverLists = driverLists;
        this.context = context;
        this.fragment = fragment;

    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        RecyclerView.ViewHolder viewHolder = null;
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        viewHolder = new ImageHolder(inflater.inflate(R.layout.driver_item, parent, false));
        return viewHolder;
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        final ImageHolder holder1 = (DriverAdapter.ImageHolder) holder;
        final DriverList leaderBoard = driverLists.get(position);
        if (leaderBoard.getDriver_name() != null) {
            holder1.name_textView.setText(leaderBoard.getDriver_name());
        }
        if (leaderBoard.getContact() != null) {
            holder1.contact_textView.setText(leaderBoard.getContact());
        }
        if (leaderBoard.getStatus() != null) {
            holder1.driver_status.setText(leaderBoard.getStatus());
        }
        if (leaderBoard.getStatus().equalsIgnoreCase("pending")) {
            holder1.driver_status.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#F1A903")));
        } else if (leaderBoard.getStatus().equalsIgnoreCase("rejected")) {
            holder1.driver_status.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#E00E00")));
        }
        if (leaderBoard.getAlternate_contact() != null) {
            holder1.alternative_contact_textView.setText(leaderBoard.getAlternate_contact());
        }

        if (leaderBoard.getD_l_no() != null) {
            holder1.driving_license_number.setText(leaderBoard.getD_l_no());
        }

        holder1.edit_btn.setOnClickListener(v -> fragment.showAddDriverDialog(
                leaderBoard.getDlimage(),
                leaderBoard.getAdharf(),
                leaderBoard.getAdharb(),
                leaderBoard.getSelfie(),
                leaderBoard.getId(),
                leaderBoard.getVendor_id(), leaderBoard.getDriver_name(),
                leaderBoard.getContact(), leaderBoard.getAlternate_contact(),
                leaderBoard.getD_l_no(), true, leaderBoard));

    }

    @Override
    public int getItemCount() {
        return driverLists.size();
    }

    public static class ImageHolder extends RecyclerView.ViewHolder {
        private final ImageView edit_btn;
        private final TextView contact_textView, driver_status, name_textView, alternative_contact_textView, driving_license_number;

        public ImageHolder(View itemView) {
            super(itemView);
            this.driver_status = itemView.findViewById(R.id.driver_status);
            this.edit_btn = itemView.findViewById(R.id.edit_button_driver);
            this.contact_textView = itemView.findViewById(R.id.driver_contact);
            this.name_textView = itemView.findViewById(R.id.driver_name);
            this.alternative_contact_textView = itemView.findViewById(R.id.driver_alternative_number);
            this.driving_license_number = itemView.findViewById(R.id.driver_license_number);

        }
    }
}
