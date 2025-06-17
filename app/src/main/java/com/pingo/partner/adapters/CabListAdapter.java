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
import com.pingo.partner.fragments.Cabs;
import com.pingo.partner.model.CabListModel;

import java.util.List;


public class CabListAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private final List<CabListModel> cabListModels;
    private final Context context;

    Cabs cabs;

    public CabListAdapter(List<CabListModel> cabListModels, Context context) {
        this.cabListModels = cabListModels;
        this.context = context;
    }

    public CabListAdapter(List<CabListModel> cabListModels, Context context, Cabs cabs) {
        this.cabListModels = cabListModels;
        this.context = context;
        this.cabs = cabs;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        RecyclerView.ViewHolder viewHolder = null;
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        viewHolder = new ImageHolder(inflater.inflate(R.layout.cab_list_item, parent, false));
        return viewHolder;
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        final ImageHolder holder1 = (ImageHolder) holder;
        final CabListModel leaderBoard = cabListModels.get(position);
        if (leaderBoard.getCab_name() != null) {
            holder1.name_textView.setText(leaderBoard.getCab_name());
        }
        if (leaderBoard.getType() != null) {
            holder1.type_textView.setText(leaderBoard.getType());
        }
        if (leaderBoard.getRc_no() != null) {
            holder1.rc_textView.setText(leaderBoard.getRc_no());
        }
        if (leaderBoard.getCab_status() != null) {
            holder1.cab_status.setText(leaderBoard.getCab_status());
        }
        if (leaderBoard.getIns_number() != null) {
            holder1.ins_number.setText(leaderBoard.getIns_number());
        }
        if (leaderBoard.getCab_status().equalsIgnoreCase("pending")) {
            holder1.cab_status.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#F1A903")));
        } else if (leaderBoard.getCab_status().equalsIgnoreCase("rejected")) {
            holder1.cab_status.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#E00E00")));
        }

        holder1.edit_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                cabs.showAddCabDialog(
                        leaderBoard.getRc_image(),leaderBoard.getRc_back(),
                        leaderBoard.getCarfront(),leaderBoard.getCarback(),
                        leaderBoard.getId(), leaderBoard.getCab_name(),
                        leaderBoard.getRc_no(), true, leaderBoard.getType(), leaderBoard);
            }
        });

    }

    @Override
    public int getItemCount() {
        return cabListModels.size();
    }

    public static class ImageHolder extends RecyclerView.ViewHolder {
        private final ImageView edit_btn;
        private final TextView type_textView, name_textView, cab_status, rc_textView, ins_number;

        public ImageHolder(View itemView) {
            super(itemView);
            this.edit_btn = itemView.findViewById(R.id.edit_button);
            this.type_textView = itemView.findViewById(R.id.type_text_view_cab);
            this.name_textView = itemView.findViewById(R.id.name_text_view_cab);
            this.rc_textView = itemView.findViewById(R.id.rc_text_view_cab);
            this.cab_status = itemView.findViewById(R.id.cab_status);
            this.ins_number = itemView.findViewById(R.id.in_text_view_cab);

        }
    }
}
