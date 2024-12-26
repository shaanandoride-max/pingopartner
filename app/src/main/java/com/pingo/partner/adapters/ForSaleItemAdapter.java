package com.pingo.partner.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.pingo.partner.R;
import com.pingo.partner.model.SaleItemModel;

import java.util.ArrayList;

public class ForSaleItemAdapter extends RecyclerView.Adapter<ForSaleItemAdapter.SaleViewItemHolder> {

    Context context;
    ArrayList<SaleItemModel> list;

    public ForSaleItemAdapter(Context context, ArrayList<SaleItemModel> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public ForSaleItemAdapter.SaleViewItemHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = null;
        view = LayoutInflater.from(parent.getContext()).inflate(R.layout.sale_item_design, parent, false);
        return new ForSaleItemAdapter.SaleViewItemHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ForSaleItemAdapter.SaleViewItemHolder holder, int position) {

    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class SaleViewItemHolder extends RecyclerView.ViewHolder {
        public SaleViewItemHolder(@NonNull View itemView) {
            super(itemView);
        }
    }
}
