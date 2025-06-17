package com.pingo.partner.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.pingo.partner.R;
import com.pingo.partner.activity.DriverJobActivity;
import com.pingo.partner.activity.ForSalePage;
import com.pingo.partner.activity.GSTApplyPage;
import com.pingo.partner.activity.InsuranceFormPage;
import com.pingo.partner.activity.InvoiceActivity;
import com.pingo.partner.activity.LoanFormPage;
import com.pingo.partner.activity.MainActivity;
import com.pingo.partner.activity.WebViewActivity;
import com.pingo.partner.model.ContentItem;
import com.pingo.partner.util.BaseUrl;

import java.util.ArrayList;

import kotlinx.coroutines.Job;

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

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Class nextPage = MainActivity.class;
                if (item.getTitle().toLowerCase().contains("loan")){
                    nextPage = LoanFormPage.class;
                }else if (item.getTitle().toLowerCase().contains("billing")){
                    nextPage = InvoiceActivity.class;
                }else if (item.getTitle().equalsIgnoreCase("Visiting card")){
                    nextPage = WebViewActivity.class;
                }

                /*if (item.getTitle().equalsIgnoreCase("Loan")){
                    nextPage = LoanFormPage.class;
                }else if (item.getTitle().equalsIgnoreCase("Billing")){
                    nextPage = InvoiceActivity.class;
                }*/

                else if (item.getTitle().equalsIgnoreCase("GST")){
                    nextPage = GSTApplyPage.class;
                }else if (item.getTitle().equalsIgnoreCase("Vehicle Insurance")){
                    nextPage = InsuranceFormPage.class;
                }else if (item.getTitle().equalsIgnoreCase("Job")){
                    nextPage = DriverJobActivity.class;
                }else if (item.getTitle().equalsIgnoreCase("Buy and Sell")){
                    nextPage = ForSalePage.class;
                }else {
                    Toast.makeText(context, "This feature is not available", Toast.LENGTH_SHORT).show();
                    return;
                }

                Intent servicePage = new Intent(context, nextPage);
                servicePage.putExtra("banner", item.getBanner());

                if (item.getTitle().equalsIgnoreCase("Visiting card")){
                    servicePage.putExtra("type", "Free Digital VCard");
                }
                context.startActivity(servicePage);
            }
        });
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
