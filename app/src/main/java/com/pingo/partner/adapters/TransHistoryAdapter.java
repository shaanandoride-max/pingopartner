package com.pingo.partner.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.pingo.partner.R;
import com.pingo.partner.model.TranscationHistory;

import java.util.List;

public class TransHistoryAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private final List<TranscationHistory> driverLists;
    private final Context context;

    public TransHistoryAdapter(List<TranscationHistory> driverLists, Context context) {
        this.driverLists = driverLists;
        this.context = context;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        RecyclerView.ViewHolder viewHolder = null;
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        viewHolder = new ImageHolder(inflater.inflate(R.layout.transaction_history, parent, false));
        return viewHolder;
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        final ImageHolder holder1 = (ImageHolder) holder;
        final TranscationHistory leaderBoard = driverLists.get(position);
        if (leaderBoard.getTxn_type() != null) {
            if (leaderBoard.getTxn_type().equalsIgnoreCase("Debit")){
                holder1.credit_debit.setText("Debit");
                holder1.credit_debit.setBackground(context.getResources().getDrawable(R.drawable.debit_bg));
            }else if (leaderBoard.getTxn_type().equalsIgnoreCase("Credit")){
                holder1.credit_debit.setText("Credit");
                holder1.credit_debit.setBackground(context.getResources().getDrawable(R.drawable.credit_bg));
            }
        }
        if (leaderBoard.getAmount() != null) {
            holder1.amount.setText("Transaction Amount: " + context.getResources().getString(R.string.currency) + leaderBoard.getAmount());
        }
        if (leaderBoard.getAction() != null) {
            holder1.action.setText(leaderBoard.getAction());
        }

        if (leaderBoard.getTime() != null) {
            String date = leaderBoard.getTime();
            String[] parts = date.split(" ");
            String part1 = parts[0];
            String part2 = parts[1];

            holder1.time.setText(" at " + part2);
            holder1.date.setText("Date: " + part1);
        }
    }

    @Override
    public int getItemCount() {
        return driverLists.size();
    }

    public static class ImageHolder extends RecyclerView.ViewHolder {
        private final TextView credit_debit, amount, action, time, date;

        public ImageHolder(View itemView) {
            super(itemView);
            this.credit_debit = itemView.findViewById(R.id.credit_debit);
            this.amount = itemView.findViewById(R.id.amount);
            this.action = itemView.findViewById(R.id.action);
            this.time = itemView.findViewById(R.id.time);
            this.date = itemView.findViewById(R.id.date);
        }
    }
}
